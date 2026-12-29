package com.rogueion.riven.platform;

import java.nio.file.Path;
import java.util.ServiceLoader;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

/** The things Fabric and NeoForge each do their own way. Each loader has its own version of this. */
public interface Platform {
    Platform INSTANCE = ServiceLoader.load(Platform.class, Platform.class.getClassLoader()).findFirst()
            .orElseThrow(() -> new IllegalStateException("Riven is missing its loader code"));

    Path configDir();

    /** Asks other mods, such as land claims, whether the player may break this block. */
    boolean mayBreak(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state);
}
