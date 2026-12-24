package net.thebrokenscript.brokencore.api.config

import net.neoforged.fml.config.ModConfig
import net.neoforged.neoforge.common.ModConfigSpec
import net.neoforged.neoforge.common.ModConfigSpec.*
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.util.onceSet
import net.thebrokenscript.brokencore.api.util.valOf
import org.jetbrains.annotations.ApiStatus
import kotlin.properties.PropertyDelegateProvider
import kotlin.properties.ReadOnlyProperty
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

/**
 * Base class for all configurations.
 * Use [Base] for top-level configs and [SubGroup] for nested groups.
 * Use the property factories to create config values, like such:
 * ```kotlin
 * class MyConfig : Config.Base(ModConfig.Type.SERVER) {
 *     var myBoolean by b(true, "This is a boolean value.")
 *     var myInt by i(5, 0, 10, "This is an integer value between 0 and 10.")
 *     var myDouble by d(0.5, 0.0, 1.0, "This is a double value between 0.0 and 1.0.")
 *     var myEnum by e(MyEnum.VALUE1, "This is an enum value.")
 *     val myGroup by nested<MySubGroup>("This is a nested group.")
 * }
 * class MySubGroup : Config.SubGroup() {
 *    var anotherBoolean by b(false, "Another boolean in a subgroup.")
 *    // You can nest subgroups as well.
 *    val anotherGroup by nested<AnotherSubGroup>("Another nested group.")
 *    ...
 * }
 * enum class MyEnum { VALUE1, VALUE2, VALUE3 }
 * ```
 *
 * You nay override [onLoad], [onReload], and [onUnload] to perform actions
 * when the config is loaded, reloaded, or unloaded.
 * Make sure to call `super` to propagate the call to child configs.
 *
 * Credits to the Create Mod team for the original basis of this implementation (although heavily modified).
 * Ponder is licensed under the [MIT License](https://github.com/Creators-of-Create/Ponder/blob/mc1.20.1/dev/LICENSE)
 * @see ConfigContainer
 */
abstract class Config {
    abstract val name: String

    protected val allValues = mutableListOf<ConfigPath>()
    protected val children = mutableListOf<SubGroup>()

    fun registerAll(builder: Builder) {
        allValues.forEach { it.register(builder) }
    }

    open fun genLang(reg: BrokenReg) {
        children.forEach { it.genLang(reg) }
    }

    protected fun BrokenReg.addConfigLang(name: String) {
        val path = "${this.modId}.configuration.$name"
        this.data.lang[path] = name.split(Regex("(?=[A-Z])|\\."))
            .joinToString(" ") {
                it.replaceFirstChar { f ->
                    if (f.isLowerCase()) f.titlecase() else f.toString()
                }
            }
    }

    open fun onLoad() = children.forEach(Config::onLoad)
    open fun onReload() = children.forEach(Config::onReload)
    open fun onUnload() = children.forEach(Config::onUnload)

    fun values() = allValues.toList()

    /**
     * Creates a [ConfigValue] by configuring the provided [Builder].
     */
    fun interface IValueProvider<V : Any, T : ConfigValue<V>> {
        /**
         * Applies this provider to the given [Builder] to create a [ConfigValue].
         */
        fun apply(builder: Builder): T
    }

    /**
     * A path in the config tree, either a [value][CValue] or a [group][ConfigGroup].
     * @param name The name of the config path.
     */
    abstract class ConfigPath(val name: String) {

        /**
         * Register this config path with the given [Builder].
         */
        abstract fun register(builder: Builder)
    }

    /**
     * A configuration value that can be read and written to.
     * Wraps a [ConfigValue] and provides property delegation.
     * Use the property factories to create instances of this class.
     * @param V The type of the value (e.g., Boolean, Int, Float, Enum, etc.)
     */
    open class CValue<V : Any, T : ConfigValue<V>>(
        name: String,
        private val provider: IValueProvider<V, T>,
        private vararg val comment: String
    ) : ReadWriteProperty<Config, V>, ConfigPath(name) {

        internal var value by onceSet<T>()
            private set

        override fun register(builder: Builder) {
            value = provider.apply(builder.comment(*comment))
        }

        fun get(): V = value.get()
        fun set(v: V) {
            value.set(v)
            println("Set config value '$name' to '$v'")
        }
        val default: V get() = value.default

        override fun getValue(thisRef: Config, property: KProperty<*>): V = get()
        override fun setValue(thisRef: Config, property: KProperty<*>, value: V) = set(value)
    }

    // region Property Factories
    protected fun b(default: Boolean, vararg comment: String): PropertyDelegateProvider<Config, ConfigBool> {
        return Factory { name -> ConfigBool(name, default, *comment) }
    }

    protected fun d(
        current: Double,
        min: Double = Double.NEGATIVE_INFINITY,
        max: Double = Double.POSITIVE_INFINITY,
        vararg comment: String
    ): PropertyDelegateProvider<Config, ConfigDouble> {
        return Factory { name -> ConfigDouble(name, current, min, max, *comment) }
    }

    protected fun <E : Enum<E>> e(default: E, vararg comment: String): PropertyDelegateProvider<Config, ConfigEnum<E>> {
        return Factory { name -> ConfigEnum(name, default, *comment) }
    }

    protected fun i(
        current: Int,
        min: Int = Int.MIN_VALUE,
        max: Int = Int.MAX_VALUE,
        vararg comment: String
    ): PropertyDelegateProvider<Config, ConfigInt> {
        return Factory { name -> ConfigInt(name, current, min, max, *comment) }
    }

    protected fun l(
        current: Long,
        min: Long = Long.MIN_VALUE,
        max: Long = Long.MAX_VALUE,
        vararg comment: String
    ): PropertyDelegateProvider<Config, ConfigLong> {
        return Factory { name -> ConfigLong(name, current, min, max, *comment) }
    }

    protected fun <T : Any> list(
        adder: () -> T,
        vararg comment: String,
        initial: List<T> = emptyList(),
        validator: (Any) -> Boolean = { true }
    ): PropertyDelegateProvider<Config, ConfigList<T>> {
        return Factory { name -> ConfigList(name, initial, adder, validator, *comment) }
    }

    protected fun <T : SubGroup> nested(ctor: () -> T, vararg comment: String): PropertyDelegateProvider<Config, ReadOnlyProperty<Config, T>> {
        return GroupFactory(ctor, comment)
    }

    protected inline fun <reified T : SubGroup> nested(vararg comment: String): PropertyDelegateProvider<Config, ReadOnlyProperty<Config, T>> {
        val constructor = T::class.constructors.firstOrNull { it.parameters.isEmpty() }
            ?: throw IllegalArgumentException("ConfigSubGroup ${T::class} must have a single empty constructor")
        return nested({ constructor.call() }, *comment)
    }

    /**
     * For more advanced use cases, you can create a custom config value using this factory.
     * The provided constructor is given the [Builder] and the name of the config value,
     * and must return a [ConfigValue] of the desired type.
     * Note that the [Builder] is already commented with the provided comments.
     * Example usage:
     * ```kotlin
     * var myList by custom({ builder, name ->
     *     // Define a list of strings
     *     builder.defineList(name, mutableListOf<String>()) { it is String }
     *         as ModConfigSpec.ConfigValue<MutableList<String>>
     * }, "This is a list of strings.")
     * ```
     *
     * still WIP, if I can find a way to clean the API up later then this will change.
     */
    @ApiStatus.Experimental
    protected fun <V : Any, T : ConfigValue<V>> custom(
        ctor: (Builder, String) -> T,
        vararg comment: String
    ): PropertyDelegateProvider<Config, CValue<V, T>> {
        return Factory { name ->
            CValue(name, { builder -> ctor(builder, name) }, *comment)
        }
    }

    private inner class Factory<V : Any, T : ConfigValue<V>, C : CValue<V, T>>(
        private val ctor: (String) -> C,
    ) : PropertyDelegateProvider<Config, C> {
        override fun provideDelegate(thisRef: Config, property: KProperty<*>): C {
            val v = ctor(property.name)
            allValues.add(v)
            return v
        }
    }

    private inner class GroupFactory<T : SubGroup>(
        private val ctor: () -> T,
        private val comment: Array<out String>
    ) : PropertyDelegateProvider<Config, ReadOnlyProperty<Config, T>> {
        override fun provideDelegate(thisRef: Config, property: KProperty<*>): ReadOnlyProperty<Config, T> {
            val config = ctor()
            config.name = property.name
            val group = ConfigGroup(config, *comment)
            allValues.add(group)

            children.add(config)
            return valOf(config)
        }
    }
    // endregion

    // region Specific Config Types
    class ConfigBool(
        name: String,
        def: Boolean,
        vararg comment: String
    ) : CValue<Boolean, BooleanValue>(name, { it.define(name, def) }, *comment)

    class ConfigDouble(
        name: String,
        current: Double,
        min: Double,
        max: Double,
        vararg comment: String
    ) : CValue<Double, DoubleValue>(name, { it.defineInRange(name, current, min, max) }, *comment)

    class ConfigEnum<E : Enum<E>>(
        name: String,
        defaultValue: E,
        vararg comment: String
    ) : CValue<E, EnumValue<E>>(name, { it.defineEnum(name, defaultValue) }, *comment)

    class ConfigInt(
        name: String,
        current: Int,
        min: Int,
        max: Int,
        vararg comment: String
    ) : CValue<Int, IntValue>(name, { it.defineInRange(name, current, min, max) }, *comment)

    class ConfigLong(
        name: String,
        current: Long,
        min: Long,
        max: Long,
        vararg comment: String
    ) : CValue<Long, LongValue>(name, { it.defineInRange(name, current, min, max) }, *comment)

    class ConfigList<T : Any>(
        name: String,
        initial: List<T>,
        adder: () -> T,
        validator: (Any) -> Boolean,
        vararg comment: String
    ) : CValue<List<T>, ConfigValue<List<T>>>(name, { it.defineList(name, initial, adder, validator) }, *comment)

    class ConfigGroup(
        val config: SubGroup,
        vararg val comment: String
    ) : ConfigPath(config.name) {
        override fun register(builder: Builder) {
            builder.comment(*comment).push(name)
            config.registerAll(builder)
            builder.pop()
        }
    }
    // endregion

    /**
     * Use this for top-level configs.
     * The config side [CLIENT][ModConfig.Type.CLIENT], [COMMON][ModConfig.Type.COMMON],
     * [SERVER][ModConfig.Type.SERVER], or [STARTUP][ModConfig.Type.STARTUP] is required.
     *
     * Note: To save your config, call `specification.save()`. This will not happen automatically.
     */
    open class Base(val type: ModConfig.Type) : Config() {
        override val name: String = type.name.lowercase()

        var specification by onceSet<ModConfigSpec>()
            internal set

        override fun genLang(reg: BrokenReg) {
            specification.values.valueMap().keys.forEach { k ->
                reg.addConfigLang(k)
            }

            super.genLang(reg)
        }
    }

    /**
     * Use this for nested config groups.
     * The name is automatically set to the property name.
     */
    open class SubGroup : Config() {
        override var name by onceSet<String>()
            internal set

        override fun genLang(reg: BrokenReg) {
            allValues.forEach { v ->
                reg.addConfigLang(v.name)
            }

            super.genLang(reg)
        }
    }
}