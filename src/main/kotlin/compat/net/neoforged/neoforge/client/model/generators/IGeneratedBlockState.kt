/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */
package compat.net.neoforged.neoforge.client.model.generators

import com.google.gson.JsonObject
import org.jetbrains.annotations.VisibleForTesting

@VisibleForTesting
interface IGeneratedBlockState {
    fun toJson(): JsonObject
}
