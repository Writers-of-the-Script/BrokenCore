package net.thebrokenscript.brokencore.api.util.annotation

@RequiresOptIn(message = "This API is incomplete and experimental. It may not produce the expected results and may break. Use with caution.")
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
annotation class ExperimentalAnimationApi
