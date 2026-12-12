package com.example.orehighlighter.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public final class OreScanner {

    public static final int SCAN_RADIUS = 28;
    private static final double RADIUS_SQ = SCAN_RADIUS * (double) SCAN_RADIUS;
    private static final double FACE_OUTSET = 0.505;
    private static final double CORNER_INSET = 0.32;
    private static final Direction[] DIRECTIONS = Direction.values();

    public record HighlightedOre(BlockPos pos, AABB aabb, OreTypeRegistry.OreStyle style) {
    }

    private OreScanner() {
    }

    public static List<HighlightedOre> scanVisibleOres(ClientLevel level, LocalPlayer player) {
        Vec3 eyePos = player.getEyePosition();
        BlockPos playerPos = player.blockPosition();

        int minX = playerPos.getX() - SCAN_RADIUS;
        int maxX = playerPos.getX() + SCAN_RADIUS;
        int minY = Math.max(level.getMinY(), playerPos.getY() - SCAN_RADIUS);
        int maxY = Math.min(level.getMaxY() - 1, playerPos.getY() + SCAN_RADIUS);
        int minZ = playerPos.getZ() - SCAN_RADIUS;
        int maxZ = playerPos.getZ() + SCAN_RADIUS;

        if (minY > maxY) {
            return List.of();
        }

        int minChunkX = SectionPos.blockToSectionCoord(minX);
        int maxChunkX = SectionPos.blockToSectionCoord(maxX);
        int minChunkZ = SectionPos.blockToSectionCoord(minZ);
        int maxChunkZ = SectionPos.blockToSectionCoord(maxZ);
        int minSectionY = SectionPos.blockToSectionCoord(minY);
        int maxSectionY = SectionPos.blockToSectionCoord(maxY);

        List<HighlightedOre> results = new ArrayList<>();
        BlockPos.MutableBlockPos orePos = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos neighborPos = new BlockPos.MutableBlockPos();

        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
                if (chunk == null) {
                    continue;
                }

                int chunkBaseX = SectionPos.sectionToBlockCoord(chunkX);
                int chunkBaseZ = SectionPos.sectionToBlockCoord(chunkZ);
                int localMinX = Math.max(0, minX - chunkBaseX);
                int localMaxX = Math.min(15, maxX - chunkBaseX);
                int localMinZ = Math.max(0, minZ - chunkBaseZ);
                int localMaxZ = Math.min(15, maxZ - chunkBaseZ);

                for (int sectionY = minSectionY; sectionY <= maxSectionY; sectionY++) {
                    int sectionIndex = chunk.getSectionIndexFromSectionY(sectionY);
                    if (sectionIndex < 0 || sectionIndex >= chunk.getSectionsCount()) {
                        continue;
                    }

                    LevelChunkSection section = chunk.getSection(sectionIndex);
                    if (section.hasOnlyAir() || !section.maybeHas(state -> OreTypeRegistry.isOre(state.getBlock()))) {
                        continue;
                    }

                    int sectionBaseY = SectionPos.sectionToBlockCoord(sectionY);
                    int localMinY = Math.max(0, minY - sectionBaseY);
                    int localMaxY = Math.min(15, maxY - sectionBaseY);

                    for (int ly = localMinY; ly <= localMaxY; ly++) {
                        int worldY = sectionBaseY + ly;
                        for (int lz = localMinZ; lz <= localMaxZ; lz++) {
                            int worldZ = chunkBaseZ + lz;
                            for (int lx = localMinX; lx <= localMaxX; lx++) {
                                BlockState state = section.getBlockState(lx, ly, lz);
                                OreTypeRegistry.OreStyle style = OreTypeRegistry.getStyle(state.getBlock());
                                if (style == null) {
                                    continue;
                                }

                                int worldX = chunkBaseX + lx;
                                double dx = (worldX + 0.5) - eyePos.x;
                                double dy = (worldY + 0.5) - eyePos.y;
                                double dz = (worldZ + 0.5) - eyePos.z;
                                if (dx * dx + dy * dy + dz * dz > RADIUS_SQ) {
                                    continue;
                                }

                                orePos.set(worldX, worldY, worldZ);
                                if (hasExposedVisibleFace(level, player, eyePos, orePos, neighborPos)) {
                                    BlockPos immutablePos = orePos.immutable();
                                    AABB box = new AABB(
                                            worldX - 0.002, worldY - 0.002, worldZ - 0.002,
                                            worldX + 1.002, worldY + 1.002, worldZ + 1.002
                                    );
                                    results.add(new HighlightedOre(immutablePos, box, style));
                                }
                            }
                        }
                    }
                }
            }
        }

        return List.copyOf(results);
    }

    private static boolean hasExposedVisibleFace(
            ClientLevel level,
            LocalPlayer player,
            Vec3 eyePos,
            BlockPos orePos,
            BlockPos.MutableBlockPos neighborPos
    ) {
        double cx = orePos.getX() + 0.5;
        double cy = orePos.getY() + 0.5;
        double cz = orePos.getZ() + 0.5;

        for (Direction dir : DIRECTIONS) {
            neighborPos.setWithOffset(orePos, dir);
            BlockState neighborState = level.getBlockState(neighborPos);
            if (!isTransparentOrOpen(neighborState)) {
                continue;
            }

            double nx = dir.getStepX();
            double ny = dir.getStepY();
            double nz = dir.getStepZ();

            double faceX = cx + nx * FACE_OUTSET;
            double faceY = cy + ny * FACE_OUTSET;
            double faceZ = cz + nz * FACE_OUTSET;

            // Backface culling: игнорируем грани, отвернутые от камеры игрока
            double dot = (faceX - eyePos.x) * nx
                    + (faceY - eyePos.y) * ny
                    + (faceZ - eyePos.z) * nz;
            if (dot >= 0.0) {
                continue;
            }

            if (isPointVisible(level, player, eyePos, orePos, faceX, faceY, faceZ)) {
                return true;
            }

            // Проверяем угловые смещения на открытой грани (если центр прикрыт углом соседа)
            if (checkFaceCorners(level, player, eyePos, orePos, dir, faceX, faceY, faceZ)) {
                return true;
            }
        }

        return false;
    }

    private static boolean checkFaceCorners(
            ClientLevel level,
            LocalPlayer player,
            Vec3 eyePos,
            BlockPos orePos,
            Direction face,
            double fx,
            double fy,
            double fz
    ) {
        return switch (face.getAxis()) {
            case X -> isPointVisible(level, player, eyePos, orePos, fx, fy - CORNER_INSET, fz - CORNER_INSET)
                    || isPointVisible(level, player, eyePos, orePos, fx, fy + CORNER_INSET, fz - CORNER_INSET)
                    || isPointVisible(level, player, eyePos, orePos, fx, fy - CORNER_INSET, fz + CORNER_INSET)
                    || isPointVisible(level, player, eyePos, orePos, fx, fy + CORNER_INSET, fz + CORNER_INSET);
            case Y -> isPointVisible(level, player, eyePos, orePos, fx - CORNER_INSET, fy, fz - CORNER_INSET)
                    || isPointVisible(level, player, eyePos, orePos, fx + CORNER_INSET, fy, fz - CORNER_INSET)
                    || isPointVisible(level, player, eyePos, orePos, fx - CORNER_INSET, fy, fz + CORNER_INSET)
                    || isPointVisible(level, player, eyePos, orePos, fx + CORNER_INSET, fy, fz + CORNER_INSET);
            case Z -> isPointVisible(level, player, eyePos, orePos, fx - CORNER_INSET, fy - CORNER_INSET, fz)
                    || isPointVisible(level, player, eyePos, orePos, fx + CORNER_INSET, fy - CORNER_INSET, fz)
                    || isPointVisible(level, player, eyePos, orePos, fx - CORNER_INSET, fy + CORNER_INSET, fz)
                    || isPointVisible(level, player, eyePos, orePos, fx + CORNER_INSET, fy + CORNER_INSET, fz);
        };
    }

    private static boolean isPointVisible(
            ClientLevel level,
            LocalPlayer player,
            Vec3 eyePos,
            BlockPos orePos,
            double tx,
            double ty,
            double tz
    ) {
        Vec3 target = new Vec3(tx, ty, tz);
        BlockHitResult hit = level.clip(new ClipContext(
                eyePos,
                target,
                ClipContext.Block.VISUAL,
                ClipContext.Fluid.NONE,
                player
        ));
        return hit.getType() == HitResult.Type.MISS
                || (hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(orePos));
    }

    private static boolean isTransparentOrOpen(BlockState state) {
        return state.isAir()
                || !state.getFluidState().isEmpty()
                || !state.canOcclude();
    }
}
