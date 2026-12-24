package net.thebrokenscript.brokencore.api.client.config

import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.*
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.narration.NarratableEntry
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component
import net.neoforged.fml.config.ModConfig
import net.neoforged.neoforge.common.ModConfigSpec
import net.thebrokenscript.brokencore.api.client.config.UI.Mode
import net.thebrokenscript.brokencore.api.config.Config
import net.thebrokenscript.brokencore.api.config.ConfigContainer
import net.thebrokenscript.brokencore.api.dsl.c
import net.thebrokenscript.brokencore.api.registry.BCRegistries
import org.lwjgl.glfw.GLFW
import kotlin.math.round
import kotlin.math.roundToInt
import kotlin.reflect.KProperty1
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.full.memberProperties
import net.minecraft.client.gui.components.Checkbox as McCheckbox

class BrokenConfigScreen(
    private val container: ConfigContainer,
    private val parent: Screen,
    private val rootTitle: Component = "${container.id} Configuration".c
) : Screen(rootTitle) {
    private data class StackNode(
        val label: String,
        val config: Config? = null,
        val eventToggleList: ValueBinding? = null
    )

    private data class UiHint(
        val mode: Mode = Mode.AUTO,
        val sliderStep: Double = 1.0,
        val label: String = ""
    )

    private data class ValueBinding(
        val root: Config.Base,
        val path: Config.CValue<*, *>,
        val hint: UiHint
    )

    private val configs = container.all().toSortedMap(compareBy { it.ordinal })
    private val stack = mutableListOf<StackNode>()
    private val bindings = mutableListOf<ValueBinding>()
    private val bindingByPath = mutableMapOf<Config.CValue<*, *>, ValueBinding>()

    private var originalSnapshot: Map<ValueBinding, Any?> = emptyMap()
    private var lastSavedSnapshot: Map<ValueBinding, Any?> = emptyMap()

    private lateinit var list: ConfigTreeList
    private lateinit var backButton: Button
    private lateinit var primaryButton: Button
    private lateinit var cancelButton: Button

    private var closing = false

    init {
        configs.values.forEach { collectBindings(it, it) }
        originalSnapshot = snapshotCurrent()
        lastSavedSnapshot = originalSnapshot
    }

    override fun init() {
        super.init()

        backButton = addRenderableWidget(
            Button.builder("<".c) { goBack() }
                .bounds(8, 8, 20, 20)
                .build()
        )

        val listTop = 36
        val listHeight = (height - listTop - 38).coerceAtLeast(64)
        list = addRenderableWidget(ConfigTreeList(listTop, listHeight))

        val buttonY = height - 28
        val cancelX = width - SIDE_PADDING - BUTTON_WIDTH
        val primaryX = cancelX - BUTTON_SPACING - BUTTON_WIDTH

        primaryButton = addRenderableWidget(
            Button.builder("Apply".c) { onPrimaryPressed() }
                .bounds(primaryX, buttonY, BUTTON_WIDTH, 20)
                .build()
        )

        cancelButton = addRenderableWidget(
            Button.builder(CommonComponents.GUI_CANCEL) { cancelAndClose() }
                .bounds(cancelX, buttonY, BUTTON_WIDTH, 20)
                .build()
        )

        rebuildRows()
    }

    override fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        renderBackground(guiGraphics, mouseX, mouseY, partialTick)
        super.render(guiGraphics, mouseX, mouseY, partialTick)

        guiGraphics.drawCenteredString(font, currentTitle(), width / 2, 14, 0xFFFFFF)
    }

    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            if (stack.isNotEmpty()) {
                goBack()
            } else {
                cancelAndClose()
            }

            return true
        }

        return super.keyPressed(keyCode, scanCode, modifiers)
    }

    override fun onClose() {
        if (!closing) {
            cancelAndClose()
        }
    }

    private fun onPrimaryPressed() {
        if (!hasAnyChanges()) return

        if (hasUnsavedChanges()) {
            applyChanges()
        } else {
            closeDone()
        }
    }

    private fun applyChanges() {
        val current = snapshotCurrent()
        saveChangedRoots(lastSavedSnapshot, current)
        lastSavedSnapshot = current
        refreshActionButtons()
    }

    private fun cancelAndClose() {
        if (closing) return

        val current = snapshotCurrent()
        if (snapshotsDiffer(current, originalSnapshot)) {
            restoreSnapshot(originalSnapshot)
        }

        val restored = snapshotCurrent()
        if (snapshotsDiffer(lastSavedSnapshot, restored)) {
            saveChangedRoots(lastSavedSnapshot, restored)
        }

        closeDone()
    }

    private fun closeDone() {
        if (closing) return

        closing = true
        minecraft?.setScreen(parent)
    }

    private fun goBack() {
        if (stack.isNotEmpty()) {
            stack.removeLast()
            rebuildRows()
        }
    }

    private fun openType(type: ModConfig.Type, config: Config.Base) {
        if (!canOpenType(type, config)) return

        stack += StackNode(typeLabel(type), config)
        rebuildRows()
    }

    private fun openGroup(group: Config.ConfigGroup) {
        stack += StackNode(prettyName(group.name), group.config)
        rebuildRows()
    }

    private fun rebuildRows() {
        list.clearRows()

        when (val current = stack.lastOrNull()) {
            null -> addRootRows()
            else -> current.eventToggleList?.let(::addEventToggleRows) ?: current.config?.let(::addConfigRows)
        }

        backButton.active = stack.isNotEmpty()
        refreshActionButtons()
    }

    private fun addRootRows() {
        for ((type, cfg) in configs) {
            val button = Button.builder(typeLabel(type).c) { openType(type, cfg) }
                .width(ROW_WIDTH)
                .build()

            val tooltip = when {
                !cfg.specification.isLoaded -> Tooltip.create("Config is not loaded yet.".c)
                !canOpenType(type, cfg) -> Tooltip.create("Server configuration is only available while in a world.".c)
                else -> null
            }

            button.active = tooltip == null
            button.tooltip = tooltip
            list.addRow(button)
        }
    }

    private fun addConfigRows(config: Config) {
        for (path in config.values()) {
            when (path) {
                is Config.ConfigGroup -> {
                    val button = Button.builder(prettyName(path.name).c) { openGroup(path) }
                        .width(ROW_WIDTH)
                        .build()

                    val groupComment = path.comment.filter { it.isNotBlank() }.joinToString("\n")
                    if (groupComment.isNotBlank()) {
                        button.tooltip = Tooltip.create(groupComment.c)
                    }

                    list.addRow(button)
                }

                is Config.CValue<*, *> -> {
                    val binding = bindingByPath[path] ?: continue
                    val label = StringWidget(LEFT_COLUMN_WIDTH, 20, displayName(binding).c, font).alignLeft()
                    val tooltip = valueTooltip(binding)
                    if (tooltip != null) {
                        label.tooltip = tooltip
                    }

                    val widget = createEditor(binding)
                    widget.tooltip = tooltip

                    list.addRow(label, widget)
                }
            }
        }
    }

    private fun addEventToggleRows(binding: ValueBinding) {
        val disabled = (currentValue(binding) as? List<*>)?.filterIsInstance<String>().orEmpty().toSet()
        for (event in BCRegistries.EVENT.keySet()) {
            val id = event.toString()
            list.addRow(
                McCheckbox.builder(id.c, font)
                    .maxWidth(ROW_WIDTH)
                    .selected(id !in disabled)
                    .onValueChange { _, enabled ->
                        val updated = (currentValue(binding) as? List<*>)?.filterIsInstance<String>()?.toMutableSet() ?: mutableSetOf()
                        if (enabled) updated.remove(id) else updated.add(id)
                        setValue(binding, updated.toList())
                    }
                    .build()
            )
        }
    }

    private fun createEditor(binding: ValueBinding): AbstractWidget {
        if (!binding.root.specification.isLoaded) {
            return Button.builder("Unavailable".c) { _ -> }
                .width(RIGHT_COLUMN_WIDTH)
                .build()
                .also { it.active = false }
        }

        val raw = currentValue(binding)
        if (binding.hint.mode == Mode.EVENTS && raw is List<*>) {
            return Button.builder("Configure".c) { openEventToggleList(binding) }
                .width(RIGHT_COLUMN_WIDTH)
                .build()
        }

        return when (raw) {
            is Boolean -> createBooleanEditor(binding, raw)
            is Int -> createIntEditor(binding, raw)
            is Long -> createLongEditor(binding, raw)
            is Double -> createDoubleEditor(binding, raw)
            is Enum<*> -> createEnumEditor(binding, raw)
            else -> Button.builder(raw.toString().c) { _ -> }
                .width(RIGHT_COLUMN_WIDTH)
                .build()
                .also { it.active = false }
        }
    }

    private fun openEventToggleList(binding: ValueBinding) {
        stack += StackNode(displayName(binding), eventToggleList = binding)
        rebuildRows()
    }

    private fun createBooleanEditor(binding: ValueBinding, value: Boolean): AbstractWidget {
        return when (binding.hint.mode) {
            Mode.SWITCH, Mode.ON_OFF -> CycleButton.onOffBuilder(value)
                .displayOnlyValue()
                .create(0, 0, RIGHT_COLUMN_WIDTH, 20, Component.empty()) { _, newValue ->
                    setValue(binding, newValue)
                }

            else -> McCheckbox.builder(Component.empty(), font)
                .maxWidth(RIGHT_COLUMN_WIDTH)
                .selected(value)
                .onValueChange { _, newValue -> setValue(binding, newValue) }
                .build()
        }
    }

    private fun createIntEditor(binding: ValueBinding, value: Int): AbstractWidget {
        val range = intRange(binding)
        val wantSlider = when (binding.hint.mode) {
            Mode.SLIDER -> true
            Mode.TEXT -> false
            else -> range != null && (range.second - range.first) in 1..256
        }

        if (wantSlider && range != null) {
            val step = binding.hint.sliderStep.roundToInt().coerceAtLeast(1)
            return IntSliderWidget(value, range.first, range.second, step) { setValue(binding, it) }
        }

        val box = EditBox(font, 0, 0, RIGHT_COLUMN_WIDTH, 20, Component.empty())
        box.setFilter { it.isEmpty() || it == "-" || it.toIntOrNull() != null }
        box.value = value.toString()
        box.setResponder { text ->
            val parsed = text.toIntOrNull()
            if (parsed != null && rangeAllows(binding, parsed)) {
                setValue(binding, parsed)
                box.setTextColor(EditBox.DEFAULT_TEXT_COLOR)
            } else {
                box.setTextColor(ERROR_TEXT_COLOR)
            }
        }
        return box
    }

    private fun createLongEditor(binding: ValueBinding, value: Long): AbstractWidget {
        val box = EditBox(font, 0, 0, RIGHT_COLUMN_WIDTH, 20, Component.empty())
        box.setFilter { it.isEmpty() || it == "-" || it.toLongOrNull() != null }
        box.value = value.toString()
        box.setResponder { text ->
            val parsed = text.toLongOrNull()
            if (parsed != null && rangeAllows(binding, parsed)) {
                setValue(binding, parsed)
                box.setTextColor(EditBox.DEFAULT_TEXT_COLOR)
            } else {
                box.setTextColor(ERROR_TEXT_COLOR)
            }
        }
        return box
    }

    private fun createDoubleEditor(binding: ValueBinding, value: Double): AbstractWidget {
        val range = doubleRange(binding)
        val wantSlider = when (binding.hint.mode) {
            Mode.SLIDER -> true
            Mode.TEXT -> false
            else -> false
        }

        if (wantSlider && range != null) {
            return DoubleSliderWidget(value, range.first, range.second, binding.hint.sliderStep) { setValue(binding, it) }
        }

        val box = EditBox(font, 0, 0, RIGHT_COLUMN_WIDTH, 20, Component.empty())
        box.setFilter { it.isEmpty() || it == "-" || it == "." || it == "-." || DOUBLE_INPUT.matches(it) }
        box.value = value.toString()
        box.setResponder { text ->
            val parsed = text.toDoubleOrNull()
            if (parsed != null && rangeAllows(binding, parsed)) {
                setValue(binding, parsed)
                box.setTextColor(EditBox.DEFAULT_TEXT_COLOR)
            } else {
                box.setTextColor(ERROR_TEXT_COLOR)
            }
        }
        return box
    }

    private fun createEnumEditor(binding: ValueBinding, value: Enum<*>): AbstractWidget {
        @Suppress("UNCHECKED_CAST")
        val entries = value.javaClass.enumConstants.toList()

        return CycleButton.builder<Enum<*>> { prettyName(it.name.lowercase()).c }
            .withValues(entries)
            .withInitialValue(value)
            .displayOnlyValue()
            .create(0, 0, RIGHT_COLUMN_WIDTH, 20, Component.empty()) { _, newValue ->
                setValue(binding, newValue)
            }
    }

    private fun setValue(binding: ValueBinding, value: Any) {
        @Suppress("UNCHECKED_CAST")
        val path = binding.path as Config.CValue<Any, ModConfigSpec.ConfigValue<Any>>
        val current = currentValue(binding)
        if (valuesEqual(current, value)) return

        path.set(value)
        refreshActionButtons()
    }

    private fun collectBindings(root: Config.Base, config: Config) {
        val properties = config::class.memberProperties.associateBy { it.name }
        for (path in config.values()) {
            when (path) {
                is Config.ConfigGroup -> collectBindings(root, path.config)
                is Config.CValue<*, *> -> {
                    val property = properties[path.name]
                    val hint = resolveUiHint(property)
                    val binding = ValueBinding(root, path, hint)
                    bindings += binding
                    bindingByPath[path] = binding
                }
            }
        }
    }

    private fun resolveUiHint(property: KProperty1<out Config, *>?): UiHint {
        if (property == null) return UiHint()

        val ui = property.findAnnotation<UI>() ?: return UiHint()
        return UiHint(ui.mode, ui.sliderStep, ui.label)
    }

    private fun displayName(binding: ValueBinding) = binding.hint.label.ifBlank { prettyName(binding.path.name) }

    private fun currentTitle(): Component {
        if (stack.isEmpty()) return rootTitle
        return stack.joinToString(" / ") { it.label }.c
    }

    private fun typeLabel(type: ModConfig.Type): String = when (type) {
        ModConfig.Type.CLIENT -> "Client"
        ModConfig.Type.COMMON -> "Server"
        ModConfig.Type.SERVER -> "Server"
        ModConfig.Type.STARTUP -> "Startup"
    }

    private fun canOpenType(type: ModConfig.Type, config: Config.Base): Boolean {
        if (!config.specification.isLoaded) return false
        if (type == ModConfig.Type.SERVER && minecraft?.level == null) return false
        return true
    }

    private fun valueTooltip(binding: ValueBinding): Tooltip? {
        val comment = valueSpec(binding)?.comment?.trim().orEmpty()
        return if (comment.isBlank()) null else Tooltip.create(comment.c)
    }

    private fun valueSpec(binding: ValueBinding): ModConfigSpec.ValueSpec? =
        runCatching { binding.path.value.spec }.getOrNull()

    private fun intRange(binding: ValueBinding): Pair<Int, Int>? {
        val range = rangeOf(binding) ?: return null
        val min = (range.min as? Number)?.toInt() ?: return null
        val max = (range.max as? Number)?.toInt() ?: return null
        return if (max > min) min to max else null
    }

    private fun doubleRange(binding: ValueBinding): Pair<Double, Double>? {
        val range = rangeOf(binding) ?: return null
        val min = (range.min as? Number)?.toDouble() ?: return null
        val max = (range.max as? Number)?.toDouble() ?: return null
        return if (max > min && min.isFinite() && max.isFinite()) min to max else null
    }

    private fun rangeAllows(binding: ValueBinding, value: Any): Boolean {
        val range = rangeOf(binding) ?: return true
        return runCatching { range.test(value) }.getOrDefault(true)
    }

    private fun rangeOf(binding: ValueBinding): ModConfigSpec.Range<*>? {
        val spec = valueSpec(binding) ?: return null
        return runCatching {
            spec.javaClass.getMethod("getRange").invoke(spec) as? ModConfigSpec.Range<*>
        }.getOrNull()
    }

    private fun currentValue(binding: ValueBinding): Any {
        @Suppress("UNCHECKED_CAST")
        val path = binding.path as Config.CValue<Any, ModConfigSpec.ConfigValue<Any>>
        return runCatching { path.get() }.getOrElse { path.default }
    }

    private fun snapshotCurrent(): Map<ValueBinding, Any?> {
        val map = LinkedHashMap<ValueBinding, Any?>(bindings.size)
        for (binding in bindings) {
            map[binding] = deepCopy(currentValue(binding))
        }
        return map
    }

    private fun restoreSnapshot(snapshot: Map<ValueBinding, Any?>) {
        for (binding in bindings) {
            if (!binding.root.specification.isLoaded) continue
            val target = snapshot[binding] ?: continue
            @Suppress("UNCHECKED_CAST")
            val path = binding.path as Config.CValue<Any, ModConfigSpec.ConfigValue<Any>>
            path.set(deepCopy(target) as Any)
        }
    }

    private fun saveChangedRoots(before: Map<ValueBinding, Any?>, after: Map<ValueBinding, Any?>) {
        val changedRoots = linkedSetOf<Config.Base>()
        for (binding in bindings) {
            if (!valuesEqual(before[binding], after[binding])) {
                changedRoots += binding.root
            }
        }

        for (root in changedRoots) {
            if (!root.specification.isLoaded) continue
            runCatching { root.specification.save() }
        }
    }

    private fun snapshotsDiffer(a: Map<ValueBinding, Any?>, b: Map<ValueBinding, Any?>): Boolean {
        for (binding in bindings) {
            if (!valuesEqual(a[binding], b[binding])) {
                return true
            }
        }
        return false
    }

    private fun hasUnsavedChanges(): Boolean = snapshotsDiffer(snapshotCurrent(), lastSavedSnapshot)
    private fun hasAnyChanges(): Boolean = snapshotsDiffer(snapshotCurrent(), originalSnapshot)

    private fun refreshActionButtons() {
        if (!::primaryButton.isInitialized || !::cancelButton.isInitialized) return

        val anyChanges = hasAnyChanges()
        val unsavedChanges = hasUnsavedChanges()

        when {
            !anyChanges -> {
                primaryButton.message = "Apply".c
                primaryButton.active = false
            }

            unsavedChanges -> {
                primaryButton.message = "Apply".c
                primaryButton.active = true
            }

            else -> {
                primaryButton.message = CommonComponents.GUI_DONE
                primaryButton.active = true
            }
        }

        cancelButton.active = true
    }

    private fun prettyName(raw: String): String {
        return raw
            .split(Regex("(?=[A-Z])|\\.|_"))
            .filter { it.isNotBlank() }
            .joinToString(" ") {
                it.replaceFirstChar { c ->
                    if (c.isLowerCase()) c.titlecase() else c.toString()
                }
            }
    }

    private fun deepCopy(value: Any?): Any? = when (value) {
        null -> null
        is ByteArray -> value.clone()
        is IntArray -> value.clone()
        is LongArray -> value.clone()
        is DoubleArray -> value.clone()
        is FloatArray -> value.clone()
        is ShortArray -> value.clone()
        is BooleanArray -> value.clone()
        is CharArray -> value.clone()
        is List<*> -> value.map(::deepCopy)
        is Set<*> -> value.map(::deepCopy).toSet()
        is Map<*, *> -> value.entries.associate { deepCopy(it.key) to deepCopy(it.value) }
        else -> value
    }

    private fun valuesEqual(a: Any?, b: Any?): Boolean {
        return when {
            a is ByteArray && b is ByteArray -> a.contentEquals(b)
            a is IntArray && b is IntArray -> a.contentEquals(b)
            a is LongArray && b is LongArray -> a.contentEquals(b)
            a is DoubleArray && b is DoubleArray -> a.contentEquals(b)
            a is FloatArray && b is FloatArray -> a.contentEquals(b)
            a is ShortArray && b is ShortArray -> a.contentEquals(b)
            a is BooleanArray && b is BooleanArray -> a.contentEquals(b)
            a is CharArray && b is CharArray -> a.contentEquals(b)
            else -> a == b
        }
    }

    private inner class ConfigTreeList(y: Int, height: Int) : ContainerObjectSelectionList<ConfigRow>(
        minecraft!!,
        width,
        height,
        y,
        ROW_HEIGHT
    ) {
        init {
            centerListVertically = false
        }

        override fun getRowWidth() = ROW_WIDTH

        fun addRow(left: AbstractWidget, right: AbstractWidget? = null) {
            addEntry(ConfigRow(left, right))
        }

        fun clearRows() {
            clearEntries()
        }
    }

    private inner class ConfigRow(
        private val left: AbstractWidget,
        private val right: AbstractWidget?
    ) : ContainerObjectSelectionList.Entry<ConfigRow>() {
        private val children = if (right == null) listOf(left) else listOf(left, right)

        override fun render(
            guiGraphics: GuiGraphics,
            index: Int,
            top: Int,
            leftPos: Int,
            width: Int,
            height: Int,
            mouseX: Int,
            mouseY: Int,
            hovering: Boolean,
            partialTick: Float
        ) {
            val baseX = this@BrokenConfigScreen.width / 2 - ROW_WIDTH / 2
            left.setPosition(baseX, top)
            left.render(guiGraphics, mouseX, mouseY, partialTick)

            right?.let {
                it.setPosition(baseX + LEFT_COLUMN_WIDTH + COLUMN_GAP, top)
                it.render(guiGraphics, mouseX, mouseY, partialTick)
            }
        }

        override fun children(): List<GuiEventListener> = children
        override fun narratables(): List<NarratableEntry> = children
    }

    private inner class IntSliderWidget(
        value: Int,
        private val min: Int,
        private val max: Int,
        private val step: Int,
        private val callback: (Int) -> Unit
    ) : AbstractSliderButton(0, 0, RIGHT_COLUMN_WIDTH, 20, Component.empty(), normalize(value, min, max)) {
        private var current = value

        init {
            updateMessage()
        }

        override fun updateMessage() {
            message = current.toString().c
        }

        override fun applyValue() {
            val next = denormalize(this.value)
            if (next != current) {
                current = next
                callback(next)
            }
            updateMessage()
        }

        private fun denormalize(normalized: Double): Int {
            if (max <= min) return min

            val span = max - min
            val snapped = ((normalized * span) / step).roundToInt() * step + min
            return snapped.coerceIn(min, max)
        }
    }

    private inner class DoubleSliderWidget(
        value: Double,
        private val min: Double,
        private val max: Double,
        step: Double,
        private val callback: (Double) -> Unit
    ) : AbstractSliderButton(0, 0, RIGHT_COLUMN_WIDTH, 20, Component.empty(), normalize(value, min, max)) {
        private val sliderStep = if (step > 0.0 && step.isFinite()) step else 0.1
        private var current = value

        init {
            updateMessage()
        }

        override fun updateMessage() {
            message = "%s".format(current).c
        }

        override fun applyValue() {
            val next = denormalize(this.value)
            if (next != current) {
                current = next
                callback(next)
            }
            updateMessage()
        }

        private fun denormalize(normalized: Double): Double {
            if (max <= min) return min

            val raw = min + normalized.coerceIn(0.0, 1.0) * (max - min)
            val snapped = round((raw - min) / sliderStep) * sliderStep + min
            return snapped.coerceIn(min, max)
        }
    }

    companion object {
        private const val ROW_WIDTH = 310
        private const val ROW_HEIGHT = 24
        private const val LEFT_COLUMN_WIDTH = 150
        private const val RIGHT_COLUMN_WIDTH = 150
        private const val COLUMN_GAP = 10
        private const val BUTTON_WIDTH = 74
        private const val BUTTON_SPACING = 4
        private const val SIDE_PADDING = 10
        private const val ERROR_TEXT_COLOR = 0xFFFF0000.toInt()
        private val DOUBLE_INPUT = Regex("^-?(\\d+)?(\\.\\d*)?$")

        private fun normalize(value: Int, min: Int, max: Int): Double {
            if (max <= min) return 0.0
            return ((value - min).toDouble() / (max - min).toDouble()).coerceIn(0.0, 1.0)
        }

        private fun normalize(value: Double, min: Double, max: Double): Double {
            if (max <= min) return 0.0
            return ((value - min) / (max - min)).coerceIn(0.0, 1.0)
        }
    }
}
