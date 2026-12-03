
package ru.worldeditgui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class WorldEditScreen extends Screen {

    // Палитра
    private static final int BACKGROUND = 0xFF17181C;
    private static final int PANEL = 0xFF202127;
    private static final int PANEL_LIGHT = 0xFF292B32;
    private static final int PANEL_HOVER = 0xFF343640;
    private static final int BORDER = 0xFF383A43;
    private static final int TEXT = 0xFFE7E7EB;
    private static final int TEXT_SECONDARY = 0xFF9698A2;
    private static final int PURPLE = 0xFF8875B5;
    private static final int PURPLE_DARK = 0xFF51436F;

    private static final Map<String, List<Action>> PAGES =
            new LinkedHashMap<>();

    static {
        PAGES.put("Выделение", List.of(
                new Action("Поставить точку 1 здесь", "pos1"),
                new Action("Поставить точку 2 здесь", "pos2"),
                new Action("Точка 1 по взгляду", "hpos1"),
                new Action("Точка 2 по взгляду", "hpos2"),
                new Action("Выделить кубоид", "sel cuboid"),
                new Action("Выделить сферу", "sel sphere"),
                new Action("Расширить на 5 блоков", "expand 5"),
                new Action("Сузить на 5 блоков", "contract 5"),
                new Action("Показать размер", "size"),
                new Action("Показать центр", "center")
        ));

        PAGES.put("Блоки", List.of(
                new Action("Заполнить камнем", "set stone"),
                new Action("Заполнить воздухом", "set air"),
                new Action("Заменить землю камнем", "replace dirt stone"),
                new Action("Стены из камня", "walls stone"),
                new Action("Поверхность из камня", "faces stone"),
                new Action("Покрыть травой", "overlay grass_block"),
                new Action("Натурализовать", "naturalize"),
                new Action("Залить водой", "set water"),
                new Action("Залить лавой", "set lava"),
                new Action("Очистить выделение", "set air")
        ));

        PAGES.put("Постройки", List.of(
                new Action("Копировать", "copy"),
                new Action("Вырезать", "cut"),
                new Action("Вставить", "paste"),
                new Action("Вставить без воздуха", "paste -a"),
                new Action("Повернуть на 90°", "rotate 90"),
                new Action("Повернуть на 180°", "rotate 180"),
                new Action("Отразить", "flip"),
                new Action("Повторить 3 раза", "stack 3"),
                new Action("Переместить на 5 блоков", "move 5")
        ));

        PAGES.put("Генерация", List.of(
                new Action("Сфера (камень, радиус 5)", "sphere stone 5"),
                new Action("Полая сфера", "hsphere stone 5"),
                new Action("Цилиндр", "cyl stone 5 10"),
                new Action("Полый цилиндр", "hcyl stone 5 10"),
                new Action("Пирамида", "pyramid stone 5"),
                new Action("Полая пирамида", "hpyramid stone 5")
        ));

        PAGES.put("Кисти", List.of(
                new Action("Кисть: сфера камня", "brush sphere stone 5"),
                new Action("Кисть: сглаживание", "brush smooth 3"),
                new Action("Кисть: цилиндр", "brush cylinder stone 4 8"),
                new Action("Снять кисть", "brush none"),
                new Action("Очистить маску кисти", "mask")
        ));

        PAGES.put("Маски", List.of(
                new Action("Сбросить маску", "gmask"),
                new Action("Маска: только камень", "gmask stone"),
                new Action("Маска: только земля", "gmask dirt"),
                new Action("Маска: только воздух", "gmask air"),
                new Action("Справка по маскам", "help masks")
        ));

        PAGES.put("Схематики", List.of(
                new Action("Список схем", "schem list"),
                new Action("Форматы схем", "schem formats"),
                new Action("Сохранить как my_build", "schem save my_build"),
                new Action("Загрузить my_build", "schem load my_build"),
                new Action("Вставить схему", "paste")
        ));

        PAGES.put("История", List.of(
                new Action("Отменить действие", "undo"),
                new Action("Повторить действие", "redo"),
                new Action("Очистить историю", "clearhistory")
        ));

        PAGES.put("Биомы и другое", List.of(
                new Action("Информация о биоме", "biomeinfo"),
                new Action("Справка WorldEdit", "help"),
                new Action("Версия WorldEdit", "version"),
                new Action("Снять выделение", "sel"),
                new Action("Снять ограничения выделения", "limit")
        ));
    }

    private String selectedPage = "Выделение";

    private String commandText = "";
    private int cursorPosition = 0;
    private boolean commandFocused = false;

    private final List<ClickArea> clickAreas = new ArrayList<>();
    private final Map<String, Float> hoverAnimations =
            new LinkedHashMap<>();

    private long openedAt;
    private long pageChangedAt;
    private long lastFrameAt;

    public WorldEditScreen() {
        super(Component.literal("WorldEdit GUI RU"));

        openedAt = System.currentTimeMillis();
        pageChangedAt = openedAt;
        lastFrameAt = System.nanoTime();
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        long now = System.currentTimeMillis();
        long nanoNow = System.nanoTime();

        float frameTime = Math.min(
                0.05f,
                (nanoNow - lastFrameAt) / 1_000_000_000f
        );

        lastFrameAt = nanoNow;

        float appearance = Math.min(
                1.0f,
                (now - openedAt) / 260.0f
        );

        float pageAppearance = Math.min(
                1.0f,
                (now - pageChangedAt) / 180.0f
        );

        clickAreas.clear();

        // Фон
        graphics.fill(0, 0, width, height, BACKGROUND);

        // Основная панель
        int panelX = 12;
        int panelY = 10;
        int panelWidth = width - 24;
        int panelHeight = height - 20;

        drawPanel(
                graphics,
                panelX,
                panelY,
                panelWidth,
                panelHeight,
                PANEL,
                BORDER,
                appearance
        );

        // Верхняя панель
        graphics.fill(
                panelX + 1,
                panelY + 1,
                panelX + panelWidth - 1,
                panelY + 52,
                alpha(PANEL_LIGHT, appearance)
        );

        graphics.drawString(
                font,
                "WORLD EDIT",
                27,
                22,
                alpha(TEXT, appearance)
        );

        graphics.drawString(
                font,
                "GUI RU  /  BUILDER TOOLS",
                27,
                36,
                alpha(TEXT_SECONDARY, appearance)
        );

        // Кнопка 3D-редактора
        int editorX = width - 150;
        int editorY = 20;

        drawButton(
                graphics,
                "editor3d",
                editorX,
                editorY,
                100,
                22,
                "3D-редактор",
                mouseX,
                mouseY,
                false,
                appearance,
                now
        );

        addClickArea(
                editorX,
                editorY,
                100,
                22,
                () -> minecraft.setScreen(
                        new WorldEdit3DScreen(this)
                )
        );

        // Кнопка закрытия
        int closeX = width - 43;
        int closeY = 20;

        drawButton(
                graphics,
                "close",
                closeX,
                closeY,
                22,
                22,
                "×",
                mouseX,
                mouseY,
                false,
                appearance,
                now
        );

        addClickArea(closeX, closeY, 22, 22, this::onClose);

        // Боковая панель
        int sidebarX = 20;
        int sidebarY = 72;
        int sidebarWidth = 136;

        graphics.drawString(
                font,
                "РАЗДЕЛЫ",
                sidebarX + 7,
                sidebarY - 13,
                alpha(TEXT_SECONDARY, appearance)
        );

        int navY = sidebarY;

        for (String page : PAGES.keySet()) {
            boolean active = selectedPage.equals(page);

            drawButton(
                    graphics,
                    "nav_" + page,
                    sidebarX,
                    navY,
                    sidebarWidth,
                    27,
                    page,
                    mouseX,
                    mouseY,
                    active,
                    appearance,
                    now
            );

            if (active) {
                graphics.fill(
                        sidebarX,
                        navY + 5,
                        sidebarX + 3,
                        navY + 22,
                        alpha(PURPLE, appearance)
                );
            }

            addClickArea(
                    sidebarX,
                    navY,
                    sidebarWidth,
                    27,
                    () -> {
                        if (!selectedPage.equals(page)) {
                            selectedPage = page;
                            pageChangedAt = System.currentTimeMillis();
                        }
                    }
            );

            navY += 32;
        }

        // Разделитель
        graphics.fill(
                166,
                68,
                167,
                height - 78,
                alpha(BORDER, appearance)
        );

        // Заголовок категории
        int contentX = 184;

        graphics.drawString(
                font,
                selectedPage,
                contentX,
                65,
                alpha(TEXT, appearance)
        );

        graphics.drawString(
                font,
                "Выберите действие",
                contentX,
                79,
                alpha(TEXT_SECONDARY, appearance)
        );

        // Карточки команд
        int contentWidth = width - contentX - 25;

        int columns = contentWidth >= 440 ? 2 : 1;
        int gap = 10;

        int cardWidth = (
                contentWidth - (columns - 1) * gap
        ) / columns;

        int cardHeight = 42;
        int cardGap = 9;

        List<Action> actions = PAGES.get(selectedPage);

        for (int i = 0; i < actions.size(); i++) {
            Action action = actions.get(i);

            int col = i % columns;
            int row = i / columns;

            int x = contentX + col * (cardWidth + gap);
            int y = 105 + row * (cardHeight + cardGap);

            float cardAlpha = appearance * pageAppearance;

            drawCard(
                    graphics,
                    "card_" + i,
                    x,
                    y,
                    cardWidth,
                    cardHeight,
                    action.label,
                    action.command,
                    mouseX,
                    mouseY,
                    cardAlpha,
                    now
            );

            addClickArea(
                    x,
                    y,
                    cardWidth,
                    cardHeight,
                    () -> WorldEditGuiRu.runWorldEdit(action.command)
            );
        }

        // Нижняя панель
        int footerY = height - 66;

        graphics.fill(
                180,
                footerY - 10,
                width - 20,
                footerY - 9,
                alpha(BORDER, appearance)
        );

        graphics.drawString(
                font,
                "СВОЯ КОМАНДА",
                184,
                footerY - 2,
                alpha(TEXT_SECONDARY, appearance)
        );

        int inputX = 184;
        int inputY = footerY + 13;
        int inputWidth = width - inputX - 135;
        int inputHeight = 27;

        drawInput(
                graphics,
                inputX,
                inputY,
                inputWidth,
                inputHeight,
                mouseX,
                mouseY,
                appearance,
                now
        );

        addClickArea(
                inputX,
                inputY,
                inputWidth,
                inputHeight,
                () -> commandFocused = true
        );

        int executeX = width - 125;

        drawButton(
                graphics,
                "execute",
                executeX,
                inputY,
                105,
                inputHeight,
                "Выполнить",
                mouseX,
                mouseY,
                true,
                appearance,
                now
        );

        addClickArea(
                executeX,
                inputY,
                105,
                inputHeight,
                this::executeCommand
        );

        graphics.drawString(
                font,
                "WorldEdit GUI RU",
                25,
                height - 24,
                alpha(TEXT_SECONDARY, appearance)
        );

        graphics.drawString(
                font,
                "G  /  ОТКРЫТЬ МЕНЮ",
                width - 150,
                height - 24,
                alpha(TEXT_SECONDARY, appearance)
        );
    }

    private void drawPanel(
            GuiGraphics graphics,
            int x,
            int y,
            int w,
            int h,
            int fill,
            int border,
            float opacity
    ) {
        graphics.fill(
                x,
                y,
                x + w,
                y + h,
                alpha(border, opacity)
        );

        graphics.fill(
                x + 1,
                y + 1,
                x + w - 1,
                y + h - 1,
                alpha(fill, opacity)
        );
    }

    private void drawButton(
            GuiGraphics graphics,
            String id,
            int x,
            int y,
            int w,
            int h,
            String label,
            int mouseX,
            int mouseY,
            boolean active,
            float opacity,
            long now
    ) {
        boolean hovered = inside(mouseX, mouseY, x, y, w, h);

        float hover = animateHover(id, hovered);

        int background = active
                ? PANEL_HOVER
                : PANEL_LIGHT;

        if (hover > 0) {
            background = active
                    ? blend(PANEL_HOVER, PURPLE_DARK, hover * 0.35f)
                    : blend(PANEL_LIGHT, PANEL_HOVER, hover);
        }

        graphics.fill(
                x,
                y,
                x + w,
                y + h,
                alpha(BORDER, opacity)
        );

        graphics.fill(
                x + 1,
                y + 1,
                x + w - 1,
                y + h - 1,
                alpha(background, opacity)
        );

        int textColor = active || hovered
                ? TEXT
                : TEXT_SECONDARY;

        graphics.drawString(
                font,
                label,
                x + 10,
                y + (h - 8) / 2,
                alpha(textColor, opacity)
        );

        if (active) {
            graphics.fill(
                    x + 1,
                    y + 1,
                    x + 3,
                    y + h - 1,
                    alpha(PURPLE, opacity)
            );
        }
    }

    private void drawCard(
            GuiGraphics graphics,
            String id,
            int x,
            int y,
            int w,
            int h,
            String label,
            String command,
            int mouseX,
            int mouseY,
            float opacity,
            long now
    ) {
        boolean hovered = inside(mouseX, mouseY, x, y, w, h);
        float hover = animateHover(id, hovered);

        int background = blend(
                PANEL_LIGHT,
                PANEL_HOVER,
                hover
        );

        graphics.fill(
                x,
                y,
                x + w,
                y + h,
                alpha(BORDER, opacity)
        );

        graphics.fill(
                x + 1,
                y + 1,
                x + w - 1,
                y + h - 1,
                alpha(background, opacity)
        );

        graphics.drawString(
                font,
                label,
                x + 12,
                y + 9,
                alpha(TEXT, opacity)
        );

        graphics.drawString(
                font,
                "//" + command,
                x + 12,
                y + 23,
                alpha(TEXT_SECONDARY, opacity)
        );

        graphics.drawString(
                font,
                "›",
                x + w - 17,
                y + 13,
                alpha(hover > 0.1f ? PURPLE : TEXT_SECONDARY, opacity)
        );
    }

    private void drawInput(
            GuiGraphics graphics,
            int x,
            int y,
            int w,
            int h,
            int mouseX,
            int mouseY,
            float opacity,
            long now
    ) {
        boolean hovered = inside(mouseX, mouseY, x, y, w, h);

        int background = commandFocused
                ? PANEL_HOVER
                : PANEL_LIGHT;

        if (hovered && !commandFocused) {
            background = PANEL_HOVER;
        }

        graphics.fill(
                x,
                y,
                x + w,
                y + h,
                alpha(commandFocused ? PURPLE_DARK : BORDER, opacity)
        );

        graphics.fill(
                x + 1,
                y + 1,
                x + w - 1,
                y + h - 1,
                alpha(background, opacity)
        );

        if (commandText.isEmpty()) {
            graphics.drawString(
                    font,
                    "Например: set stone",
                    x + 9,
                    y + 9,
                    alpha(TEXT_SECONDARY, opacity)
            );
        } else {
            graphics.drawString(
                    font,
                    commandText,
                    x + 9,
                    y + 9,
                    alpha(TEXT, opacity)
            );
        }

        // Мигающий курсор
        if (commandFocused && (now / 500) % 2 == 0) {
            String beforeCursor = commandText.substring(
                    0,
                    Math.min(cursorPosition, commandText.length())
            );

            int cursorX = x + 9 + font.width(beforeCursor);

            graphics.fill(
                    cursorX,
                    y + 7,
                    cursorX + 1,
                    y + 20,
                    alpha(TEXT, opacity)
            );
        }
    }

    private float animateHover(String id, boolean hovered) {
        float current = hoverAnimations.getOrDefault(id, 0.0f);
        float target = hovered ? 1.0f : 0.0f;

        float speed = 0.24f;

        current += (target - current) * speed;

        if (Math.abs(target - current) < 0.01f) {
            current = target;
        }

        hoverAnimations.put(id, current);

        return current;
    }

    private int alpha(int color, float opacity) {
        int a = (int) (
                Math.max(0, Math.min(1, opacity)) * 255
        );

        return (a << 24) | (color & 0x00FFFFFF);
    }

    private int blend(int first, int second, float amount) {
        amount = Math.max(0, Math.min(1, amount));

        int r1 = (first >> 16) & 255;
        int g1 = (first >> 8) & 255;
        int b1 = first & 255;

        int r2 = (second >> 16) & 255;
        int g2 = (second >> 8) & 255;
        int b2 = second & 255;

        int r = (int) (r1 + (r2 - r1) * amount);
        int g = (int) (g1 + (g2 - g1) * amount);
        int b = (int) (b1 + (b2 - b1) * amount);

        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private boolean inside(
            double mouseX,
            double mouseY,
            int x,
            int y,
            int w,
            int h
    ) {
        return mouseX >= x
                && mouseX <= x + w
                && mouseY >= y
                && mouseY <= y + h;
    }

    private void addClickArea(
            int x,
            int y,
            int w,
            int h,
            Runnable action
    ) {
        clickAreas.add(
                new ClickArea(x, y, w, h, action)
        );
    }

    private void executeCommand() {
        String command = commandText.trim();

        if (!command.isEmpty()) {
            WorldEditGuiRu.runWorldEdit(command);

            commandText = "";
            cursorPosition = 0;
            commandFocused = false;
        }
    }

    // Minecraft 1.21.11: обработка клика мышью
    @Override
    public boolean mouseClicked(
            MouseButtonEvent event,
            boolean doubled
    ) {
        if (event.button() != GLFW.GLFW_MOUSE_BUTTON_1) {
            return super.mouseClicked(event, doubled);
        }

        double mouseX = event.x();
        double mouseY = event.y();

        for (ClickArea area : clickAreas) {
            if (inside(
                    mouseX,
                    mouseY,
                    area.x,
                    area.y,
                    area.width,
                    area.height
            )) {
                area.action.run();
                return true;
            }
        }

        commandFocused = false;

        return super.mouseClicked(event, doubled);
    }

    // Minecraft 1.21.11: обработка клавиш
    @Override
    public boolean keyPressed(KeyEvent event) {
        int keyCode = event.key();

        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            onClose();
            return true;
        }

        if (!commandFocused) {
            return super.keyPressed(event);
        }

        if (keyCode == GLFW.GLFW_KEY_ENTER
                || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
            executeCommand();
            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
            if (cursorPosition > 0) {
                commandText =
                        commandText.substring(0, cursorPosition - 1)
                        + commandText.substring(cursorPosition);

                cursorPosition--;
            }

            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_DELETE) {
            if (cursorPosition < commandText.length()) {
                commandText =
                        commandText.substring(0, cursorPosition)
                        + commandText.substring(cursorPosition + 1);
            }

            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_LEFT) {
            cursorPosition = Math.max(0, cursorPosition - 1);
            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_RIGHT) {
            cursorPosition = Math.min(
                    commandText.length(),
                    cursorPosition + 1
            );

            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_HOME) {
            cursorPosition = 0;
            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_END) {
            cursorPosition = commandText.length();
            return true;
        }

        return super.keyPressed(event);
    }

    // Minecraft 1.21.11: ввод символов
    @Override
    public boolean charTyped(CharacterEvent event) {
        if (!commandFocused) {
            return super.charTyped(event);
        }

        int codePoint = event.codepoint();

        if (!Character.isISOControl(codePoint)
                && commandText.length() < 256) {

            String character = new String(
                    Character.toChars(codePoint)
            );

            commandText =
                    commandText.substring(0, cursorPosition)
                    + character
                    + commandText.substring(cursorPosition);

            cursorPosition += character.length();

            return true;
        }

        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private record Action(
            String label,
            String command
    ) {}

    private record ClickArea(
            int x,
            int y,
            int width,
            int height,
            Runnable action
    ) {}
}
