package com.example.orehighlighter.client;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.Map;

public final class OreTypeRegistry {

    public record OreStyle(int red, int green, int blue, int alpha) {
    }

    private static final Map<Block, OreStyle> ORE_STYLES = new IdentityHashMap<>();

    static {
        // Алмазы — голубой
        OreStyle diamond = new OreStyle(0, 255, 255, 235);
        ORE_STYLES.put(Blocks.DIAMOND_ORE, diamond);
        ORE_STYLES.put(Blocks.DEEPSLATE_DIAMOND_ORE, diamond);

        // Золото (Верхний мир + Незер) — желтый
        OreStyle gold = new OreStyle(255, 215, 0, 235);
        ORE_STYLES.put(Blocks.GOLD_ORE, gold);
        ORE_STYLES.put(Blocks.DEEPSLATE_GOLD_ORE, gold);
        ORE_STYLES.put(Blocks.NETHER_GOLD_ORE, gold);

        // Древние обломки — оранжево-красный
        OreStyle ancientDebris = new OreStyle(255, 69, 0, 245);
        ORE_STYLES.put(Blocks.ANCIENT_DEBRIS, ancientDebris);

        // Незер-кварц — белый
        OreStyle quartz = new OreStyle(245, 245, 245, 220);
        ORE_STYLES.put(Blocks.NETHER_QUARTZ_ORE, quartz);

        // Железо — бежевый
        OreStyle iron = new OreStyle(216, 175, 147, 225);
        ORE_STYLES.put(Blocks.IRON_ORE, iron);
        ORE_STYLES.put(Blocks.DEEPSLATE_IRON_ORE, iron);

        // Изумруды — зеленый
        OreStyle emerald = new OreStyle(0, 230, 118, 235);
        ORE_STYLES.put(Blocks.EMERALD_ORE, emerald);
        ORE_STYLES.put(Blocks.DEEPSLATE_EMERALD_ORE, emerald);

        // Медь — оранжевый
        OreStyle copper = new OreStyle(230, 126, 34, 220);
        ORE_STYLES.put(Blocks.COPPER_ORE, copper);
        ORE_STYLES.put(Blocks.DEEPSLATE_COPPER_ORE, copper);

        // Лазурит — синий
        OreStyle lapis = new OreStyle(41, 98, 255, 230);
        ORE_STYLES.put(Blocks.LAPIS_ORE, lapis);
        ORE_STYLES.put(Blocks.DEEPSLATE_LAPIS_ORE, lapis);

        // Редстоун — красный
        OreStyle redstone = new OreStyle(255, 23, 68, 225);
        ORE_STYLES.put(Blocks.REDSTONE_ORE, redstone);
        ORE_STYLES.put(Blocks.DEEPSLATE_REDSTONE_ORE, redstone);

        // Уголь — темно-серый
        OreStyle coal = new OreStyle(74, 74, 74, 210);
        ORE_STYLES.put(Blocks.COAL_ORE, coal);
        ORE_STYLES.put(Blocks.DEEPSLATE_COAL_ORE, coal);
    }

    private OreTypeRegistry() {
    }

    public static boolean isOre(Block block) {
        return ORE_STYLES.containsKey(block);
    }

    public static @Nullable OreStyle getStyle(Block block) {
        return ORE_STYLES.get(block);
    }
}
