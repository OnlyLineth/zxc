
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

    private static final Map<String, List<Action>> PAGES = new LinkedHashMap<>();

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
        int top = 38;
        int navWidth = 116;
        int gap = 4;
        int navHeight = 20;
        int i = 0;

        for (String page : PAGES.keySet()) {
            int y = top + i * (navHeight + gap);

            addRenderableWidget(Button.builder(
                    Component.literal(page),
                    b -> {
                        selectedPage = page;
                        rebuildWidgets();
                    }
            ).bounds(left, y, navWidth, navHeight).build());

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
            int y = 44 + line * 27;

            addRenderableWidget(Button.builder(
                    Component.literal(action.label),
                    b -> WorldEditGuiRu.runWorldEdit(action.command)
            ).bounds(x, y, buttonWidth, 22).build());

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

        commandBox.setHint(Component.literal("Например: set stone"));
        addRenderableWidget(commandBox);

        addRenderableWidget(Button.builder(
                Component.literal("Выполнить"),
                b -> {
                    String command = commandBox.getValue().trim();

                    if (!command.isEmpty()) {
                        WorldEditGuiRu.runWorldEdit(command);
                        commandBox.setValue("");
                    }
                }
        ).bounds(this.width - 120, this.height - 42, 104, 20).build());

        addRenderableWidget(Button.builder(
                Component.literal("Закрыть"),
                b -> onClose()
        ).bounds(this.width - 92, 12, 76, 20).build());
    }

    // Отключаем стандартное размытие Minecraft.
    // Это предотвращает ошибку "Can only blur once per frame".
    @Override
    public void renderBackground(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        // Пустой метод: собственный фон рисуется в render().
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        // Основной графитовый фон.
        graphics.fill(0, 0, width, height, 0xFF17191E);

        // Верхняя панель.
        graphics.fill(0, 0, width, 35, 0xFF22242B);

        // Тонкая фиолетовая линия.
        graphics.fill(0, 34, width, 35, 0xFF9674C8);

        // Левая панель категорий.
        graphics.fill(8, 38, 134, height - 50, 0xFF22242B);

        // Основная область.
        graphics.fill(138, 38, width - 8, height - 50, 0xFF1D2026);

        // Нижняя панель команд.
        graphics.fill(8, height - 48, width - 8, height - 8, 0xFF252831);

        // Заголовок.
        graphics.drawString(
                font,
                "WorldEdit GUI RU",
                14,
                13,
                0xFFE6E6EB
        );

        // Небольшой фиолетовый индикатор.
        graphics.fill(14, 29, 48, 31, 0xFF9674C8);

        // Заголовки разделов.
        graphics.drawString(
                font,
                "Категории",
                14,
                22,
                0xFFAAAEB8
        );

        graphics.drawString(
                font,
                selectedPage,
                148,
                27,
                0xFFE6E6EB
        );

        graphics.drawString(
                font,
                "Команда //",
                142,
                height - 56,
                0xFFAAAEB8
        );

        // Отрисовка виджетов.
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private record Action(String label, String command) {
    }
}
