
package ru.worldeditgui;

import com.sk89q.worldedit.LocalSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.IncompleteRegionException;
import com.sk89q.worldedit.fabric.FabricAdapter;
import com.sk89q.worldedit.entity.Player;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.Region;
import com.sk89q.worldedit.world.World;
import net.minecraft.server.level.ServerPlayer;

import java.util.LinkedHashMap;
import java.util.Map;

public final class WorldEditSelectionService {

    private static final long MAX_BLOCKS = 20_000;

    private WorldEditSelectionService() {
    }

    private static Region getPlayerSelection(ServerPlayer serverPlayer)
            throws IncompleteRegionException {

        Player actor = FabricAdapter.adaptPlayer(serverPlayer);

        LocalSession session = WorldEdit.getInstance()
                .getSessionManager()
                .get(actor);

        World selectionWorld = session.getSelectionWorld();

        if (selectionWorld == null) {
            return null;
        }

        return session.getSelection(selectionWorld);
    }

    public static String getSelectionData(ServerPlayer serverPlayer) {
        try {
            Region region = getPlayerSelection(serverPlayer);

            if (region == null) {
                return "ERR|Сначала выдели область с помощью WorldEdit.";
            }

            var min = region.getMinimumPoint();
            var max = region.getMaximumPoint();

            long sizeX = (long) max.x() - min.x() + 1;
            long sizeY = (long) max.y() - min.y() + 1;
            long sizeZ = (long) max.z() - min.z() + 1;

            long volume = sizeX * sizeY * sizeZ;

            return "OK|"
                    + min.x() + "|"
                    + min.y() + "|"
                    + min.z() + "|"
                    + max.x() + "|"
                    + max.y() + "|"
                    + max.z() + "|"
                    + sizeX + "|"
                    + sizeY + "|"
                    + sizeZ + "|"
                    + volume;

        } catch (IncompleteRegionException exception) {
            return "ERR|Выделение не завершено. Поставь обе точки WorldEdit.";

        } catch (Exception exception) {
            WorldEditGuiRuCommon.LOGGER.error(
                    "Не удалось получить выделение WorldEdit",
                    exception
            );

            return "ERR|Ошибка получения выделения. Проверь лог игры.";
        }
    }

    public static String getSelectionBlocksData(ServerPlayer serverPlayer) {
        try {
            Region region = getPlayerSelection(serverPlayer);

            if (region == null) {
                return "ERR|Сначала выдели область с помощью WorldEdit.";
            }

            var min = region.getMinimumPoint();
            var max = region.getMaximumPoint();

            int minX = min.x();
            int minY = min.y();
            int minZ = min.z();

            int maxX = max.x();
            int maxY = max.y();
            int maxZ = max.z();

            long sizeX = (long) maxX - minX + 1;
            long sizeY = (long) maxY - minY + 1;
            long sizeZ = (long) maxZ - minZ + 1;

            long volume = sizeX * sizeY * sizeZ;

            if (volume <= 0 || volume > MAX_BLOCKS) {
                return "ERR|Слишком большая область. Максимум: "
                        + MAX_BLOCKS + " блоков в габаритах выделения.";
            }

            World world = WorldEdit.getInstance()
                    .getSessionManager()
                    .get(FabricAdapter.adaptPlayer(serverPlayer))
                    .getSelectionWorld();

            if (world == null) {
                return "ERR|Не удалось определить мир выделения.";
            }

            Map<String, Integer> palette = new LinkedHashMap<>();

            StringBuilder blockIds = new StringBuilder();

            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    for (int x = minX; x <= maxX; x++) {

                        BlockVector3 position =
                                BlockVector3.at(x, y, z);

                        String state;

                        if (region.contains(position)) {
                            state = world.getBlock(position).getAsString();
                        } else {
                            state = "minecraft:air";
                        }

                        Integer paletteId = palette.get(state);

                        if (paletteId == null) {
                            paletteId = palette.size();
                            palette.put(state, paletteId);
                        }

                        if (!blockIds.isEmpty()) {
                            blockIds.append(',');
                        }

                        blockIds.append(paletteId);
                    }
                }
            }

            StringBuilder paletteData = new StringBuilder();

            for (String state : palette.keySet()) {
                if (!paletteData.isEmpty()) {
                    paletteData.append(';');
                }

                paletteData.append(state);
            }

            return "BLOCKS|"
                    + sizeX + "|"
                    + sizeY + "|"
                    + sizeZ + "|"
                    + paletteData + "|"
                    + blockIds;

        } catch (IncompleteRegionException exception) {
            return "ERR|Выделение не завершено. Поставь обе точки WorldEdit.";

        } catch (Exception exception) {
            WorldEditGuiRuCommon.LOGGER.error(
                    "Не удалось загрузить блоки выделения",
                    exception
            );

            return "ERR|Ошибка загрузки блоков. Проверь лог игры.";
        }
    }
}
