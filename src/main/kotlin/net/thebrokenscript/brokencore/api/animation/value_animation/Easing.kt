package net.thebrokenscript.brokencore.api.animation.value_animation

import net.minecraft.util.Mth
import kotlin.math.*


@Suppress("Unused")
interface Easing {
    /**
     * The basic function for easing.
     *
     * @param t the time (either frames or in seconds/milliseconds)
     * @param b the beginning value
     * @param c the value changed
     * @param d the duration time
     * @return the eased value
     */
    fun ease(t: Float, b: Float, c: Float, d: Float): Float = LINEAR.ease(t, b, c, d)

    fun ease(t: Float, b: Float, c: Float, d: Float, prevB: Float, nextC: Float): Float = ease(t, b, c, d)

    open class Elastic @JvmOverloads constructor(var amplitude: Float = -1f, var period: Float = 0f) : Easing

    class ElasticIn : Elastic {
        constructor(amplitude: Float, period: Float) : super(amplitude, period)
        constructor() : super()

        override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
            var t = t
            var a = this.amplitude
            var p = this.period
            if (t == 0f) return b
            if ((d.let { t /= it; t }) == 1f) return b + c
            if (p == 0f) p = d * .3f
            var s: Float
            if (a < abs(c)) {
                a = c
                s = p / 4
            } else s = p / (2 * Math.PI).toFloat() * asin((c / a).toDouble()).toFloat()
            return -(a * 2.0
                .pow((10 * (1.let { t -= it; t })).toDouble())
                .toFloat() * sin((t * d - s) * (2 * Math.PI) / p).toFloat()) + b
        }
    }

    class ElasticOut : Elastic {
        constructor(amplitude: Float, period: Float) : super(amplitude, period)
        constructor() : super()

        override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
            var t = t
            var a = this.amplitude
            var p = this.period
            if (t == 0f) return b
            if ((d.let { t /= it; t }) == 1f) return b + c
            if (p == 0f) p = d * .3f
            var s: Float
            if (a < abs(c)) {
                a = c
                s = p / 4
            } else s = p / (2 * Math.PI).toFloat() * asin((c / a).toDouble()).toFloat()
            return a * 2.0.pow((-10 * t).toDouble()).toFloat() * sin((t * d - s) * (2 * Math.PI) / p).toFloat() + c + b
        }
    }

    class ElasticInOut : Elastic {
        constructor(amplitude: Float, period: Float) : super(amplitude, period)
        constructor() : super()

        override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
            var t = t
            var a = this.amplitude
            var p = this.period
            if (t == 0f) return b
            if ((d / 2.let { t /= it; t }) == 2f) return b + c
            if (p == 0f) p = d * (.3f * 1.5f)
            var s: Float
            if (a < abs(c)) {
                a = c
                s = p / 4f
            } else s = p / (2 * Math.PI).toFloat() * asin((c / a).toDouble()).toFloat()
            if (t < 1) return -.5f * (a * 2.0
                .pow((10 * (1.let { t -= it; t })).toDouble())
                .toFloat() * sin((t * d - s) * (2 * Math.PI) / p).toFloat()) + b
            return a * 2.0
                .pow((-10 * (1.let { t -= it; t })).toDouble())
                .toFloat() * sin((t * d - s) * (2 * Math.PI) / p).toFloat() * .5f + c + b
        }
    }

    open class Back @JvmOverloads constructor(var overshoot: Float = DEFAULT_OVERSHOOT) : Easing {
        companion object {
            const val DEFAULT_OVERSHOOT: Float = 1.70158f
        }
    }

    class BackIn : Back {
        constructor() : super()
        constructor(overshoot: Float) : super(overshoot)

        override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
            var t = t
            val s = this.overshoot
            return c * (d.let { t /= it; t }) * t * ((s + 1) * t - s) + b
        }
    }

    class BackOut : Back {
        constructor() : super()
        constructor(overshoot: Float) : super(overshoot)

        override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
            var t = t
            val s = this.overshoot
            return c * (((t / d - 1).also { t = it }) * t * ((s + 1) * t + s) + 1) + b
        }
    }

    class BackInOut : Back {
        constructor() : super()
        constructor(overshoot: Float) : super(overshoot)

        override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
            var t = t
            var s = this.overshoot
            if ((d / 2.let { t /= it; t }) < 1) return c / 2 * (t * t * (((1.525f.let { s *= it; s }) + 1) * t - s)) + b
            return c / 2 * ((2.let { t -= it; t }) * t * (((1.525f.let { s *= it; s }) + 1) * t + s) + 2) + b
        }
    }

    companion object {

        fun easingFromString(string: String): Easing {
            return when (string) {
                "catmulrom" -> CATMULROM
                "step" -> STEP
                "easeInOutBounce" -> BOUNCE_IN_OUT
                "easeInBounce" -> BOUNCE_IN
                "easeOutBounce" -> BOUNCE_OUT
                "easeInOutCirc" -> CIRC_IN_OUT
                "easeInCirc" -> CIRC_IN
                "easeOutCirc" -> CIRC_OUT
                "easeInOutQuint" -> QUINTIC_IN_OUT
                "easeInQuint" -> QUINTIC_IN
                "easeOutQuint" -> QUINTIC_OUT
                "easeInOutQuart" -> QUARTIC_IN_OUT
                "easeInQuart" -> QUARTIC_IN
                "easeOutQuart" -> QUARTIC_OUT
                "easeInOutCubic" -> CUBIC_IN_OUT
                "easeInCubic" -> CUBIC_IN
                "easeOutCubic" -> CUBIC_OUT
                "easeInOutExp" -> EXPO_IN_OUT
                "easeOutExp" -> EXPO_OUT
                "easeInExp" -> EXPO_IN
                "easeInOutBack" -> BACK_IN_OUT
                "easeOutBack" -> BACK_OUT
                "easeInBack" -> BACK_IN
                "easeInOutSine" -> SINE_IN_OUT
                "easeOutSine" -> SINE_OUT
                "easeInSine" -> SINE_IN
                "easeInOutElastic" -> ELASTIC_IN_OUT
                "easeOutElastic" -> ELASTIC_OUT
                "easeInElastic" -> ELASTIC_IN
                else -> LINEAR
            }
        }

        val STEP: Easing = object : Easing {
            override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
                return b
            }
        }

        val CATMULROM: Easing = object : Easing {
            override fun ease(t: Float, b: Float, c: Float, d: Float, prevB: Float, nextC: Float): Float {
                val delta = t / d
                return Mth.catmullrom(delta, prevB, b, c, nextC)
            }
        }

        val LINEAR: Easing = object : Easing {
            override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
                return b + (t / d) * (c - b)
            }
        }

        val QUAD_IN: Easing = object : Easing {
            override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
                var t = t
                return c * (d.let { t /= it; t }) * t + b
            }
        }

        val QUAD_OUT: Easing = object : Easing {
            override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
                var t = t
                return -c * (d.let { t /= it; t }) * (t - 2) + b
            }
        }

        val QUAD_IN_OUT: Easing = object : Easing {
            override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
                var t = t
                if ((d / 2.let { t /= it; t }) < 1) return c / 2 * t * t + b
                return -c / 2 * ((--t) * (t - 2) - 1) + b
            }
        }


        val CUBIC_IN: Easing = object : Easing {
            override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
                var t = t
                return c * (d.let { t /= it; t }) * t * t + b
            }
        }

        val CUBIC_OUT: Easing = object : Easing {
            override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
                var t = t
                return c * (((t / d - 1).also { t = it }) * t * t + 1) + b
            }
        }

        val CUBIC_IN_OUT: Easing = object : Easing {
            override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
                val delta = if (t < 0.5) 4 * t * t * t else (d - (-2 * t + 2).toDouble().pow(3.0) / 2).toFloat()

                //if ((t/=d/2) < 1) return c/2*t*t*t + b;
                return LINEAR.ease(delta, b, c, d)
            }
        }

        val QUARTIC_IN: Easing = object : Easing {
            override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
                var t = t
                return c * (d.let { t /= it; t }) * t * t * t + b
            }
        }


        val QUARTIC_OUT: Easing = object : Easing {
            override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
                var t = t
                return -c * (((t / d - 1).also { t = it }) * t * t * t - 1) + b
            }
        }

        val QUARTIC_IN_OUT: Easing = object : Easing {
            override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
                var t = t
                if ((d / 2.let { t /= it; t }) < 1) return c / 2 * t * t * t * t + b
                return -c / 2 * ((2.let { t -= it; t }) * t * t * t - 2) + b
            }
        }

        val QUINTIC_IN: Easing = object : Easing {
            override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
                var t = t
                return c * (d.let { t /= it; t }) * t * t * t * t + b
            }
        }


        val QUINTIC_OUT: Easing = object : Easing {
            override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
                var t = t
                return c * (((t / d - 1).also { t = it }) * t * t * t * t + 1) + b
            }
        }

        val QUINTIC_IN_OUT: Easing = object : Easing {
            override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
                var t = t
                if ((d / 2.let { t /= it; t }) < 1) return c / 2 * t * t * t * t * t + b
                return c / 2 * ((2.let { t -= it; t }) * t * t * t * t + 2) + b
            }
        }


        val SINE_IN: Easing = object : Easing {
            override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
                return -c * cos(t / d * (Math.PI / 2)).toFloat() + c + b
            }
        }

        val SINE_OUT: Easing = object : Easing {
            override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
                return c * sin(t / d * (Math.PI / 2)).toFloat() + b
            }
        }


        val SINE_IN_OUT: Easing = object : Easing {
            override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
                return -c / 2 * (cos(Math.PI * t / d).toFloat() - 1) + b
            }
        }

        val EXPO_IN: Easing = object : Easing {
            override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
                return if (t == 0f) b else c * 2.0.pow((10 * (t / d - 1)).toDouble()).toFloat() + b
            }
        }

        val EXPO_OUT: Easing = object : Easing {
            override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
                return if (t == d) b + c else c * (-2.0.pow((-10 * t / d).toDouble()).toFloat() + 1) + b
            }
        }

        val EXPO_IN_OUT: Easing = object : Easing {
            override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
                var t = t
                if (t == 0f) return b
                if (t == d) return b + c
                if ((d / 2.let { t /= it; t }) < 1) return c / 2 * 2.0.pow((10 * (t - 1)).toDouble()).toFloat() + b
                return c / 2 * (-2.0.pow((-10 * --t).toDouble()).toFloat() + 2) + b
            }
        }


        val CIRC_IN: Easing = object : Easing {
            override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
                var t = t
                return -c * (sqrt((1 - (d.let { t /= it; t }) * t).toDouble()).toFloat() - 1) + b
            }
        }


        val CIRC_OUT: Easing = object : Easing {
            override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
                var t = t
                return c * sqrt((1 - ((t / d - 1).also { t = it }) * t).toDouble()).toFloat() + b
            }
        }

        val CIRC_IN_OUT: Easing = object : Easing {
            override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
                var t = t
                if ((d / 2.let { t /= it; t }) < 1) return -c / 2 * (sqrt((1 - t * t).toDouble()).toFloat() - 1) + b
                return c / 2 * (sqrt((1 - (2.let { t -= it; t }) * t).toDouble()).toFloat() + 1) + b
            }
        }


        val ELASTIC_IN: Elastic = ElasticIn()

        val ELASTIC_OUT: Elastic = ElasticOut()

        val ELASTIC_IN_OUT: Elastic = ElasticInOut()

        val BACK_IN: Back = BackIn()

        val BACK_OUT: Back = BackOut()

        val BACK_IN_OUT: Back = BackInOut()


        val BOUNCE_IN: Easing = object : Easing {
            override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
                return c - BOUNCE_OUT.ease(d - t, 0f, c, d) + b
            }
        }

        val BOUNCE_OUT: Easing = object : Easing {
            override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
                var t = t
                return if ((d.let { t /= it; t }) < (1 / 2.75f)) {
                    c * (7.5625f * t * t) + b
                } else if (t < (2 / 2.75f)) {
                    c * (7.5625f * (1.5f / 2.75f.let { t -= it; t }) * t + .75f) + b
                } else if (t < (2.5f / 2.75f)) {
                    c * (7.5625f * (2.25f / 2.75f.let { t -= it; t }) * t + .9375f) + b
                } else {
                    c * (7.5625f * (2.625f / 2.75f.let { t -= it; t }) * t + .984375f) + b
                }
            }
        }

        val BOUNCE_IN_OUT: Easing = object : Easing {
            override fun ease(t: Float, b: Float, c: Float, d: Float): Float {
                if (t < d / 2) return BOUNCE_IN.ease(t * 2, 0f, c, d) * .5f + b
                return BOUNCE_OUT.ease(t * 2 - d, 0f, c, d) * .5f + c * .5f + b
            }
        }
    }
}
