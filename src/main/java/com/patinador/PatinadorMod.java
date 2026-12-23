package com.patinador;

import net.fabricmc.api.ModInitializer;

public class PatinadorMod implements ModInitializer {
    public static final String ID = "aldeaopatinador";

    @Override
    public void onInitialize() {
        Config.load();
        SkaterData.init();
    }
}
