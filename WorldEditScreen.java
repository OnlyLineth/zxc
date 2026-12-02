
package ru.worldeditgui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class WorldEditScreen extends Screen {

    private static final int BACKGROUND = 0xFF17191E;
    private static final int PANEL = 0xFF20232A;
    private static final int PANEL_INNER = 0xFF252831;
    private static final int BORDER = 0xFF343842;
    private static final int ACCENT = 0xFF9674C8;
    private static final int TEXT = 0xFFF0F0F4;
    private static final int MUTED = 0xFFA5A8B2;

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
    private EditBox commandBox;

    public WorldEditScreen() {
        super(Component.literal("WorldEdit GUI RU"));
    }

    @Override
    protected void init() {
        int left = 14;
        int top = 58;
        int navWidth = 116;
        int gap = 4;
        int navHeight = 22;

        int i = 0;

        for (String page : PAGES.keySet()) {
            int y = top + i * (navHeight + gap);

            addRenderableWidget(
                    Button.builder(Component.literal(page), button -> {
                        selectedPage = page;
                        rebuildWidgets();
                    }).bounds(left, y, navWidth, navHeight).build()
            );

            i++;
        }

        int contentX = 142;
        int contentWidth = Math.max(130, this.width - contentX - 18);

        int columns = contentWidth >= 500 ? 2 : 1;
        int buttonWidth = (contentWidth - (columns - 1) * 8) / columns;

        int row = 0;

        for (Action action : PAGES.get(selectedPage)) {
            int col = row % columns;
            int line = row / columns;

            int x = contentX + col * (buttonWidth + 8);
            int y = 76 + line * 29;

            addRenderableWidget(
                    Button.builder(Component.literal(action.label), button ->
                            WorldEditGuiRu.runWorldEdit(action.command)
                    ).bounds(x, y, buttonWidth, 23).build()
            );

            row++;
        }

        commandBox = new EditBox(
                font,
                142,
                this.height - 42,
                Math.max(150, this.width - 270),
                20,
                Component.literal("Команда")
        );

        commandBox.setHint(
                Component.literal("Например: set stone")
        );

        addRenderableWidget(commandBox);

        addRenderableWidget(
                Button.builder(Component.literal("Выполнить"), button -> {
                    String command = commandBox.getValue().trim();

                    if (!command.isEmpty()) {
                        WorldEditGuiRu.runWorldEdit(command);
                        commandBox.setValue("");
                    }
                }).bounds(this.width - 120, this.height - 42, 104, 20).build()
        );

        addRenderableWidget(
                Button.builder(Component.literal("Закрыть"), button ->
                        onClose()
                ).bounds(this.width - 92, 12, 76, 20).build()
        );
    }

    /*
     * Собственный фон без размытия.
     * Screen.render() вызовет этот метод самостоятельно.
     */
    @Override
    protected void renderBackground(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        graphics.fill(0, 0, this.width, this.height, BACKGROUND);

        // Основная панель
        graphics.fill(
                6, 6,
                this.width - 6, this.height - 6,
                PANEL
        );

        // Боковая панель категорий
        graphics.fill(
                10, 48,
                134, this.height - 52,
                PANEL_INNER
        );

        // Правая рабочая область
        graphics.fill(
                138, 48,
                this.width - 10, this.height - 52,
                PANEL_INNER
        );

        // Нижняя область команд
        graphics.fill(
                138, this.height - 50,
                this.width - 10, this.height - 10,
                PANEL
        );

        // Фиолетовый декоративный акцент
        graphics.fill(
                10, 6,
                this.width - 10, 8,
                ACCENT
        );

        // Разделители
        graphics.fill(
                134, 48,
                135, this.height - 52,
                BORDER
        );

        graphics.fill(
                138, this.height - 50,
                this.width - 10, this.height - 49,
                BORDER
        );
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        // Важно: не вызываем renderBackground() вручную!
        // super.render() выполнит отрисовку фона один раз.
        super.render(graphics, mouseX, mouseY, delta);

        graphics.drawCenteredString(
                font,
                Component.literal("WORLD EDIT GUI"),
                this.width / 2,
                19,
                TEXT
        );

        graphics.drawString(
                font,
                Component.literal("КАТЕГОРИИ"),
                16,
                35,
                MUTED
        );

        graphics.drawString(
                font,
                Component.literal(selectedPage),
                144,
                55,
                ACCENT
        );

        graphics.drawString(
                font,
                Component.literal("КОМАНДА //"),
                142,
                this.height - 56,
                MUTED
        );
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private record Action(String label, String command) {
    }
}
