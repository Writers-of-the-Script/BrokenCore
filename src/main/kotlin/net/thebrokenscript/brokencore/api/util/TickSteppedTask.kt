package net.thebrokenscript.brokencore.api.util

class TickSteppedTask<T> private constructor(private var value: T & Any, private var completionCallback: (T) -> Unit, steps: List<Step<T>>) {

    private var stepIndex = 0
    private var currentStep = if (steps.isNotEmpty()) steps[0] else throw RuntimeException("Task must have at least one step")

    fun tick() {

    }
    class Step<T>(private val tickFunc: (T) -> T, private val endCond: (T) -> Boolean) {
        private var currentValue: T? = null
        fun tick(input: T) : Boolean {
            if (endCond(input)) {
                return true
            } else {
                currentValue = tickFunc(input)
                return false
            }
        }
    }
    companion object {
        operator fun <T> invoke(init: TaskBuilder<T>.() -> Unit): TickSteppedTask<T> {
            val task = TaskBuilder<T>()
            task.init()
            return TickSteppedTask(task.initialValue, task.callback(), task.stepList().toList())
        }
    }

    class TaskBuilder<T>  {
        lateinit var initialValue: T & Any
        private lateinit var completionCallback: (T) -> Unit
        private val steps = mutableListOf<Step<T>>()
        fun stepList() = steps.toList()
        fun callback() = completionCallback

        fun onComplete(func: (T) -> Unit) {
            completionCallback = func
        }

        fun step(func: StepBuilder<T>.() -> Unit) {
            val stepBuilder = StepBuilder<T>()
            stepBuilder.func()
            steps.add(Step(stepBuilder.tFun(), stepBuilder.endC()))
        }

        class StepBuilder<T>() {
            private lateinit var tickFuncV : (T) -> T
            private lateinit var endCondV : (T) -> Boolean
            fun tFun() = tickFuncV
            fun endC() = endCondV

            fun tickFunc(func: (T) -> T) {
                tickFuncV = func
            }
            fun endCond(func: (T) -> Boolean) {
                endCondV = func
            }
        }
    }
}