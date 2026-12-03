
package ru.worldeditgui;

import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class WorldEditPreviewRenderer {

    private WorldEditPreviewRenderer() {}

    private record Point(double x, double y, double depth) {}

    private record Face(
            double depth,
            Point[] points,
            int color
    ) {}

    private static int colorFor(String state) {
        if (state == null) return 0xFF888888;

        String s = state.toLowerCase();

        if (s.contains("grass") || s.contains("leaves")) return 0xFF65A84B;
        if (s.contains("dirt") || s.contains("mud")) return 0xFF896044;
        if (s.contains("stone") || s.contains("cobble")) return 0xFF888888;
        if (s.contains("sand")) return 0xFFE0CF8A;
        if (s.contains("water")) return 0xFF397ACB;
        if (s.contains("wood") || s.contains("log") || s.contains("planks")) return 0xFF9A7045;
        if (s.contains("glass")) return 0xFF9CCED8;
        if (s.contains("iron")) return 0xFFB7B7B7;
        if (s.contains("gold")) return 0xFFE6C348;
        if (s.contains("diamond")) return 0xFF42CFC4;
        if (s.contains("brick")) return 0xFFAD6253;
        if (s.contains("air")) return 0x00000000;

        return 0xFF9B82B5;
    }

    private static int shade(int color, double factor) {
        int a = (color >>> 24) & 255;
        int r = (color >>> 16) & 255;
        int g = (color >>> 8) & 255;
        int b = color & 255;

        r = (int) Math.min(255, r * factor);
        g = (int) Math.min(255, g * factor);
        b = (int) Math.min(255, b * factor);

        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static Point project(
            double x, double y, double z,
            double centerX, double centerY, double centerZ,
            double yaw, double pitch,
            double zoom,
            double screenX, double screenY
    ) {
        double dx = x - centerX;
        double dy = y - centerY;
        double dz = z - centerZ;

        double rx = dx * Math.cos(yaw) - dz * Math.sin(yaw);
        double rz = dx * Math.sin(yaw) + dz * Math.cos(yaw);

        double py = dy * Math.cos(pitch) - rz * Math.sin(pitch);
        double depth = dy * Math.sin(pitch) + rz * Math.cos(pitch);

        return new Point(
                screenX + rx * zoom,
                screenY - py * zoom,
                depth
        );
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

        double cx = sizeX / 2.0;
        double cy = sizeY / 2.0;
        double cz = sizeZ / 2.0;

        double sx = viewX + viewWidth / 2.0 + panX;
        double sy = viewY + viewHeight / 2.0 + panY;

        List<Face> faces = new ArrayList<>();

        double half = 0.5;

        for (int i = 0; i < blockIds.length; i++) {
            int id = blockIds[i];

            if (id < 0 || id >= palette.length) continue;

            int base = colorFor(palette[id]);
            if ((base >>> 24) == 0) continue;

            int x = i % sizeX;
            int z = (i / sizeX) % sizeZ;
            int y = i / (sizeX * sizeZ);

            double x0 = x - half;
            double x1 = x + half;
            double y0 = y - half;
            double y1 = y + half;
            double z0 = z - half;
            double z1 = z + half;

            Point[] p = new Point[] {
                    project(x0,y0,z0,cx,cy,cz,yaw,pitch,zoom,sx,sy),
                    project(x1,y0,z0,cx,cy,cz,yaw,pitch,zoom,sx,sy),
                    project(x1,y1,z0,cx,cy,cz,yaw,pitch,zoom,sx,sy),
                    project(x0,y1,z0,cx,cy,cz,yaw,pitch,zoom,sx,sy),
                    project(x0,y0,z1,cx,cy,cz,yaw,pitch,zoom,sx,sy),
                    project(x1,y0,z1,cx,cy,cz,yaw,pitch,zoom,sx,sy),
                    project(x1,y1,z1,cx,cy,cz,yaw,pitch,zoom,sx,sy),
                    project(x0,y1,z1,cx,cy,cz,yaw,pitch,zoom,sx,sy)
            };

            addFace(faces, p, new int[]{0,1,2,3}, shade(base, 0.75));
            addFace(faces, p, new int[]{4,5,6,7}, shade(base, 1.0));
            addFace(faces, p, new int[]{0,4,7,3}, shade(base, 0.65));
            addFace(faces, p, new int[]{1,5,6,2}, shade(base, 0.85));
            addFace(faces, p, new int[]{0,1,5,4}, shade(base, 0.55));
            addFace(faces, p, new int[]{3,2,6,7}, shade(base, 1.15));
        }

        faces.sort(Comparator.comparingDouble(Face::depth));

        graphics.enableScissor(
                viewX, viewY,
                viewX + viewWidth,
                viewY + viewHeight
        );

        for (Face face : faces) {
            drawPolygon(graphics, face.points(), face.color());
        }

        graphics.disableScissor();
    }

    private static void addFace(
            List<Face> faces,
            Point[] cube,
            int[] indices,
            int color
    ) {
        Point[] points = new Point[indices.length];
        double depth = 0;

        for (int i = 0; i < indices.length; i++) {
            points[i] = cube[indices[i]];
            depth += points[i].depth();
        }

        faces.add(new Face(
                depth / indices.length,
                points,
                color
        ));
    }

    private static void drawPolygon(
            GuiGraphics graphics,
            Point[] points,
            int color
    ) {
        double minY = Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;

        for (Point p : points) {
            minY = Math.min(minY, p.y());
            maxY = Math.max(maxY, p.y());
        }

        int startY = (int) Math.floor(minY);
        int endY = (int) Math.ceil(maxY);

        for (int y = startY; y <= endY; y++) {
            double scanY = y + 0.5;
            List<Double> intersections = new ArrayList<>();

            for (int i = 0; i < points.length; i++) {
                Point a = points[i];
                Point b = points[(i + 1) % points.length];

                if ((a.y() <= scanY && b.y() > scanY)
                        || (b.y() <= scanY && a.y() > scanY)) {
                    double t = (scanY - a.y()) / (b.y() - a.y());
                    intersections.add(a.x() + t * (b.x() - a.x()));
                }
            }

            intersections.sort(Double::compare);

            for (int i = 0; i + 1 < intersections.size(); i += 2) {
                int left = (int) Math.floor(intersections.get(i));
                int right = (int) Math.ceil(intersections.get(i + 1));

                if (right > left) {
                    graphics.fill(left, y, right, y + 1, color);
                }
            }
        }
    }
}
