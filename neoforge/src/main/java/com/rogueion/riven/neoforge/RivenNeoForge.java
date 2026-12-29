package com.rogueion.riven.neoforge;

import com.rogueion.riven.Riven;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@Mod(Riven.MOD_ID)
public class RivenNeoForge {
    public RivenNeoForge() {
        Riven.init();

        // Lowest priority so protection mods can cancel the break first.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, RivenNeoForge::onBreak);
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> Riven.onServerTick());
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> Riven.onServerStopped());
    }

    /** Fires just before the block is removed. */
    private static void onBreak(BreakBlockEvent event) {
        if (event.getLevel() instanceof ServerLevel level && event.getPlayer() instanceof ServerPlayer player) {
            Riven.onBlockBroken(level, player, event.getPos(), event.getState());
        }
    }
}
