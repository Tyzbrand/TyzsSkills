package com.tyzsskills.api.interfaces;

import com.tyzsskills.api.records.LevelData;
import org.jetbrains.annotations.NotNull;

public interface IMetadataCache {
    int getSp();
    int getLevel();
    float getXp();

    @NotNull LevelData getLevelData();

    default int spReward(){return getLevelData().reward();}
    default float xpGoal(){return getLevelData().goal();}

    int getSpQuota();
    float getXpQuota();
}
