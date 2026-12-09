package com.greenshiftmc.facehud.compat;

import com.greenshiftmc.facehud.FaceHudConfigScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public final class FaceHudModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return FaceHudConfigScreen::new;
    }
}