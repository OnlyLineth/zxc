
package ru.worldeditgui;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public final class WorldEditPayloads {

    private static final String MOD_ID = "worldedit_gui_ru";

    private WorldEditPayloads() {
    }

    public record SelectionRequest(String request)
            implements CustomPacketPayload {

        public static final Type<SelectionRequest> TYPE =
                new Type<>(
                        Identifier.fromNamespaceAndPath(
                                MOD_ID,
                                "selection_request"
                        )
                );

        public static final StreamCodec<
                RegistryFriendlyByteBuf,
                SelectionRequest
                > CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8,
                SelectionRequest::request,
                SelectionRequest::new
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record SelectionResponse(String data)
            implements CustomPacketPayload {

        public static final Type<SelectionResponse> TYPE =
                new Type<>(
                        Identifier.fromNamespaceAndPath(
                                MOD_ID,
                                "selection_response"
                        )
                );

        public static final StreamCodec<
                RegistryFriendlyByteBuf,
                SelectionResponse
                > CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8,
                SelectionResponse::data,
                SelectionResponse::new
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
