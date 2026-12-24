package net.thebrokenscript.brokencore.api.util.annotation

@RequiresOptIn(message = "This API is unfinished and is subject to large amounts of change. Use at your own risk.")
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION, AnnotationTarget.FIELD, AnnotationTarget.PROPERTY, AnnotationTarget.ANNOTATION_CLASS)
annotation class UnfinishedApi
