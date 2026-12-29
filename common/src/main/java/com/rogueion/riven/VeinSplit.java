package com.rogueion.riven;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

import com.rogueion.riven.platform.Platform;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** One vein splitting outward from the ore a player broke, one ring at a time. */
final class VeinSplit {
    /** Ticks between rings. */
    private static final int RING_DELAY = 2;

    private final ServerLevel level;
    private final ServerPlayer player;
    private final BlockPos origin;
    private final OreKind kind;

    private Queue<List<BlockPos>> rings;
    private int age = 0;
    private int ring = 0;

    VeinSplit(ServerLevel level, ServerPlayer player, BlockPos origin, BlockState ore) {
        this.level = level;
        this.player = player;
        this.origin = origin;
        this.kind = OreKind.of(ore);
    }

    /** Returns false once the split is over. */
    boolean tick() {
        if (player.isRemoved() || !player.isAlive() || player.level() != level) return false;

        if (rings == null) {
            // Another mod stopped the first ore from breaking, so leave the vein alone.
            if (kind.matches(level.getBlockState(origin))) return false;
            rings = findVein();
        }

        boolean instant = !Riven.config().ripple();
        if (!instant && age++ % RING_DELAY != 0) return !rings.isEmpty();

        do {
            if (rings.isEmpty() || !breakRing(rings.remove())) return false;
        } while (instant);

        return !rings.isEmpty();
    }

    /** Every connected ore, grouped by how many steps away it is. Diagonals count. */
    private Queue<List<BlockPos>> findVein() {
        Queue<List<BlockPos>> found = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        visited.add(origin);
        // The ore the player broke counts toward the limit.
        int left = Riven.config().maxOres() - 1;

        List<BlockPos> frontier = List.of(origin);
        while (!frontier.isEmpty() && left > 0) {
            List<BlockPos> next = new ArrayList<>();
            for (BlockPos current : frontier) {
                for (BlockPos near : BlockPos.betweenClosed(current.offset(-1, -1, -1), current.offset(1, 1, 1))) {
                    if (left <= 0) break;
                    BlockPos pos = near.immutable();
                    if (!visited.add(pos) || !level.isLoaded(pos) || !kind.matches(level.getBlockState(pos))) continue;
                    next.add(pos);
                    left--;
                }
            }
            if (!next.isEmpty()) found.add(next);
            frontier = next;
        }
        return found;
    }

    /** Returns false if the player can't keep mining. */
    private boolean breakRing(List<BlockPos> ores) {
        boolean creative = player.isCreative();
        boolean cracked = false;
        boolean canContinue = true;

        for (BlockPos pos : ores) {
            BlockState state = level.getBlockState(pos);
            if (!kind.matches(state)) continue;

            ItemStack tool = player.getMainHandItem();
            // Stop if they switched tools, or before the pickaxe breaks.
            if (!Riven.canMine(tool, state) || !creative && isNearlyBroken(tool)) {
                canContinue = false;
                break;
            }
            // Give spawn protection, claims and other mods a chance to refuse each ore.
            if (!level.mayInteract(player, pos) || !Platform.INSTANCE.mayBreak(level, player, pos, state)) continue;

            BlockEntity blockEntity = level.getBlockEntity(pos);
            ItemStack usedTool = tool.copy();
            if (!level.destroyBlock(pos, false, player)) continue;
            cracked = true;

            if (!creative) {
                // Drops, XP and stats, all at the ore the player broke.
                state.getBlock().playerDestroy(level, player, origin, state, blockEntity, usedTool);
                tool.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
            }
        }

        if (cracked) {
            float pitch = Math.min(0.7F + ring * 0.15F, 2.0F);
            level.playSound(null, origin, SoundEvents.TURTLE_EGG_CRACK, SoundSource.BLOCKS, 1.0F, pitch);
        }
        ring++;
        return canContinue;
    }

    private static boolean isNearlyBroken(ItemStack tool) {
        return tool.isDamageableItem() && tool.getMaxDamage() - tool.getDamageValue() <= 1;
    }
}
