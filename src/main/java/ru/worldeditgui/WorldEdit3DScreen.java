
package ru.worldeditgui;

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

    public WorldEdit3DScreen(Screen parent) {
        super(Component.literal("WorldEdit GUI RU — 3D-редактор"));
        this.parent = parent;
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

        // Область будущего 3D-просмотра
        int viewX = 30;
        int viewY = 75;
        int viewWidth = width - 300;
        int viewHeight = height - 125;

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

        String message = "3D-просмотр будет подключён на следующем этапе";

        graphics.drawCenteredString(
                font,
                message,
                viewX + viewWidth / 2,
                viewY + viewHeight / 2,
                SECONDARY
        );

        // Правая панель инструментов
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
                105,
                TEXT
        );

        graphics.drawString(
                font,
                "Размер: не загружен",
                toolsX,
                125,
                SECONDARY
        );

        graphics.drawString(
                font,
                "Поворот: 0°",
                toolsX,
                155,
                SECONDARY
        );

        graphics.drawString(
                font,
                "Отражение: нет",
                toolsX,
                175,
                SECONDARY
        );

        graphics.drawString(
                font,
                "Изменения пока не применены",
                toolsX,
                215,
                SECONDARY
        );

        // Кнопка возврата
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
