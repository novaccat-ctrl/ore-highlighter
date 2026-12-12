package com.example.orehighlighter;

import com.example.orehighlighter.client.OreHighlightController;
import com.example.orehighlighter.client.OreHighlightRenderer;
import com.example.orehighlighter.client.OreKeyMappings;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = OreHighlighterMod.MOD_ID, dist = Dist.CLIENT)
public final class OreHighlighterMod {

    public static final String MOD_ID = "orehighlighter";

    public OreHighlighterMod(IEventBus modEventBus) {
        modEventBus.addListener(OreKeyMappings::register);

        NeoForge.EVENT_BUS.addListener(OreHighlightController::onClientTickPost);
        NeoForge.EVENT_BUS.addListener(OreHighlightController::onClientLogout);
        NeoForge.EVENT_BUS.addListener(OreHighlightRenderer::onFrameGraphSetup);
        NeoForge.EVENT_BUS.addListener(OreHighlightRenderer::onRenderAfterTranslucent);
    }
}
