package com.example.orehighlighter.client;

import com.example.orehighlighter.OreHighlighterMod;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

public final class OreKeyMappings {

    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(
            Identifier.fromNamespaceAndPath(OreHighlighterMod.MOD_ID, "main")
    );

    public static final KeyMapping TOGGLE_HIGHLIGHT = new KeyMapping(
            "key.orehighlighter.toggle",
            InputConstants.Type.KEYSYM,
            InputConstants.KEY_O,
            CATEGORY
    );

    private OreKeyMappings() {
    }

    public static void register(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        event.register(TOGGLE_HIGHLIGHT);
    }
}
