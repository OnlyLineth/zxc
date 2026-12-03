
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

    private static String status = "LOADING";

    private static int sizeX;
    private static int sizeY;
    private static int sizeZ;

    private static String[] blockPalette = new String[0];
    private static int[] blockIds = new int[0];

    private static int receivedBlocks;
    private static int totalBlocks;
    private static int receivedChunks;
    private static int totalChunks;

    private static boolean blocksLoaded;

    // Камера
    private float cameraYaw = 0.75f;
    private float cameraPitch = 0.45f;
    private float cameraZoom = 12.0f;

    private float cameraPanX;
    private float cameraPanY;

    private double lastMouseX;
    private double lastMouseY;

    private int draggingButton = -1;

    public WorldEdit3DScreen(Screen parent) {
        super(Component.literal("WorldEdit GUI RU — 3D-редактор"));
        this.parent = parent;
    }

    public static void receiveData(String data) {
        if (data == null) {
            return;
        }

        try {
            if (data.startsWith("ERR|")) {
                status = data.substring(4);
                blocksLoaded = false;
                return;
            }

            if (data.startsWith("META|")) {
                String[] parts = data.split("\\|", 5);

                if (parts.length != 5) {
                    throw new IllegalArgumentException(
                            "Неверные метаданные"
                    );
                }

                sizeX = Integer.parseInt(parts[1]);
                sizeY = Integer.parseInt(parts[2]);
                sizeZ = Integer.parseInt(parts[3]);

                long volume = (long) sizeX * sizeY * sizeZ;

                if (volume <= 0
                        || volume > Integer.MAX_VALUE - 8L) {
                    throw new IllegalArgumentException(
                            "Размер не поддерживается"
                    );
                }

                totalBlocks = (int) volume;
                blockPalette = parts[4].split(";", -1);
                blockIds = new int[totalBlocks];

                receivedBlocks = 0;
                receivedChunks = 0;
                totalChunks = (totalBlocks + 511) / 512;

                blocksLoaded = false;
                status = "LOADING";
                return;
            }

            if (data.startsWith("CHUNK|")) {
                if (blockIds.length == 0) {
                    return;
                }

                String[] parts = data.split("\\|", 3);

                if (parts.length != 3) {
                    throw new IllegalArgumentException(
                            "Неверный пакет блоков"
                    );
                }

                int chunkIndex = Integer.parseInt(parts[1]);
                int start = chunkIndex * 512;

                if (chunkIndex < 0
                        || start >= blockIds.length) {
                    throw new IllegalArgumentException(
                            "Неверный номер части"
                    );
                }

                String[] ids = parts[2].split(",");

                for (int i = 0; i < ids.length; i++) {
                    int id = Integer.parseInt(ids[i]);

                    if (id < 0 || id >= blockPalette.length) {
                        throw new IllegalArgumentException(
                                "Неверный ID блока"
                        );
                    }

                    int target = start + i;

                    if (target >= blockIds.length) {
                        throw new IllegalArgumentException(
                                "Слишком много блоков"
                        );
                    }

                    blockIds[target] = id;
                }

                receivedBlocks += ids.length;
                receivedChunks++;
                status = "LOADING";
                return;
            }

            if (data.startsWith("DONE|")) {
                int expected = Integer.parseInt(
                        data.substring(5)
                );

                if (expected != totalBlocks
                        || receivedBlocks != totalBlocks) {
                    throw new IllegalArgumentException(
                            "Получены не все блоки"
                    );
                }

                blocksLoaded = true;
                status = "OK";
            }

        } catch (Exception exception) {
            blocksLoaded = false;
            status = "ERR|Ошибка обработки данных блоков.";

            blockPalette = new String[0];
            blockIds = new int[0];

            WorldEditGuiRuCommon.LOGGER.error(
                    "Ошибка обработки данных 3D-редактора",
                    exception
            );
        }
    }

    @Override
    protected void init() {
        super.init();
        requestSelection();
    }

    private void requestSelection() {
        Minecraft client = Minecraft.getInstance();

        if (client.player == null
                || client.getConnection() == null) {
            status = "ERR|Нет подключения к серверу.";
            return;
        }

        status = "LOADING";
        blocksLoaded = false;

        blockPalette = new String[0];
        blockIds = new int[0];

        receivedBlocks = 0;
        receivedChunks = 0;
        totalBlocks = 0;
        totalChunks = 0;

        ClientPlayNetworking.send(
                new WorldEditPayloads.SelectionRequest("selection")
        );
    }

    private void renderWorld(
            GuiGraphics graphics,
            int viewX,
            int viewY,
            int viewWidth,
            int viewHeight
    ) {
        graphics.enableScissor(
                viewX + 1,
                viewY + 1,
                viewX + viewWidth - 1,
                viewY + viewHeight - 1
        );

        if (blocksLoaded) {
            WorldEditPreviewRenderer.render(
                    graphics,
                    blockPalette,
                    blockIds,
                    sizeX,
                    sizeY,
                    sizeZ,
                    cameraYaw,
                    cameraPitch,
                    cameraZoom,
                    cameraPanX,
                    cameraPanY,
                    viewX,
                    viewY,
                    viewWidth,
                    viewHeight
            );
        }

        graphics.disableScissor();
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        graphics.fill(
                0, 0, width, height, BACKGROUND
        );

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

        graphics.drawString(
                font,
                "3D-РЕДАКТОР",
                27,
                22,
                TEXT
        );

        graphics.drawString(
                font,
                "WORLD EDIT GUI RU",
                27,
                36,
                SECONDARY
        );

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

        renderWorld(
                graphics,
                viewX,
                viewY,
                viewWidth,
                viewHeight
        );

        if (!blocksLoaded) {
            String message;

            if ("LOADING".equals(status)) {
                message = "Загрузка блоков: "
                        + receivedBlocks + " / " + totalBlocks;
            } else {
                message = status.startsWith("ERR|")
                        ? status.substring(4)
                        : "Ожидание данных WorldEdit";
            }

            graphics.drawCenteredString(
                    font,
                    message,
                    viewX + viewWidth / 2,
                    viewY + viewHeight / 2,
                    SECONDARY
            );
        }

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
                    "Размер: " + sizeX + " x "
                            + sizeY + " x " + sizeZ,
                    toolsX,
                    125,
                    SECONDARY
            );

            graphics.drawString(
                    font,
                    "Блоков: " + receivedBlocks,
                    toolsX,
                    145,
                    PURPLE
            );

            graphics.drawString(
                    font,
                    "Видов: " + blockPalette.length,
                    toolsX,
                    163,
                    TEXT
            );
        } else {
            graphics.drawString(
                    font,
                    "Частей: " + receivedChunks
                            + " / " + totalChunks,
                    toolsX,
                    125,
                    SECONDARY
            );
        }

        graphics.drawString(
                font,
                "Управление камерой",
                toolsX,
                205,
                PURPLE
        );

        graphics.drawString(
                font,
                "ЛКМ — вращение",
                toolsX,
                225,
                SECONDARY
        );

        graphics.drawString(
                font,
                "ПКМ — перемещение",
                toolsX,
                243,
                SECONDARY
        );

        graphics.drawString(
                font,
                "Колесо — масштаб",
                toolsX,
                261,
                SECONDARY
        );

        graphics.drawString(
                font,
                "Масштаб: " + (int) cameraZoom,
                toolsX,
                290,
                TEXT
        );

        graphics.drawString(
                font,
                "Мир не изменён",
                toolsX,
                315,
                0xFF83C995
        );

        if (totalBlocks > 0 && !blocksLoaded) {
            int barX = viewX + 20;
            int barY = viewY + viewHeight - 35;
            int barWidth = viewWidth - 40;

            graphics.fill(
                    barX,
                    barY,
                    barX + barWidth,
                    barY + 6,
                    BORDER
            );

            int progressWidth = (int) (
                    barWidth * Math.min(
                            1.0,
                            (double) receivedBlocks / totalBlocks
                    )
            );

            graphics.fill(
                    barX,
                    barY,
                    barX + progressWidth,
                    barY + 6,
                    PURPLE
            );
        }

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

        int buttonX = width - 125;
        int buttonY = height - 48;

        boolean hovered =
                mouseX >= buttonX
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

        int viewWidth = Math.max(100, width - 300);
        int viewHeight = Math.max(80, height - 125);

        boolean insideViewport =
                event.x() >= 30
                        && event.x() <= 30 + viewWidth
                        && event.y() >= 75
                        && event.y() <= 75 + viewHeight;

        if (insideViewport
                && (event.button() == GLFW.GLFW_MOUSE_BUTTON_1
                || event.button() == GLFW.GLFW_MOUSE_BUTTON_2)) {
            draggingButton = event.button();
            lastMouseX = event.x();
            lastMouseY = event.y();
            return true;
        }

        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == draggingButton) {
            draggingButton = -1;
            return true;
        }

        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseDragged(
            MouseButtonEvent event,
            double dragX,
            double dragY
    ) {
        if (event.button() != draggingButton) {
            return super.mouseDragged(event, dragX, dragY);
        }

        double dx = event.x() - lastMouseX;
        double dy = event.y() - lastMouseY;

        lastMouseX = event.x();
        lastMouseY = event.y();

        if (draggingButton == GLFW.GLFW_MOUSE_BUTTON_1) {
            cameraYaw += (float) dx * 0.01f;
            cameraPitch += (float) dy * 0.01f;

            cameraPitch = Math.max(
                    -1.45f,
                    Math.min(1.45f, cameraPitch)
            );
        } else if (draggingButton == GLFW.GLFW_MOUSE_BUTTON_2) {
            cameraPanX += (float) dx;
            cameraPanY += (float) dy;
        }

        return true;
    }

    @Override
    public boolean mouseScrolled(
            double mouseX,
            double mouseY,
            double horizontalAmount,
            double verticalAmount
    ) {
        cameraZoom += (float) verticalAmount * 1.5f;

        cameraZoom = Math.max(
                3.0f,
                Math.min(40.0f, cameraZoom)
        );

        return true;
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
