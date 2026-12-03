
package ru.worldeditgui;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class WorldEdit3DScreen extends Screen {

    private static final int BACKGROUND = 0xFF17181C;
    private static final int PANEL = 0xFF202127;
    private static final int BORDER = 0xFF383A43;
    private static final int TEXT = 0xFFE7E7EB;
    private static final int SECONDARY = 0xFF9698A2;
    private static final int PURPLE = 0xFF8875B5;

    private final Screen parent;

    private static String selectionData = "LOADING";

    private static int sizeX;
    private static int sizeY;
    private static int sizeZ;

    private static String[] blockPalette = new String[0];
    private static int[] blockIds = new int[0];

    private static boolean blocksLoaded;

    public WorldEdit3DScreen(Screen parent) {
        super(Component.literal("WorldEdit GUI RU — 3D-редактор"));
        this.parent = parent;
    }

    public static void setSelectionData(String data) {
        selectionData = data;
        blocksLoaded = false;
        blockPalette = new String[0];
        blockIds = new int[0];

        if (data == null || !data.startsWith("BLOCKS|")) {
            return;
        }

        try {
            String[] parts = data.split("\\|", 6);

            if (parts.length != 6) {
                throw new IllegalArgumentException("Неверный формат данных");
            }

            sizeX = Integer.parseInt(parts[1]);
            sizeY = Integer.parseInt(parts[2]);
            sizeZ = Integer.parseInt(parts[3]);

            if (sizeX <= 0 || sizeY <= 0 || sizeZ <= 0) {
                throw new IllegalArgumentException("Неверные размеры");
            }

            long expectedCount =
                    (long) sizeX * sizeY * sizeZ;

            if (expectedCount > 20_000) {
                throw new IllegalArgumentException("Слишком много блоков");
            }

            blockPalette = parts[4].split(";", -1);

            String[] encodedIds = parts[5].split(",", -1);

            if (encodedIds.length != expectedCount) {
                throw new IllegalArgumentException(
                        "Количество блоков не совпадает с размерами"
                );
            }

            blockIds = new int[encodedIds.length];

            for (int i = 0; i < encodedIds.length; i++) {
                int id = Integer.parseInt(encodedIds[i]);

                if (id < 0 || id >= blockPalette.length) {
                    throw new IllegalArgumentException(
                            "Некорректный номер блока"
                    );
                }

                blockIds[i] = id;
            }

            blocksLoaded = true;
            selectionData = "OK";

        } catch (Exception exception) {
            blocksLoaded = false;
            selectionData = "ERR|Не удалось обработать блоки выделения.";

            blockPalette = new String[0];
            blockIds = new int[0];
        }
    }

    @Override
    protected void init() {
        super.init();
        requestSelection();
    }

    private void requestSelection() {
        Minecraft client = Minecraft.getInstance();

        if (client.player == null || client.getConnection() == null) {
            selectionData = "ERR|Нет подключения к серверу.";
            blocksLoaded = false;
            return;
        }

        selectionData = "LOADING";
        blocksLoaded = false;

        ClientPlayNetworking.send(
                new WorldEditPayloads.SelectionRequest("selection")
        );
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        graphics.fill(0, 0, width, height, BACKGROUND);

        int panelX = 12;
        int panelY = 10;
        int panelWidth = width - 24;
        int panelHeight = height - 20;

        graphics.fill(
                panelX,
                panelY,
                panelX + panelWidth,
                panelY + panelHeight,
                BORDER
        );

        graphics.fill(
                panelX + 1,
                panelY + 1,
                panelX + panelWidth - 1,
                panelY + panelHeight - 1,
                PANEL
        );

        graphics.fill(
                panelX + 1,
                panelY + 1,
                panelX + panelWidth - 1,
                panelY + 52,
                0xFF292B32
        );

        graphics.drawString(font, "3D-РЕДАКТОР", 27, 22, TEXT);
        graphics.drawString(font, "WORLD EDIT GUI RU", 27, 36, SECONDARY);

        // Область будущего 3D-просмотра
        int viewX = 30;
        int viewY = 75;
        int viewWidth = Math.max(100, width - 300);
        int viewHeight = Math.max(80, height - 125);

        graphics.fill(
                viewX,
                viewY,
                viewX + viewWidth,
                viewY + viewHeight,
                BORDER
        );

        graphics.fill(
                viewX + 1,
                viewY + 1,
                viewX + viewWidth - 1,
                viewY + viewHeight - 1,
                0xFF191A20
        );

        String message;

        if (blocksLoaded) {
            message = "Блоки загружены! Следующий этап — 3D-рендеринг.";
        } else if ("LOADING".equals(selectionData)) {
            message = "Загрузка блоков с сервера...";
        } else if (selectionData != null
                && selectionData.startsWith("ERR|")) {
            message = "Ошибка загрузки выделения";
        } else {
            message = "Ожидание данных WorldEdit";
        }

        graphics.drawCenteredString(
                font,
                message,
                viewX + viewWidth / 2,
                viewY + viewHeight / 2,
                SECONDARY
        );

        // Правая панель
        int toolsX = width - 245;

        graphics.drawString(
                font,
                "ИНСТРУМЕНТЫ",
                toolsX,
                80,
                PURPLE
        );

        graphics.drawString(
                font,
                "Выделение WorldEdit",
                toolsX,
                103,
                TEXT
        );

        if (blocksLoaded) {
            graphics.drawString(
                    font,
                    "Размеры: " + sizeX + " x " + sizeY + " x " + sizeZ,
                    toolsX,
                    125,
                    SECONDARY
            );

            graphics.drawString(
                    font,
                    "Загружено: " + blockIds.length,
                    toolsX,
                    145,
                    PURPLE
            );

            graphics.drawString(
                    font,
                    "Видов блоков: " + blockPalette.length,
                    toolsX,
                    163,
                    TEXT
            );

            graphics.drawString(
                    font,
                    "Палитра блоков готова",
                    toolsX,
                    183,
                    SECONDARY
            );

        } else if (selectionData != null
                && selectionData.startsWith("ERR|")) {

            graphics.drawString(
                    font,
                    selectionData.substring(4),
                    toolsX,
                    125,
                    0xFFFF7777
            );

        } else {
            graphics.drawString(
                    font,
                    "Получение блоков...",
                    toolsX,
                    125,
                    SECONDARY
            );
        }

        graphics.drawString(
                font,
                "Поворот: 0°",
                toolsX,
                220,
                SECONDARY
        );

        graphics.drawString(
                font,
                "Отражение: нет",
                toolsX,
                240,
                SECONDARY
        );

        graphics.drawString(
                font,
                "Мир не изменён",
                toolsX,
                270,
                0xFF83C995
        );

        // Обновить
        int refreshX = width - 245;
        int refreshY = height - 48;

        boolean refreshHovered =
                mouseX >= refreshX
                        && mouseX <= refreshX + 105
                        && mouseY >= refreshY
                        && mouseY <= refreshY + 27;

        graphics.fill(
                refreshX,
                refreshY,
                refreshX + 105,
                refreshY + 27,
                refreshHovered ? PURPLE : BORDER
        );

        graphics.drawCenteredString(
                font,
                "Обновить",
                refreshX + 52,
                refreshY + 9,
                TEXT
        );

        // Назад
        int buttonX = width - 125;
        int buttonY = height - 48;

        boolean hovered = mouseX >= buttonX
                && mouseX <= buttonX + 100
                && mouseY >= buttonY
                && mouseY <= buttonY + 27;

        graphics.fill(
                buttonX,
                buttonY,
                buttonX + 100,
                buttonY + 27,
                hovered ? PURPLE : BORDER
        );

        graphics.drawCenteredString(
                font,
                "Назад",
                buttonX + 50,
                buttonY + 9,
                TEXT
        );

        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(
            MouseButtonEvent event,
            boolean doubled
    ) {
        if (event.button() == GLFW.GLFW_MOUSE_BUTTON_1) {

            int refreshX = width - 245;
            int refreshY = height - 48;

            if (event.x() >= refreshX
                    && event.x() <= refreshX + 105
                    && event.y() >= refreshY
                    && event.y() <= refreshY + 27) {

                requestSelection();
                return true;
            }

            int buttonX = width - 125;
            int buttonY = height - 48;

            if (event.x() >= buttonX
                    && event.x() <= buttonX + 100
                    && event.y() >= buttonY
                    && event.y() <= buttonY + 27) {

                Minecraft.getInstance().setScreen(parent);
                return true;
            }
        }

        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_ESCAPE) {
            Minecraft.getInstance().setScreen(parent);
            return true;
        }

        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
