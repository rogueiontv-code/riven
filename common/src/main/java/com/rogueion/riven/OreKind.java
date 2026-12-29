package com.rogueion.riven;

import java.util.Set;
import java.util.stream.Collectors;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Decides which blocks count as the same ore, so iron and deepslate iron split together. */
record OreKind(Block block, Set<TagKey<Block>> families, String name) {

    static OreKind of(BlockState ore) {
        Block block = ore.getBlock();
        // Tags such as c:ores/iron, which most mods add their ores to.
        Set<TagKey<Block>> families = BuiltInRegistries.BLOCK.wrapAsHolder(block).tags()
                .filter(tag -> tag.location().getNamespace().equals("c") && tag.location().getPath().startsWith("ores/"))
                .collect(Collectors.toSet());
        return new OreKind(block, families, baseName(block));
    }

    boolean matches(BlockState state) {
        if (state.is(block)) return true;
        if (!state.is(Riven.SPLITS)) return false;
        return families.stream().anyMatch(state::is) || baseName(state.getBlock()).equals(name);
    }

    /** For ores without those tags: example:deepslate_ruby_ore and example:ruby_ore are the same. */
    private static String baseName(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).toString().replace("deepslate_", "");
    }
}
