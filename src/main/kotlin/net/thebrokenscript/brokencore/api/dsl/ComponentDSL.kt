@file:JvmName("ComponentUtil")
@file:Suppress("unused", "NOTHING_TO_INLINE")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.ChatFormatting
import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.chat.contents.TranslatableContents
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation

inline val String?.c get(): Component = Component.nullToEmpty(this)
inline val String?.component get() = this.c

inline operator fun MutableComponent.plus(other: Component): MutableComponent = append(other)
inline operator fun Component.plus(other: Component): MutableComponent = mut().append(other)

@Suppress("EXTENSION_SHADOWED_BY_MEMBER")
inline operator fun String.plus(other: Component) = c + other

inline fun Component.mut(): MutableComponent = this as? MutableComponent ?: copy()

inline infix fun Component.with(other: StyleConfigurator.() -> Unit) = StyleConfigurator().apply(other).apply(mut())
inline infix fun String.with(other: StyleConfigurator.() -> Unit) = StyleConfigurator().apply(other).apply(c.mut())

inline infix fun Component.with(other: ChatFormatting): MutableComponent = mut().withStyle(other)
inline infix fun String.with(other: ChatFormatting): MutableComponent = c.mut().withStyle(other)

inline infix fun Component.with(other: Collection<ChatFormatting>): MutableComponent =
    mut().withStyle(*other.toTypedArray())

inline infix fun String.with(other: Collection<ChatFormatting>): MutableComponent = c.mut().withStyle(*other.toTypedArray())

inline val Component.black get(): MutableComponent = this with ChatFormatting.BLACK
inline val Component.darkBlue get(): MutableComponent = this with ChatFormatting.DARK_BLUE
inline val Component.darkGreen get(): MutableComponent = this with ChatFormatting.DARK_GREEN
inline val Component.darkAqua get(): MutableComponent = this with ChatFormatting.DARK_AQUA
inline val Component.darkRed get(): MutableComponent = this with ChatFormatting.DARK_RED
inline val Component.darkPurple get(): MutableComponent = this with ChatFormatting.DARK_PURPLE
inline val Component.gold get(): MutableComponent = this with ChatFormatting.GOLD
inline val Component.gray get(): MutableComponent = this with ChatFormatting.GRAY
inline val Component.darkGray get(): MutableComponent = this with ChatFormatting.DARK_GRAY
inline val Component.blue get(): MutableComponent = this with ChatFormatting.BLUE
inline val Component.green get(): MutableComponent = this with ChatFormatting.GREEN
inline val Component.aqua get(): MutableComponent = this with ChatFormatting.AQUA
inline val Component.red get(): MutableComponent = this with ChatFormatting.RED
inline val Component.lightPurple get(): MutableComponent = this with ChatFormatting.LIGHT_PURPLE
inline val Component.yellow get(): MutableComponent = this with ChatFormatting.YELLOW
inline val Component.white get(): MutableComponent = this with ChatFormatting.WHITE
inline val Component.obfuscated get(): MutableComponent = this with ChatFormatting.OBFUSCATED
inline val Component.bold get(): MutableComponent = this with ChatFormatting.BOLD
inline val Component.strikethrough get(): MutableComponent = this with ChatFormatting.STRIKETHROUGH
inline val Component.underline get(): MutableComponent = this with ChatFormatting.UNDERLINE
inline val Component.italic get(): MutableComponent = this with ChatFormatting.ITALIC
inline val Component.reset get(): MutableComponent = this with ChatFormatting.RESET

inline val String.black get(): MutableComponent = c.black
inline val String.darkBlue get(): MutableComponent = c.darkBlue
inline val String.darkGreen get(): MutableComponent = c.darkGreen
inline val String.darkAqua get(): MutableComponent = c.darkAqua
inline val String.darkRed get(): MutableComponent = c.darkRed
inline val String.darkPurple get(): MutableComponent = c.darkPurple
inline val String.gold get(): MutableComponent = c.gold
inline val String.gray get(): MutableComponent = c.gray
inline val String.darkGray get(): MutableComponent = c.darkGray
inline val String.blue get(): MutableComponent = c.blue
inline val String.green get(): MutableComponent = c.green
inline val String.aqua get(): MutableComponent = c.aqua
inline val String.red get(): MutableComponent = c.red
inline val String.lightPurple get(): MutableComponent = c.lightPurple
inline val String.yellow get(): MutableComponent = c.yellow
inline val String.white get(): MutableComponent = c.white
inline val String.obfuscated get(): MutableComponent = c.obfuscated
inline val String.bold get(): MutableComponent = c.bold
inline val String.strikethrough get(): MutableComponent = c.strikethrough
inline val String.underline get(): MutableComponent = c.underline
inline val String.italic get(): MutableComponent = c.italic
inline val String.reset get(): MutableComponent = c.reset

inline val ResourceLocation.black get(): MutableComponent = toString().black
inline val ResourceLocation.darkBlue get(): MutableComponent = toString().darkBlue
inline val ResourceLocation.darkGreen get(): MutableComponent = toString().darkGreen
inline val ResourceLocation.darkAqua get(): MutableComponent = toString().darkAqua
inline val ResourceLocation.darkRed get(): MutableComponent = toString().darkRed
inline val ResourceLocation.darkPurple get(): MutableComponent = toString().darkPurple
inline val ResourceLocation.gold get(): MutableComponent = toString().gold
inline val ResourceLocation.gray get(): MutableComponent = toString().gray
inline val ResourceLocation.darkGray get(): MutableComponent = toString().darkGray
inline val ResourceLocation.blue get(): MutableComponent = toString().blue
inline val ResourceLocation.green get(): MutableComponent = toString().green
inline val ResourceLocation.aqua get(): MutableComponent = toString().aqua
inline val ResourceLocation.red get(): MutableComponent = toString().red
inline val ResourceLocation.lightPurple get(): MutableComponent = toString().lightPurple
inline val ResourceLocation.yellow get(): MutableComponent = toString().yellow
inline val ResourceLocation.white get(): MutableComponent = toString().white
inline val ResourceLocation.obfuscated get(): MutableComponent = toString().obfuscated
inline val ResourceLocation.bold get(): MutableComponent = toString().bold
inline val ResourceLocation.strikethrough get(): MutableComponent = toString().strikethrough
inline val ResourceLocation.underline get(): MutableComponent = toString().underline
inline val ResourceLocation.italic get(): MutableComponent = toString().italic
inline val ResourceLocation.reset get(): MutableComponent = toString().reset

inline val Number.black get(): MutableComponent = toString().black
inline val Number.darkBlue get(): MutableComponent = toString().darkBlue
inline val Number.darkGreen get(): MutableComponent = toString().darkGreen
inline val Number.darkAqua get(): MutableComponent = toString().darkAqua
inline val Number.darkRed get(): MutableComponent = toString().darkRed
inline val Number.darkPurple get(): MutableComponent = toString().darkPurple
inline val Number.gold get(): MutableComponent = toString().gold
inline val Number.gray get(): MutableComponent = toString().gray
inline val Number.darkGray get(): MutableComponent = toString().darkGray
inline val Number.blue get(): MutableComponent = toString().blue
inline val Number.green get(): MutableComponent = toString().green
inline val Number.aqua get(): MutableComponent = toString().aqua
inline val Number.red get(): MutableComponent = toString().red
inline val Number.lightPurple get(): MutableComponent = toString().lightPurple
inline val Number.yellow get(): MutableComponent = toString().yellow
inline val Number.white get(): MutableComponent = toString().white
inline val Number.obfuscated get(): MutableComponent = toString().obfuscated
inline val Number.bold get(): MutableComponent = toString().bold
inline val Number.strikethrough get(): MutableComponent = toString().strikethrough
inline val Number.underline get(): MutableComponent = toString().underline
inline val Number.italic get(): MutableComponent = toString().italic
inline val Number.reset get(): MutableComponent = toString().reset

inline val <T> ResourceKey<T>.black get(): MutableComponent = location().black
inline val <T> ResourceKey<T>.darkBlue get(): MutableComponent = location().darkBlue
inline val <T> ResourceKey<T>.darkGreen get(): MutableComponent = location().darkGreen
inline val <T> ResourceKey<T>.darkAqua get(): MutableComponent = location().darkAqua
inline val <T> ResourceKey<T>.darkRed get(): MutableComponent = location().darkRed
inline val <T> ResourceKey<T>.darkPurple get(): MutableComponent = location().darkPurple
inline val <T> ResourceKey<T>.gold get(): MutableComponent = location().gold
inline val <T> ResourceKey<T>.gray get(): MutableComponent = location().gray
inline val <T> ResourceKey<T>.darkGray get(): MutableComponent = location().darkGray
inline val <T> ResourceKey<T>.blue get(): MutableComponent = location().blue
inline val <T> ResourceKey<T>.green get(): MutableComponent = location().green
inline val <T> ResourceKey<T>.aqua get(): MutableComponent = location().aqua
inline val <T> ResourceKey<T>.red get(): MutableComponent = location().red
inline val <T> ResourceKey<T>.lightPurple get(): MutableComponent = location().lightPurple
inline val <T> ResourceKey<T>.yellow get(): MutableComponent = location().yellow
inline val <T> ResourceKey<T>.white get(): MutableComponent = location().white
inline val <T> ResourceKey<T>.obfuscated get(): MutableComponent = location().obfuscated
inline val <T> ResourceKey<T>.bold get(): MutableComponent = location().bold
inline val <T> ResourceKey<T>.strikethrough get(): MutableComponent = location().strikethrough
inline val <T> ResourceKey<T>.underline get(): MutableComponent = location().underline
inline val <T> ResourceKey<T>.italic get(): MutableComponent = location().italic
inline val <T> ResourceKey<T>.reset get(): MutableComponent = location().reset

class StyleConfigurator {
    var format = mutableSetOf<ChatFormatting>()
    var hover: HoverEvent? = null
    var click: ClickEvent? = null

    var hoverText
        get() = hover?.getValue(HoverEvent.Action.SHOW_TEXT)
        set(value) {
            hover = if (value != null) HoverEvent(HoverEvent.Action.SHOW_TEXT, value) else null
        }

    fun apply(comp: MutableComponent): MutableComponent = comp.withStyle(*format.toTypedArray()).withStyle {
        var style = it

        hover?.let { style = style.withHoverEvent(hover) }
        click?.let { style = style.withClickEvent(click) }

        style
    }
}

val Component.translationKey get() = (contents as? TranslatableContents)?.key
fun Component.withReplacements(vararg values: Any) = translationKey?.let { Component.translatable(it, *values) }

infix fun Component.format(value: Any) = translationKey?.let { Component.translatable(it, value) }

infix fun Component.format(value: Collection<Any>) =
    translationKey?.let { Component.translatable(it, *value.toTypedArray()) }
