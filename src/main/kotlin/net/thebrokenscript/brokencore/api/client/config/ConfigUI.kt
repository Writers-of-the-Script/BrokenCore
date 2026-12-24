package net.thebrokenscript.brokencore.api.client.config

/**
 * Generic UI hint for config values.
 */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.PROPERTY)
annotation class UI(
    val mode: Mode = Mode.AUTO,
    val sliderStep: Double = 1.0,
    val label: String = ""
) {
    enum class Mode {
        /** Let the client decide which UI to use based on the type of the config value. */
        AUTO,
        /** Boolean values: use a checkbox. */
        CHECKBOX,
        /** Boolean values: use a left/right switch. */
        SWITCH,
        /** Boolean values: use a button with text "On"/"Off". */
        ON_OFF,
        /** Numeric values: use a slider. */
        SLIDER,
        /** Numeric values: use a text field. */
        TEXT,
        /** String lists: configure disabled random events. */
        EVENTS
    }
}