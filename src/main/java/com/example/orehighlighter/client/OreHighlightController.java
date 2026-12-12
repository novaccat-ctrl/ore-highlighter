package com.example.orehighlighter.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.jspecify.annotations.Nullable;

import java.util.List;

public final class OreHighlightController {

    private static final int SCAN_INTERVAL_TICKS = 12;
    private static final double FORCE_RESCAN_DISTANCE_SQ = 4.0 * 4.0;

    private static boolean enabled = true;
    private static int tickCounter = 0;
    private static @Nullable Vec3 lastScanPos = null;
    private static volatile List<OreScanner.HighlightedOre> cachedOres = List.of();

    private OreHighlightController() {
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static List<OreScanner.HighlightedOre> getCachedOres() {
        return cachedOres;
    }

    public static void onClientTickPost(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;

        if (player == null || level == null) {
            clearCache();
            return;
        }

        boolean forceRescan = false;
        while (OreKeyMappings.TOGGLE_HIGHLIGHT.consumeClick()) {
            enabled = !enabled;
            player.displayClientMessage(
                    Component.translatable(enabled
                                    ? "message.orehighlighter.enabled"
                                    : "message.orehighlighter.disabled")
                            .withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.RED),
                    true
            );
            if (!enabled) {
                clearCache();
                return;
            }
            forceRescan = true;
        }

        if (!enabled || mc.isPaused()) {
            return;
        }

        Vec3 currentPos = player.position();
        boolean movedFar = lastScanPos == null
                || lastScanPos.distanceToSqr(currentPos) >= FORCE_RESCAN_DISTANCE_SQ;

        tickCounter++;
        if (forceRescan || movedFar || tickCounter >= SCAN_INTERVAL_TICKS) {
            tickCounter = 0;
            lastScanPos = currentPos;
            cachedOres = OreScanner.scanVisibleOres(level, player);
        }
    }

    public static void onClientLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        clearCache();
    }

    private static void clearCache() {
        cachedOres = List.of();
        lastScanPos = null;
        tickCounter = 0;
    }
}
