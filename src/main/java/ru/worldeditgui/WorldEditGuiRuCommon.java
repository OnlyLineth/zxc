
package ru.worldeditgui;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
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

        // Регистрация сетевых пакетов
        PayloadTypeRegistry.playC2S().register(
                WorldEditPayloads.SelectionRequest.TYPE,
                WorldEditPayloads.SelectionRequest.CODEC
        );

        PayloadTypeRegistry.playS2C().register(
                WorldEditPayloads.SelectionResponse.TYPE,
                WorldEditPayloads.SelectionResponse.CODEC
        );

        // Получение запроса от клиента
        ServerPlayNetworking.registerGlobalReceiver(
                WorldEditPayloads.SelectionRequest.TYPE,
                (payload, context) -> {

                    ServerPlayer player = context.player();

                    if (!FabricLoader.getInstance()
                            .isModLoaded("worldedit")) {

                        ServerPlayNetworking.send(
                                player,
                                new WorldEditPayloads.SelectionResponse(
                                        "ERR|WorldEdit не установлен на сервере."
                                )
                        );

                        return;
                    }

                    String data =
                            WorldEditSelectionService.getSelectionData(player);

                    ServerPlayNetworking.send(
                            player,
                            new WorldEditPayloads.SelectionResponse(data)
                    );
                }
        );

        // Тестовая команда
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
                                                        .getSelectionData(player);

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
