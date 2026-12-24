@file:Suppress("NOTHING_TO_INLINE", "PackageDirectoryMismatch")

package destructured

import net.minecraft.core.BlockPos
import net.minecraft.core.Vec3i
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import org.joml.Vector2d
import org.joml.Vector2f
import org.joml.Vector2i
import org.joml.Vector3d
import org.joml.Vector3f
import org.joml.Vector3i
import org.joml.Vector4d
import org.joml.Vector4f
import org.joml.Vector4i

inline operator fun Vector2d.component1() = x
inline operator fun Vector2d.component2() = y
inline operator fun Vector2f.component1() = x
inline operator fun Vector2f.component2() = y
inline operator fun Vector2i.component1() = x
inline operator fun Vector2i.component2() = y

inline operator fun Vector3d.component1() = x
inline operator fun Vector3d.component2() = y
inline operator fun Vector3d.component3() = z
inline operator fun Vector3f.component1() = x
inline operator fun Vector3f.component2() = y
inline operator fun Vector3f.component3() = z
inline operator fun Vector3i.component1() = x
inline operator fun Vector3i.component2() = y
inline operator fun Vector3i.component3() = z

inline operator fun Vector4d.component1() = x
inline operator fun Vector4d.component2() = y
inline operator fun Vector4d.component3() = z
inline operator fun Vector4d.component4() = w
inline operator fun Vector4f.component1() = x
inline operator fun Vector4f.component2() = y
inline operator fun Vector4f.component3() = z
inline operator fun Vector4f.component4() = w
inline operator fun Vector4i.component1() = x
inline operator fun Vector4i.component2() = y
inline operator fun Vector4i.component3() = z
inline operator fun Vector4i.component4() = w


inline operator fun ChunkPos.component1() = x
inline operator fun ChunkPos.component2() = z
inline operator fun Vec2.component1() = x
inline operator fun Vec2.component2() = y
inline operator fun Vec3.component1() = x
inline operator fun Vec3.component2() = y
inline operator fun Vec3.component3() = z
inline operator fun BlockPos.component1() = x
inline operator fun BlockPos.component2() = y
inline operator fun BlockPos.component3() = z
inline operator fun Vec3i.component1() = x
inline operator fun Vec3i.component2() = y
inline operator fun Vec3i.component3() = z
