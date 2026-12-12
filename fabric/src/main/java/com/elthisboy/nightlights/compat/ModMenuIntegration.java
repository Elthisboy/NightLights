package com.elthisboy.nightlights.compat;

import com.elthisboy.nightlights.client.ConfigScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/** Mod Menu (opcional) abre la pantalla de ajustes del mod. Sin Mod Menu no se carga. */
public class ModMenuIntegration implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return ConfigScreen::new;
    }
}
