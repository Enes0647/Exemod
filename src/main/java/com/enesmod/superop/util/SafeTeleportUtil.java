// src/main/java/com/enesmod/superop/util/SafeTeleportUtil.java
package com.enesmod.superop.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class SafeTeleportUtil {
    public static BlockPos findSafePosition(Level level, Vec3 pos) {
        BlockPos blockPos = new BlockPos((int) Math.floor(pos.x), (int) Math.floor(pos.y), (int) Math.floor(pos.z));
        // Yukarı doğru hava bloğu ara
        for (int y = blockPos.getY(); y < level.getMaxBuildHeight() - 1; y++) {
            BlockPos check = new BlockPos(blockPos.getX(), y, blockPos.getZ());
            if (level.getBlockState(check).isAir() && level.getBlockState(check.above()).isAir()) {
                return check;
            }
        }
        // Bulamazsa aşağıya doğru
        for (int y = blockPos.getY(); y > level.getMinBuildHeight(); y--) {
            BlockPos check = new BlockPos(blockPos.getX(), y, blockPos.getZ());
            if (level.getBlockState(check).isAir() && level.getBlockState(check.above()).isAir()) {
                return check;
            }
        }
        // Son çare orijinali döndür
        return blockPos;
    }
}