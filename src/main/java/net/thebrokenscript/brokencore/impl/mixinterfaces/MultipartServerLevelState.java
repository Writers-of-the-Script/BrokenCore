package net.thebrokenscript.brokencore.impl.mixinterfaces;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.thebrokenscript.brokencore.api.entity.multipart.MultipartEntityPart;

public interface MultipartServerLevelState {
    Int2ObjectMap<MultipartEntityPart<?>> bc$getMultipartEntities();
}
