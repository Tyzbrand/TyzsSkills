package com.tyzsskills.impl.client.wrappers;

import com.tyzsskills.api.interfaces.IMetadataCache;
import com.tyzsskills.api.records.LevelData;
import com.tyzsskills.impl.client.cache.ClientCache;
import org.jetbrains.annotations.NotNull;

public class MetadataCacheWrapper implements IMetadataCache {
    @Override
    public int getSp() {
        return ClientCache.get().METADATA.getSp();
    }

    @Override
    public int getLevel() {
        return ClientCache.get().METADATA.getLevel();
    }

    @Override
    public float getXp() {
        return ClientCache.get().METADATA.getXp();
    }

    @Override
    public @NotNull LevelData getLevelData() {
        return ClientCache.get().METADATA.getLevelData();
    }

    @Override
    public int getSpQuota() {
        return ClientCache.get().METADATA.getSpQuota();
    }

    @Override
    public float getXpQuota() {
        return ClientCache.get().METADATA.getXpQuota();
    }
}
