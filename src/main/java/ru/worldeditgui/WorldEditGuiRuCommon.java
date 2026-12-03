
package ru.worldeditgui;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WorldEditGuiRuCommon implements ModInitializer {

    public static final String MOD_ID = "worldedit_gui_ru";

    public static final Logger LOGGER =
            LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("WorldEdit GUI RU: common initializer loaded");
    }
}
