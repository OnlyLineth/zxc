
package ru.worldeditgui;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public class WorldEditGuiRu implements ClientModInitializer {

    private static final String MOD_ID = "worldedit_gui_ru";

    private static final KeyMapping.Category KEY_CATEGORY =
            KeyMapping.Category.register(
                    Identifier.fromNamespaceAndPath(MOD_ID, "main")
            );

    private static KeyMapping openMenuKey;

    @Override
    public void onInitializeClient() {

        ClientPlayNetworking.registerGlobalReceiver(
                WorldEditPayloads.SelectionResponse.TYPE,
                (payload, context) ->
                        context.client().execute(
                                () -> WorldEdit3DScreen.receiveData(
                                        payload.data()
                                )
                        )
        );

        openMenuKey = KeyBindingHelper.registerKeyBinding(
                new KeyMapping(
                        "key.worldedit_gui_ru.open",
                        InputConstants.Type.KEYSYM,
                        InputConstants.KEY_G,
                        KEY_CATEGORY
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                if (client.player != null) {
                    if (client.screen instanceof WorldEditScreen) {
                        client.setScreen(null);
                    } else {
                        client.setScreen(new WorldEditScreen());
                    }
                }
            }
        });

        ClientCommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess) ->
                        dispatcher.register(
                                ClientCommandManager.literal("wegui")
                                        .executes(context -> {
                                            Minecraft client =
                                                    context.getSource().getClient();

                                            client.execute(() ->
                                                    client.setScreen(
                                                            new WorldEditScreen()
                                                    )
                                            );

                                            return 1;
                                        })
                        )
        );
    }

    public static void runWorldEdit(String command) {

        Minecraft client = Minecraft.getInstance();

        if (client.player == null
                || client.getConnection() == null
                || command == null) {
            return;
        }

        String normalized = command.trim();

        if (normalized.isEmpty()) {
            return;
        }

        if (normalized.startsWith("//")) {
            normalized = normalized.substring(2).trim();
        } else if (normalized.startsWith("/")) {
            normalized = normalized.substring(1).trim();
        }

        if (!normalized.isEmpty()) {
            client.getConnection().sendCommand("/" + normalized);
        }
    }

    public static void runWorldEditChat(String command) {

        Minecraft client = Minecraft.getInstance();

        if (client.player == null
                || client.getConnection() == null
                || command == null) {
            return;
        }

        String normalized = command.trim();

        if (!normalized.isEmpty()) {
            client.getConnection().sendChat(normalized);
        }
    }
}
