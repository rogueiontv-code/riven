package com.rogueion.riven.fabric;

import com.rogueion.riven.Riven;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public class RivenFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Riven.init();

        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
            if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
                Riven.onBlockBroken(serverLevel, serverPlayer, pos, state);
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> Riven.onServerTick());
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> Riven.onServerStopped());
    }
}
