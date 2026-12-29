package com.rogueion.riven.test;

import java.util.List;

import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** Mines real veins on a test server and checks what is left. */
public class RivenTests {
    private static final BlockPos START = new BlockPos(1, 1, 1);

    /** Four diamond ores going diagonally up, with deepslate mixed in. */
    private static final List<BlockPos> VEIN =
            List.of(START, new BlockPos(2, 2, 2), new BlockPos(3, 3, 3), new BlockPos(4, 3, 3));

    @GameTest(maxTicks = 60)
    public void wholeVeinSplits(GameTestHelper helper) {
        placeVein(helper);
        BlockPos otherOre = new BlockPos(2, 1, 1);
        helper.setBlock(otherOre, Blocks.IRON_ORE);
        ServerPlayer player = miner(helper, new ItemStack(Items.IRON_PICKAXE), false);
        player.gameMode.destroyBlock(helper.absolutePos(START));

        helper.runAfterDelay(30, () -> {
            for (BlockPos pos : VEIN) helper.assertBlockPresent(Blocks.AIR, pos);
            helper.assertBlockPresent(Blocks.IRON_ORE, otherOre);
            check(helper, countItems(helper, Items.DIAMOND) == 4, "should drop 4 diamonds, got " + countItems(helper, Items.DIAMOND));
            check(helper, itemsAreAtStart(helper), "drops should land at the ore the player broke");
            check(helper, !helper.getLevel().getEntitiesOfClass(ExperienceOrb.class, area(helper)).isEmpty(), "should drop XP");
            check(helper, player.getMainHandItem().getDamageValue() == 4, "pickaxe should lose 4 durability, lost " + player.getMainHandItem().getDamageValue());
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 60)
    public void sneakingMinesOne(GameTestHelper helper) {
        placeVein(helper);
        miner(helper, new ItemStack(Items.IRON_PICKAXE), true).gameMode.destroyBlock(helper.absolutePos(START));
        assertOnlyFirstBroke(helper);
    }

    @GameTest(maxTicks = 60)
    public void weakPickaxeDoesNotSplit(GameTestHelper helper) {
        placeVein(helper);
        miner(helper, new ItemStack(Items.WOODEN_PICKAXE), false).gameMode.destroyBlock(helper.absolutePos(START));
        assertOnlyFirstBroke(helper);
    }

    @GameTest(maxTicks = 60)
    public void stopsBeforeThePickaxeBreaks(GameTestHelper helper) {
        placeVein(helper);
        ItemStack pickaxe = new ItemStack(Items.IRON_PICKAXE);
        pickaxe.setDamageValue(pickaxe.getMaxDamage() - 3);
        ServerPlayer player = miner(helper, pickaxe, false);
        player.gameMode.destroyBlock(helper.absolutePos(START));

        helper.runAfterDelay(30, () -> {
            check(helper, player.getMainHandItem().is(Items.IRON_PICKAXE), "pickaxe should survive");
            helper.assertBlockPresent(Blocks.AIR, VEIN.get(1));
            helper.assertBlockPresent(Blocks.DIAMOND_ORE, VEIN.get(3));
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 100)
    public void stopsAtTheLimit(GameTestHelper helper) {
        for (BlockPos pos : BlockPos.betweenClosed(1, 1, 1, 5, 5, 5)) helper.setBlock(pos.immutable(), Blocks.COAL_ORE);
        miner(helper, new ItemStack(Items.IRON_PICKAXE), false).gameMode.destroyBlock(helper.absolutePos(START));

        helper.runAfterDelay(60, () -> {
            int left = 0;
            for (BlockPos pos : BlockPos.betweenClosed(1, 1, 1, 5, 5, 5)) {
                if (helper.getBlockState(pos.immutable()).is(Blocks.COAL_ORE)) left++;
            }
            check(helper, left == 125 - 64, "should break 64 of 125 ores, broke " + (125 - left));
            helper.succeed();
        });
    }

    private static void placeVein(GameTestHelper helper) {
        Block[] ores = {Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE, Blocks.DIAMOND_ORE};
        for (int i = 0; i < ores.length; i++) helper.setBlock(VEIN.get(i), ores[i]);
    }

    private static ServerPlayer miner(GameTestHelper helper, ItemStack pickaxe, boolean sneaking) {
        // A new ID each time, so tests running side by side don't share a player.
        ServerPlayer player = FakePlayer.get(helper.getLevel(),
                new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "riven_miner"));
        player.setItemInHand(InteractionHand.MAIN_HAND, pickaxe);
        player.setShiftKeyDown(sneaking);
        return player;
    }

    private static void assertOnlyFirstBroke(GameTestHelper helper) {
        helper.runAfterDelay(30, () -> {
            helper.assertBlockPresent(Blocks.AIR, START);
            helper.assertBlockPresent(Blocks.DEEPSLATE_DIAMOND_ORE, VEIN.get(1));
            helper.assertBlockPresent(Blocks.DIAMOND_ORE, VEIN.get(3));
            helper.succeed();
        });
    }

    private static AABB area(GameTestHelper helper) {
        return new AABB(helper.absolutePos(START)).inflate(6);
    }

    private static int countItems(GameTestHelper helper, Item item) {
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, area(helper)).stream()
                .filter(entity -> entity.getItem().is(item)).mapToInt(entity -> entity.getItem().getCount()).sum();
    }

    private static boolean itemsAreAtStart(GameTestHelper helper) {
        AABB near = new AABB(helper.absolutePos(START)).inflate(1.5);
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, area(helper)).stream()
                .allMatch(entity -> near.contains(entity.position()));
    }

    private static void check(GameTestHelper helper, boolean passed, String message) {
        helper.assertTrue(passed, Component.literal(message));
    }
}
