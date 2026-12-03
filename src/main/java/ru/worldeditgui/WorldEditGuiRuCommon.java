
package ru.worldeditgui;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WorldEditGuiRuCommon implements ModInitializer {

    public static final String MOD_ID = "worldedit_gui_ru";

    public static final Logger LOGGER =
            LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {

        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> {

                    dispatcher.register(
                            Commands.literal("wegui3dtest")
                                    .executes(context -> {

                                        if (!FabricLoader.getInstance()
                                                .isModLoaded("worldedit")) {
                                            context.getSource().sendFailure(
                                                    Component.literal(
                                                            "WorldEdit не установлен на сервере."
                                                    )
                                            );
                                            return 0;
                                        }

                                        if (!(context.getSource().getEntity()
                                                instanceof ServerPlayer player)) {
                                            context.getSource().sendFailure(
                                                    Component.literal(
                                                            "Команду может выполнить только игрок."
                                                    )
                                            );
                                            return 0;
                                        }

                                        String result =
                                                WorldEditSelectionService
                                                        .getSelectionInfo(player);

                                        context.getSource().sendSuccess(
                                                () -> Component.literal(result),
                                                false
                                        );

                                        return 1;
                                    })
                    );
                }
        );

        LOGGER.info("WorldEdit GUI RU: server initializer loaded");
    }
}
