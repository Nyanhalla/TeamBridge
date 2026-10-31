package com.nyanhalla.teambridge.utils;

import org.bukkit.Material;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class MaterialUtils {

    private static final Map<String, Material> MATERIAL_ALIASES = new HashMap<>();

    static {
        MATERIAL_ALIASES.put("DIAMOND", Material.DIAMOND);
        MATERIAL_ALIASES.put("DIAMOND_SWORD", Material.DIAMOND_SWORD);
        MATERIAL_ALIASES.put("GOLD", Material.GOLD_INGOT);
        MATERIAL_ALIASES.put("GOLD_SWORD", Material.GOLDEN_SWORD);
        MATERIAL_ALIASES.put("IRON", Material.IRON_INGOT);
        MATERIAL_ALIASES.put("IRON_SWORD", Material.IRON_SWORD);
        MATERIAL_ALIASES.put("WOOD", Material.OAK_WOOD);
        MATERIAL_ALIASES.put("WOOD_SWORD", Material.WOODEN_SWORD);
        MATERIAL_ALIASES.put("STONE", Material.STONE);
        MATERIAL_ALIASES.put("STONE_SWORD", Material.STONE_SWORD);
    }

    public static Optional<Material> getMaterial(String name) {
        if (name == null || name.isEmpty()) {
            return Optional.empty();
        }

        String upper = name.toUpperCase().replace(" ", "_");

        // Check aliases
        if (MATERIAL_ALIASES.containsKey(upper)) {
            return Optional.of(MATERIAL_ALIASES.get(upper));
        }

        // Try direct parsing
        try {
            return Optional.of(Material.valueOf(upper));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    public static String getMaterialName(Material material) {
        if (material == null) {
            return "AIR";
        }
        return material.name();
    }

    public static boolean isValidMaterial(String name) {
        return getMaterial(name).isPresent();
    }
}
