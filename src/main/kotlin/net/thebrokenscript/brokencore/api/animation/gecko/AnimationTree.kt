package net.thebrokenscript.brokencore.api.animation.gecko

import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.thebrokenscript.brokencore.api.dsl.int
import net.thebrokenscript.brokencore.api.dsl.serverSide
import net.thebrokenscript.brokencore.api.entity.anim.TreeGeoEntity
import net.thebrokenscript.brokencore.api.util.ShouldNeverHappen
import net.thebrokenscript.brokencore.api.network.EndecPacket
import net.thebrokenscript.brokencore.api.network.PacketHandlerContext
import net.thebrokenscript.brokencore.api.network.PacketSender
import net.thebrokenscript.brokencore.api.network.endec.ByteArrayDelegateEndec
import net.thebrokenscript.brokencore.api.util.data.ByteArrayConverter
import software.bernie.geckolib.animatable.stateless.StatelessAnimatable
import java.nio.ByteBuffer
import kotlin.enums.EnumEntries
import kotlin.enums.enumEntries


private typealias NoState = StatelessAnimatable
private typealias Anim<E, T> = TreeAnimationHolder<E, T>
private typealias TEnum<T> = AnimationTreeEnum<T>


/**
 * How to implement step by step
 *
 * Create an enum class extending [AnimationTreeEnum],
 * You must define the length and name for each animation manually due to technical limitations
 *
 * create a new [EntityAnimationTreePacket] and register it.
 *
 * Using the dsl (do not define this in the entity class as it will cause it to be remade every time an entity is loaded)
 * ```kotlin
 * val someTree = EntityAnimationTreePacket<SomeEntityAnimations, SomeEntity> {/*builder code*/}
 * ```
 * On any entity implement [TreeGeoEntity]
 * In the entity class
 * ```kotlin
 * // when implementing tree make sure to call instantiate like so
 * override val tree = someTree.instantiate()
 * override val controllerName = "some_name"
 * // make sure to include tree.tick(this) in the entity's tick function
 * override fun tick() {
 *     //...
 *     tree.tick()
 *     //...
 * }
 * // only needed if you implement it on top of a normal geo entity
 * override fun registerControllers(reg: AnimatableManager.ControllerRegistrar) = super.registerControllers(reg)
 * //make sure to include a check for readyForRendering here or else the default pose will be shown to the user
 * override fun shouldRender(x: Double, y: Double, z: Double) = readyForRendering
 * ```
 *
 * You should be good to go.
 */
class EntityAnimationTree<E, T> private constructor(
    animations: List<Anim<E, T>>,
    enumEntries: EnumEntries<E>,
    private val syncPacket: EntityAnimationTreePacket<E, T>
) : AnimationTree<E, T>(animations, enumEntries) where T : TreeGeoEntity<E, T>, E : TEnum<E>, E : Enum<E>, T : Entity {
    private var changed = true
    private var instanced = false
    private var last: Anim<E, T>? = null
    private var current: Anim<E, T>? = null

    override var serverAnim: Int = 0
        set(v) {
            if (v != field) {
                onServerAnimationChange(
                    enumEntries.getOrNull(field),
                    enumEntries[v],
                    false
                )
                changed = true
            }

            field = v
        }
    override var clientAnim : E? = null; set(v) {
        if (v != null && v != field) onClientAnimationChange(field, v, false)
        field = v
    }
    fun instantiate() = EntityAnimationTree(buildList {
        for (anim in animations) add(anim.instantiate())
    }, enumEntries, syncPacket).apply { instanced = true }

    override fun onClientAnimationChange(oldAnim: E?, newAnim: E, looped: Boolean) {
        if (!instanced) throw notInstance
        serverChangedBindings[newAnim.ordinal].forEach {
            it.invoke(oldAnim, newAnim, looped)
        }
    }

    override fun onServerAnimationChange(oldAnim: E?, newAnim: E, looped: Boolean) {
        if (!instanced) throw notInstance
        serverChangedBindings[newAnim.ordinal].forEach {
            it.invoke(oldAnim, newAnim, looped)
        }
    }

    override fun tick(obj: T) {
        if (!instanced) throw notInstance
        obj.serverSide {
            var ticked = false
            for (it in animations) {
                if (!ticked && it.canPlay(obj)) {
                    serverLooping = it.shouldLoop
                    current = it.anim
                    if (!it.playing || last != current) {
                        last = current
                        it.actuallyStart(obj)
                        it.playing = true
                    }
                    serverAnim = it.enumVal.ordinal
                    serverAnimEnum = it.enumVal

                    it.tick(obj)
                    ticked = true
                } else {
                    it.tickCount = 0
                    it.playing = false
                    it.finished = false
                }
            }
            if (changed) {
                PacketSender.sendToAllPlayers(syncPacket.of(EntityAnimationTreeData(
                    obj.id, serverAnim, serverLooping
                )))
                changed = false
            }
        }

    }

    companion object {
        private val notInstance get() = IllegalStateException("Not an instanced animation tree. make sure to call instantiate.")
        inline operator fun <reified E, T> invoke(
            syncPacket: EntityAnimationTreePacket<E, T>,
            noinline init: @Marker AnimationTreeBuilder<E, T>.() -> Unit
        ) where T : TreeGeoEntity<E, T>, E : TEnum<E>, E : Enum<E>, T : Entity = create(syncPacket, enumEntries<E>(), init)

        fun <E, T> create(
            syncPacket: EntityAnimationTreePacket<E, T>,
            enumEntries: EnumEntries<E>,
            init: @Marker AnimationTreeBuilder<E, T>.() -> Unit
        ): EntityAnimationTree<E, T> where T : TreeGeoEntity<E, T>, E : TEnum<E>, E : Enum<E>, T : Entity {
            val builder = AnimationTreeBuilder<E, T>()
            builder.init()
            return EntityAnimationTree(builder.anims.toList(), enumEntries, syncPacket)
        }
    }
}

abstract class AnimationTree<E, T: NoState> protected constructor(protected val animations: List<Anim<E, T>>, protected val enumEntries: EnumEntries<E>)
    where E : TEnum<E>, E : Enum<E>{
    internal abstract var serverAnim: Int
    internal abstract var clientAnim: E?
    protected var serverLooping = false
    @JvmSynthetic internal var serverAnimEnum: E? = null

    val currentAnimation: E? get() = serverAnimEnum ?: clientAnim
    internal val clientChangedBindings = Array<HashSet<(E?, E, Boolean) -> Unit>>(enumEntries.size) {
        hashSetOf()
    }
    internal val serverChangedBindings = Array<HashSet<(E?, E, Boolean) -> Unit>>(enumEntries.size) {
        hashSetOf()
    }




    @JvmSynthetic internal var firstClientUpdate = false
    @Suppress("UNCHECKED_CAST")
    @JvmSynthetic
    internal fun setCAnim(e: Any) {
        clientAnim = e as? E
    }

    @JvmSynthetic
    internal abstract fun onClientAnimationChange(oldAnim: E?, newAnim: E, looped: Boolean)

    @JvmSynthetic
    internal abstract fun onServerAnimationChange(oldAnim: E?, newAnim: E, looped: Boolean)

    fun bindChangedServer(anim: E, func: (oldAnim: E?, newAnim: E, looped: Boolean) -> Unit) {
        serverChangedBindings[anim.ordinal].add(func)
    }
    fun bindChangedClient(anim: E, func: (oldAnim: E?, newAnim: E, looped: Boolean) -> Unit) {
        clientChangedBindings[anim.ordinal].add(func)
    }
    fun unbindChangedServer(anim: E, func: (oldAnim: E?, newAnim: E, looped: Boolean) -> Unit) {
        serverChangedBindings[anim.ordinal].remove(func)
    }
    fun unbindChangedClient(anim: E, func: (oldAnim: E?, newAnim: E, looped: Boolean) -> Unit) {
        clientChangedBindings[anim.ordinal].remove(func)
    }


    abstract fun tick(obj: T)
}


@Marker
class AnimationTreeBuilder<E, T: NoState>
    where E : TEnum<E>, E : Enum<E> {
    val anims = mutableListOf<Anim<E, T>>()


    @Marker
    class PostfixOp<E, T: NoState> internal constructor(private val anim: Anim<E, T>) where E : TEnum<E>, E : Enum<E> {
        infix fun onEnd(func: @Marker T.() -> Unit): PostfixOp<E, T> {
            anim.onEnd = func
            return this
        }
        infix fun onTick(func: @Marker T.() -> Unit): PostfixOp<E, T> {
            anim.onTick = func
            return this
        }
    }

    fun simple(anim: E, loop: Boolean = false): PostfixOp<E, T> {
        val anim = GenericAnim<E, T>(anim).apply { shouldLoop = loop }
        anims.add(anim)
        return PostfixOp(anim)
    }
    fun pick(loop: Boolean = false, init: AnimationTreeBuilder<E,T>.() -> Unit): PostfixOp<E, T> {
        val builder = AnimationTreeBuilder<E, T>()
        init(builder)
        if (builder.anims.isEmpty()) throw RuntimeException("Chains must have at least one animation")
        val anim = PickAnim(builder.anims.toList()).apply { shouldLoop = loop }
        anims.add(anim)
        return PostfixOp(anim)
    }
    fun elif(loop: Boolean = false, init: @Marker AnimationTreeBuilder<E, T>.() -> Unit): PostfixOp<E, T> {
        val builder = AnimationTreeBuilder<E, T>()
        builder.init()
        if (builder.anims.isEmpty()) throw RuntimeException("Chains must have at least one animation")
        val anim = ElifAnim(builder.anims.toList()).apply { shouldLoop = loop }
        anims.add(anim)
        return PostfixOp(anim)
    }
    fun elifElse(loop: Boolean = false, init: @Marker AnimationTreeBuilder<E, T>.() -> E): PostfixOp<E, T> {
        val builder = AnimationTreeBuilder<E, T>()
        val defaultAnim = builder.init()
        builder.anims.add(GenericAnim(defaultAnim))
        val anim = ElifElseAnim(builder.anims.toList()).apply { shouldLoop = loop }
        anims.add(anim)
        return PostfixOp(anim)
    }
    fun cond(anim: E, loop: Boolean = false, cond: T.() -> Boolean): PostfixOp<E, T> {
        val anim = ConditionalAnim(cond, anim).apply { shouldLoop = loop }
        anims.add(anim)
        return PostfixOp(anim)
    }
    fun cond(cond: T.() -> Boolean, loop: Boolean = false, init: @Marker AnimationTreeBuilder<E, T>.() -> Unit): PostfixOp<E, T> {
        val builder = AnimationTreeBuilder<E, T>()
        builder.init()
        if (builder.anims.size > 1) throw IllegalStateException("Conditional animations can only have one animation definition")
        else {
            val anim = ConditionalAnim(cond, builder.anims.first()).apply { shouldLoop = loop}
            anims.add(anim)
            return PostfixOp(anim)
        }
    }
}


internal class GenericAnim<E, T: NoState>(override val enumVal: E) : Anim<E, T>()
    where E : TEnum<E>, E : Enum<E> {
    override val anim = this
    override fun instantiate() = GenericAnim<E, T>(enumVal).apply { this@GenericAnim.instantiatePostfixes(this)  }
    override fun invokeOnEnd(obj: T) {
        onEnd?.invoke(obj)
    }
}

internal class ElifAnim<E, T: NoState>(val anims: List<Anim<E, T>>) : Anim<E, T>()
    where E : TEnum<E>, E : Enum<E> {
    @JvmSynthetic internal var actualAnim: Anim<E, T>? = null
    override val anim get() = actualAnim!!
    override val enumVal: E
        get() = actualAnim?.enumVal ?: throw ShouldNeverHappen()
    private fun init(obj: T) {
        repeat(anims.size) {
            val anim = anims[it]
            if (anim.canPlay(obj)) {
                actualAnim = anim
                return
            }
        }
    }
    override fun invokeOnEnd(obj: T) {
        onEnd?.invoke(obj)
        anim.invokeOnEnd(obj)
    }
    override fun instantiate() = ElifAnim<E, T>(buildList {
        anims.forEach { add(it.instantiate()) }
    }).apply { this@ElifAnim.instantiatePostfixes(this)  }
    override fun canPlay(obj: T): Boolean {
        init(obj)
        return actualAnim?.canPlay(obj) == true
    }
    override fun start(obj: T) {
        init(obj)
    }
}

internal class ElifElseAnim<E, T: NoState>(val anims: List<Anim<E, T>>) : Anim<E, T>()
    where E : TEnum<E>, E : Enum<E> {
    private var actualAnim = anims.last()
    override val anim get() = actualAnim
    override val enumVal: E
        get() = anim.enumVal
    override fun canPlay(obj: T): Boolean {
        init(obj)
        return actualAnim.canPlay(obj)
    }
    override fun instantiate() = ElifElseAnim<E, T>(buildList {
        anims.forEach { add(it.instantiate()) }
    }).apply { this@ElifElseAnim.instantiatePostfixes(this)  }
    private fun init(obj: T) {
        repeat(anims.size - 1) {
            val anim = anims[it]
            if (anim.canPlay(obj)) {
                actualAnim = anim
                return
            }
        }
        actualAnim = anims.last()
    }
    override fun invokeOnEnd(obj: T) {
        onEnd?.invoke(obj)
        anim.invokeOnEnd(obj)
    }
    override fun start(obj: T) {
        init(obj)
    }
}

internal class PickAnim<E, T: NoState>(val anims: List<Anim<E, T>>) : Anim<E, T>()
    where E : TEnum<E>, E : Enum<E> {
    private var actualAnim = anims.random()
    override val anim get() = actualAnim
    override val enumVal: E
        get() = anim.enumVal
    override fun instantiate() = PickAnim<E, T>(buildList {
        anims.forEach { add(it.instantiate()) }
    }).apply { this@PickAnim.instantiatePostfixes(this)  }

    override fun reset(obj: T) {
        val remaining = ArrayList(anims)
        while (remaining.isNotEmpty()) {
            val choice = remaining.removeAt(remaining.indices.random())
            if (choice === this || choice.canPlay(obj)) {
                actualAnim = choice
                return
            }
        }
        finished = true
    }
    override fun invokeOnEnd(obj: T) {
        onEnd?.invoke(obj)
        anim.invokeOnEnd(obj)
    }
}
internal class ConditionalAnim<E, T: NoState>(
    private val cond: T.() -> Boolean,
    override val anim: Anim<E, T>
) : Anim<E, T>()
    where E : TEnum<E>, E : Enum<E> {
    constructor(
        cond: T.() -> Boolean,
        enumVal: E
    ) : this(cond, GenericAnim(enumVal))
    override fun instantiate() = ConditionalAnim(cond, anim.instantiate()).apply {
        this@ConditionalAnim.instantiatePostfixes(this)
    }

    override fun invokeOnEnd(obj: T) {
        onEnd?.invoke(obj)
        anim.invokeOnEnd(obj)
    }
    override fun canPlay(obj: T) = cond(obj) && anim.canPlay(obj)
    override val enumVal get() = anim.enumVal
}

sealed class TreeAnimationHolder<E, T: NoState>
    where E : TEnum<E>, E : Enum<E>{
    abstract val anim: Anim<E, T>
    open val enumVal: E get() = anim.enumVal
    var tickCount = 0
    var animLength = 0; @JvmSynthetic internal set
    var shouldLoop = false
    var finished = false
    var playing = false
    var onEnd: (T.() -> Unit)? = null; @JvmSynthetic internal set
    var onTick: (T.() -> Unit)? = null; @JvmSynthetic internal set

    open fun start(obj: T) {}
    
    internal fun actuallyStart(obj: T) {
        start(obj)
        finished = false
        actuallyReset(obj)
    }
    abstract fun instantiate(): Anim<E, T>
    internal fun actuallyReset(obj: T) {
        tickCount = 0
        playing = false
        reset(obj)
        next(obj)
        animLength = enumVal.length
    }
    internal abstract fun invokeOnEnd(obj: T)
    fun instantiatePostfixes(new: TreeAnimationHolder<E, T>) {
        new.onEnd = onEnd
        new.onTick = onTick
    }
    fun invokeOnTick(obj: T) {
        onTick?.invoke(obj)
        if (anim.tickCount != 0) println(anim.tickCount)
        if (anim !== this) anim.invokeOnTick(obj)
    }
    fun tick(obj: T) {
        if (tickCount >= animLength) {
            invokeOnEnd(obj)
            actuallyReset(obj)
            if (!shouldLoop) finished = true
        }
        invokeOnTick(obj)
        tickCount++
    }

    open fun canPlay(obj: T) = true

    open fun reset(obj: T) {}

    open fun next(obj: T) {}

}

@DslMarker
@Target(AnnotationTarget.CLASS, AnnotationTarget.TYPE)
private annotation class Marker

val converter = ByteArrayConverter(9, {
    var buffer = ByteBuffer.allocate(9)
    buffer.putInt(it.entityId)
    buffer.putInt(it.enumIndex)
    buffer.put(if (it.loop) 1 else 0)
    buffer.array()
}) {
    EntityAnimationTreeData(
        it.int(0),
        it.int(4),
        it[8] == 1.toByte()
    )
}

data class EntityAnimationTreeData(val entityId: Int, val enumIndex: Int, val loop: Boolean)
class EntityAnimationTreePacket<E, T>(
    override val id: ResourceLocation,
    private val enumEntriesProvider: () -> EnumEntries<E>,
) : EndecPacket<EntityAnimationTreePacket<E, T>, EntityAnimationTreeData>(ByteArrayDelegateEndec(converter))
    where E : TEnum<E>, E : Enum<E>, T : TreeGeoEntity<E, T>, T: Entity  {

    private val enumEntries by lazy(enumEntriesProvider)

    override fun factory() = EntityAnimationTreePacket<E, T>(id, enumEntriesProvider)


    override fun handle(data: EntityAnimationTreeData, cx: PacketHandlerContext) {

        if (!cx.isServerbound) {
            cx.player?.let {
                val l = it.level() as ClientLevel
                @Suppress("UNCHECKED_CAST")
                val entity = l.getEntity(data.entityId) as? T ?: return
                val old = entity.tree.clientAnim
                entity.tree.setCAnim(enumEntries[data.enumIndex])
                val new = entity.tree.clientAnim!!
                entity.clientUpdate(old, new)
                old?.let { old ->
                    entity.stopAnimation(old.animName)
                }
                if (data.loop || old != new) {
                    entity.tree.onClientAnimationChange(old, new, data.loop)
                }

                if (new.hold) entity.playAndHoldAnimation(new.animName)
                else entity.playLoopingAnimation(new.animName)
                entity.tree.firstClientUpdate = true
            }
        }
    }
}