package com.rogueion.riven;

import java.util.ArrayList;
import java.util.List;

import com.rogueion.riven.platform.Platform;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Everything both loaders share. The Fabric and NeoForge parts only pass their events in here. */
public final class Riven {
    public static final String MOD_ID = "riven";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /** Blocks that split. See data/riven/tags/block/splits.json. */
    public static final TagKey<Block> SPLITS =
            TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(MOD_ID, "splits"));

    private static final List<VeinSplit> ACTIVE = new ArrayList<>();
    private static RivenConfig config = RivenConfig.DEFAULT;

    /** True while we break ore, so our own breaks can't start another split. */
    private static boolean splitting = false;

    private Riven() {}

    public static void init() {
        config = RivenConfig.load(Platform.INSTANCE.configDir());
    }

    public static RivenConfig config() {
        return config;
    }

    /** Call when a player breaks a block. The split itself starts on the next tick. */
    public static void onBlockBroken(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state) {
        if (splitting || !state.is(SPLITS)) return;
        if (player.isShiftKeyDown() != config.requireSneak()) return;
        if (!canMine(player.getMainHandItem(), state)) return;

        ACTIVE.add(new VeinSplit(level, player, pos.immutable(), state));
    }

    public static void onServerTick() {
        if (ACTIVE.isEmpty()) return;

        splitting = true;
        try {
            ACTIVE.removeIf(split -> !split.tick());
        } finally {
            splitting = false;
        }
    }

    /** Don't carry a split over into another world. */
    public static void onServerStopped() {
        ACTIVE.clear();
    }

    static boolean canMine(ItemStack tool, BlockState state) {
        return tool.is(ItemTags.PICKAXES) && tool.isCorrectToolForDrops(state);
    }
}
