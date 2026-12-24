package net.thebrokenscript.brokencore.api.util

/**
 * Marks a class to only be loaded on one [Side].
 * Works only with [net.thebrokenscript.brokencore.api.util.reflect.ForceClassInitializer], is NOT a replacement for [net.neoforged.api.distmarker.OnlyIn]!
 */
annotation class SideOnly(val side: Side)
