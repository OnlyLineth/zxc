
package ru.worldeditgui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class WorldEditPreviewRenderer {

    private WorldEditPreviewRenderer() {
    }

    private record RenderEntry(
            double depth,
            int x,
            int y,
            ItemStack stack
    ) {
    }

    public static void render(
            GuiGraphics graphics,
            String[] palette,
            int[] blockIds,
            int sizeX,
            int sizeY,
            int sizeZ,
            float yaw,
            float pitch,
            float zoom,
            float panX,
            float panY,
            int viewX,
            int viewY,
            int viewWidth,
            int viewHeight
    ) {
        if (palette == null || blockIds == null
                || palette.length == 0 || blockIds.length == 0
                || sizeX <= 0 || sizeY <= 0 || sizeZ <= 0) {
            return;
        }

        // Преобразуем палитру в настоящие предметы блоков.
        ItemStack[] stacks = new ItemStack[palette.length];

        for (int i = 0; i < palette.length; i++) {
            stacks[i] = createStack(palette[i]);
        }

        List<RenderEntry> entries = new ArrayList<>();

        double cosYaw = Math.cos(yaw);
        double sinYaw = Math.sin(yaw);
        double cosPitch = Math.cos(pitch);
        double sinPitch = Math.sin(pitch);

        double centerX = (sizeX - 1) / 2.0;
        double centerY = (sizeY - 1) / 2.0;
        double centerZ = (sizeZ - 1) / 2.0;

        double screenCenterX =
                viewX + viewWidth / 2.0 + panX;

        double screenCenterY =
                viewY + viewHeight / 2.0 + panY;

        for (int i = 0; i < blockIds.length; i++) {
            int paletteId = blockIds[i];

            if (paletteId < 0 || paletteId >= stacks.length) {
                continue;
            }

            ItemStack stack = stacks[paletteId];

            if (stack == null || stack.isEmpty()) {
                continue;
            }

            int x = i % sizeX;
            int z = (i / sizeX) % sizeZ;
            int y = i / (sizeX * sizeZ);

            double dx = x - centerX;
            double dy = y - centerY;
            double dz = z - centerZ;

            double rotatedX =
                    dx * cosYaw - dz * sinYaw;

            double rotatedZ =
                    dx * sinYaw + dz * cosYaw;

            double projectedY =
                    dy * cosPitch - rotatedZ * sinPitch;

            double depth =
                    dy * sinPitch + rotatedZ * cosPitch;

            int screenX = (int) (
                    screenCenterX + rotatedX * zoom
            );

            int screenY = (int) (
                    screenCenterY - projectedY * zoom
            );

            int iconSize = Math.max(4, (int) zoom);

            // Не отправляем на отрисовку то, чего не видно.
            if (screenX < viewX - iconSize
                    || screenX > viewX + viewWidth
                    || screenY < viewY - iconSize
                    || screenY > viewY + viewHeight) {
                continue;
            }

            entries.add(
                    new RenderEntry(
                            depth,
                            screenX,
                            screenY,
                            stack
                    )
            );
        }

        // Сначала дальние блоки, затем ближние.
        entries.sort(
                Comparator.comparingDouble(RenderEntry::depth)
        );

        float iconScale = Math.max(
                0.25f,
                Math.min(2.5f, zoom / 16.0f)
        );

        for (RenderEntry entry : entries) {
            graphics.pose().pushMatrix();

            graphics.pose().translate(
                    entry.x(),
                    entry.y()
            );

            graphics.pose().scale(
                    iconScale,
                    iconScale
            );

            graphics.renderItem(
                    entry.stack(),
                    -8,
                    -8
            );

            graphics.pose().popMatrix();
        }
    }

    private static ItemStack createStack(String stateString) {
        try {
            if (stateString == null || stateString.isBlank()) {
                return ItemStack.EMPTY;
            }

            // Убираем свойства блока: [facing=north,...]
            int propertiesStart = stateString.indexOf('[');

            String blockId = propertiesStart >= 0
                    ? stateString.substring(0, propertiesStart)
                    : stateString;

            Block block = BuiltInRegistries.BLOCK.getValue(
                    Identifier.parse(blockId)
            );

            if (block == Blocks.AIR) {
                return ItemStack.EMPTY;
            }

            if (block.asItem() == Items.AIR) {
                return ItemStack.EMPTY;
            }

            return new ItemStack(block.asItem());

        } catch (Exception exception) {
            return ItemStack.EMPTY;
        }
    }
}
