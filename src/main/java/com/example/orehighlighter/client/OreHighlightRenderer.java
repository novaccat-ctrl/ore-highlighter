package com.example.orehighlighter.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.FrameGraphSetupEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.jspecify.annotations.Nullable;

import java.util.List;

public final class OreHighlightRenderer {

    private static final float LINE_WIDTH = 2.0f;
    private static volatile @Nullable Frustum latestFrustum;

    private OreHighlightRenderer() {
    }

    public static void onFrameGraphSetup(FrameGraphSetupEvent event) {
        latestFrustum = event.getFrustum();
    }

    public static void onRenderAfterTranslucent(RenderLevelStageEvent.AfterTranslucentBlocks event) {
        if (!OreHighlightController.isEnabled()) {
            return;
        }

        List<OreScanner.HighlightedOre> ores = OreHighlightController.getCachedOres();
        if (ores.isEmpty()) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return;
        }

        Camera camera = mc.gameRenderer.getMainCamera();
        Vec3 cameraPos = camera.getPosition();

        PoseStack poseStack = event.getPoseStack();
        if (poseStack == null) {
            poseStack = new PoseStack();
        }

        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
        VertexConsumer consumer = bufferSource.getBuffer(RenderTypes.lines());
        Frustum frustum = latestFrustum;

        poseStack.pushPose();
        poseStack.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);
        PoseStack.Pose pose = poseStack.last();

        for (OreScanner.HighlightedOre ore : ores) {
            AABB aabb = ore.aabb();
            if (frustum != null && !frustum.isVisible(aabb)) {
                continue;
            }
            drawOutlineBox(pose, consumer, aabb, ore.style());
        }

        poseStack.popPose();
        bufferSource.endBatch(RenderTypes.lines());
    }

    private static void drawOutlineBox(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            AABB box,
            OreTypeRegistry.OreStyle style
    ) {
        float minX = (float) box.minX;
        float minY = (float) box.minY;
        float minZ = (float) box.minZ;
        float maxX = (float) box.maxX;
        float maxY = (float) box.maxY;
        float maxZ = (float) box.maxZ;

        int r = style.red();
        int g = style.green();
        int b = style.blue();
        int a = style.alpha();

        // Нижняя грань (4 ребра)
        line(pose, consumer, minX, minY, minZ, maxX, minY, minZ, r, g, b, a);
        line(pose, consumer, maxX, minY, minZ, maxX, minY, maxZ, r, g, b, a);
        line(pose, consumer, maxX, minY, maxZ, minX, minY, maxZ, r, g, b, a);
        line(pose, consumer, minX, minY, maxZ, minX, minY, minZ, r, g, b, a);

        // Верхняя грань (4 ребра)
        line(pose, consumer, minX, maxY, minZ, maxX, maxY, minZ, r, g, b, a);
        line(pose, consumer, maxX, maxY, minZ, maxX, maxY, maxZ, r, g, b, a);
        line(pose, consumer, maxX, maxY, maxZ, minX, maxY, maxZ, r, g, b, a);
        line(pose, consumer, minX, maxY, maxZ, minX, maxY, minZ, r, g, b, a);

        // Вертикальные стойки (4 ребра)
        line(pose, consumer, minX, minY, minZ, minX, maxY, minZ, r, g, b, a);
        line(pose, consumer, maxX, minY, minZ, maxX, maxY, minZ, r, g, b, a);
        line(pose, consumer, maxX, minY, maxZ, maxX, maxY, maxZ, r, g, b, a);
        line(pose, consumer, minX, minY, maxZ, minX, maxY, maxZ, r, g, b, a);
    }

    private static void line(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            int r, int g, int b, int a
    ) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float dz = z2 - z1;
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        float nx = len > 0.0f ? dx / len : 0.0f;
        float ny = len > 0.0f ? dy / len : 1.0f;
        float nz = len > 0.0f ? dz / len : 0.0f;

        consumer.addVertex(pose, x1, y1, z1)
                .setColor(r, g, b, a)
                .setNormal(pose, nx, ny, nz)
                .setLineWidth(LINE_WIDTH);

        consumer.addVertex(pose, x2, y2, z2)
                .setColor(r, g, b, a)
                .setNormal(pose, nx, ny, nz)
                .setLineWidth(LINE_WIDTH);
    }
}
