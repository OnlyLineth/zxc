
package ru.worldeditgui;

import com.sk89q.worldedit.LocalSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.IncompleteRegionException;
import com.sk89q.worldedit.fabric.FabricAdapter;
import com.sk89q.worldedit.entity.Player;
import com.sk89q.worldedit.regions.Region;
import com.sk89q.worldedit.world.World;
import net.minecraft.server.level.ServerPlayer;

public final class WorldEditSelectionService {

    private WorldEditSelectionService() {
    }

    public static String getSelectionData(ServerPlayer serverPlayer) {
        try {
            Player actor = FabricAdapter.adaptPlayer(serverPlayer);

            LocalSession session = WorldEdit.getInstance()
                    .getSessionManager()
                    .get(actor);

            World selectionWorld = session.getSelectionWorld();

            if (selectionWorld == null) {
                return "ERR|Сначала выдели область с помощью WorldEdit.";
            }

            Region region = session.getSelection(selectionWorld);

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

            return "OK|"
                    + minX + "|"
                    + minY + "|"
                    + minZ + "|"
                    + maxX + "|"
                    + maxY + "|"
                    + maxZ + "|"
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
}
