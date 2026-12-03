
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
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class WorldEditSelectionService {

    private static final int CHUNK_SIZE = 512;

    private WorldEditSelectionService() {
    }

    private record Selection(
            Region region,
            World world
    ) {}

    private static Selection getPlayerSelection(
            ServerPlayer serverPlayer
    ) throws IncompleteRegionException {

        Player actor = FabricAdapter.adaptPlayer(serverPlayer);

        LocalSession session = WorldEdit.getInstance()
                .getSessionManager()
                .get(actor);

        World world = session.getSelectionWorld();

        if (world == null) {
            return null;
        }

        return new Selection(
                session.getSelection(world),
                world
        );
    }

    public static String getSelectionData(ServerPlayer player) {
        try {
            Selection selection = getPlayerSelection(player);

            if (selection == null) {
                return "ERR|Сначала выдели область WorldEdit.";
            }

            var min = selection.region().getMinimumPoint();
            var max = selection.region().getMaximumPoint();

            long x = (long) max.x() - min.x() + 1;
            long y = (long) max.y() - min.y() + 1;
            long z = (long) max.z() - min.z() + 1;

            return "OK|"
                    + min.x() + "|"
                    + min.y() + "|"
                    + min.z() + "|"
                    + max.x() + "|"
                    + max.y() + "|"
                    + max.z() + "|"
                    + x + "|"
                    + y + "|"
                    + z + "|"
                    + Math.multiplyExact(Math.multiplyExact(x, y), z);

        } catch (Exception exception) {
            WorldEditGuiRuCommon.LOGGER.error(
                    "Ошибка получения выделения",
                    exception
            );

            return "ERR|Не удалось получить выделение WorldEdit.";
        }
    }

    public static void sendSelectionBlocks(ServerPlayer player) {
        try {
            Selection selection = getPlayerSelection(player);

            if (selection == null) {
                send(player, "ERR|Сначала выдели область WorldEdit.");
                return;
            }

            Region region = selection.region();
            World world = selection.world();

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

            long volume = Math.multiplyExact(
                    Math.multiplyExact(sizeX, sizeY),
                    sizeZ
            );

            if (volume <= 0 || volume > Integer.MAX_VALUE - 8L) {
                send(player, "ERR|Размер выделения превышает возможности массива Java.");
                return;
            }

            Map<String, Integer> palette = new LinkedHashMap<>();
            List<Integer> blockIds = new ArrayList<>((int) volume);

            // Читаем блоки в порядке X, затем Z, затем Y.
            for (long y = minY; y <= (long) maxY; y++) {
                for (long z = minZ; z <= (long) maxZ; z++) {
                    for (long x = minX; x <= (long) maxX; x++) {

                        BlockVector3 position = BlockVector3.at(
                                (int) x,
                                (int) y,
                                (int) z
                        );

                        String state;

                        if (region.contains(position)) {
                            state = world.getBlock(position).getAsString();
                        } else {
                            state = "minecraft:air";
                        }

                        Integer id = palette.get(state);

                        if (id == null) {
                            id = palette.size();
                            palette.put(state, id);
                        }

                        blockIds.add(id);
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

            // Сначала отправляем размеры и палитру.
            send(
                    player,
                    "META|"
                            + sizeX + "|"
                            + sizeY + "|"
                            + sizeZ + "|"
                            + paletteData
            );

            int totalChunks = (blockIds.size() + CHUNK_SIZE - 1)
                    / CHUNK_SIZE;

            // Затем отправляем блоки небольшими частями.
            for (int chunk = 0; chunk < totalChunks; chunk++) {

                int start = chunk * CHUNK_SIZE;
                int end = Math.min(
                        start + CHUNK_SIZE,
                        blockIds.size()
                );

                StringBuilder data = new StringBuilder();

                for (int i = start; i < end; i++) {
                    if (!data.isEmpty()) {
                        data.append(',');
                    }

                    data.append(blockIds.get(i));
                }

                send(
                        player,
                        "CHUNK|" + chunk + "|" + data
                );
            }

            send(player, "DONE|" + blockIds.size());

            WorldEditGuiRuCommon.LOGGER.info(
                    "WorldEdit GUI RU: отправлено {} блоков игроку {}",
                    blockIds.size(),
                    player.getGameProfile().getName()
            );

        } catch (Exception exception) {
            WorldEditGuiRuCommon.LOGGER.error(
                    "Ошибка загрузки блоков выделения",
                    exception
            );

            send(
                    player,
                    "ERR|Ошибка чтения блоков. Проверь серверный лог."
            );
        }
    }

    private static void send(ServerPlayer player, String data) {
        ServerPlayNetworking.send(
                player,
                new WorldEditPayloads.SelectionResponse(data)
        );
    }
}
