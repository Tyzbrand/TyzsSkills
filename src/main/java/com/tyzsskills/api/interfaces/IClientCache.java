package com.tyzsskills.api.interfaces;

import com.tyzsskills.api.model.Context;
import org.jetbrains.annotations.NotNull;

public interface IClientCache {
    int getVersion();
    boolean isReady();
    @NotNull Context.Player getPlayerContext();

    @NotNull IMetadataCache metadata();
    @NotNull ISkillCache skills();
    @NotNull ISpellCache spells();
}
