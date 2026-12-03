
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

    public static String getSelectionInfo(ServerPlayer serverPlayer) {

        try {
            Player actor =
                    FabricAdapter.get().fromNativePlayer(serverPlayer);

            LocalSession session =
                    WorldEdit.getInstance()
                            .getSessionManager()
                            .get(actor);

            World selectionWorld = session.getSelectionWorld();

            if (selectionWorld == null) {
                return "Сначала выдели область с помощью WorldEdit.";
            }

            Region region = session.getSelection(selectionWorld);

            var min = region.getMinimumPoint();
            var max = region.getMaximumPoint();

            return "Выделение найдено! "
                    + "От [" + min.x() + ", " + min.y() + ", " + min.z() + "] "
                    + "до [" + max.x() + ", " + max.y() + ", " + max.z() + "]";

        } catch (IncompleteRegionException exception) {
            return "Выделение не завершено. Поставь обе точки WorldEdit.";
        } catch (Exception exception) {
            WorldEditGuiRuCommon.LOGGER.error(
                    "Не удалось получить выделение WorldEdit",
                    exception
            );

            return "Ошибка получения выделения WorldEdit. Проверь лог игры.";
        }
    }
}
