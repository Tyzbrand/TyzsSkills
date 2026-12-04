package com.tyzsskills.impl.client.wrappers;

import com.tyzsskills.api.interfaces.IClientCache;
import com.tyzsskills.api.interfaces.IMetadataCache;
import com.tyzsskills.api.interfaces.ISkillCache;
import com.tyzsskills.api.interfaces.ISpellCache;
import com.tyzsskills.api.model.Context;
import com.tyzsskills.impl.client.cache.ClientCache;
import org.jetbrains.annotations.NotNull;

public class ClientCacheWrapper implements IClientCache {
    private final IMetadataCache metadataCache = new MetadataCacheWrapper();
    private final ISkillCache skillCache = new SkillCacheWrapper();
    private final ISpellCache spellCache = new SpellCacheWrapper();


    @Override
    public int getVersion() {
        return ClientCache.get().getVersion();
    }

    @Override
    public boolean isReady() {
        return ClientCache.isReady();
    }

    @Override
    public @NotNull Context.Player getPlayerContext() {
        return ClientCache.get().getPlayerContext();
    }

    @Override
    public @NotNull IMetadataCache metadata() {
        return metadataCache;
    }

    @Override
    public @NotNull ISkillCache skills() {
        return skillCache;
    }

    @Override
    public @NotNull ISpellCache spells() {
        return spellCache;
    }
}
