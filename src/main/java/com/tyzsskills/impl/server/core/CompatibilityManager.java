package com.tyzsskills.impl.server.core;

import com.tyzsskills.impl.server.Level.LevelManager;
import com.tyzsskills.impl.server.attachments.PlayerData;
import com.tyzsskills.impl.server.skills.SkillManager;
import com.tyzsskills.impl.server.sp.SpManager;
import com.tyzsskills.impl.server.xp.XpManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public class CompatibilityManager {

    private static PlayerData getData(ServerPlayer player) {return player.getData(PlayerData.DATA);}


    //MIGRATION V1 DELETED
    //Migration V2 from persistent data -> attachment
    private static final String MIGRATION_TAG_V2 = "tyzs_migrated_v2";
    public static void processMigrationV2(ServerPlayer player){
        var data = getData(player);
        boolean didMigrate = data.hasMigrated(MIGRATION_TAG_V2);

        var oldData = player.getPersistentData();
        if(!didMigrate){
            if(oldData.contains("SKILL_LEVEL")) LevelManager.setLevel(player, oldData.getIntOr("SKILL_LEVEL", 0));

            if(oldData.contains("SKILL_POINT")) SpManager.setSp(player, oldData.getIntOr("SKILL_POINT", 0));

            if(oldData.contains("SKILL_XP")) XpManager.setXp(player, oldData.getFloatOr("SKILL_XP", 0f), false);


            for (var skill : SkillManager.getServerSkills()){
                var id = skill.getId().toLowerCase();
                var lvlKey = id + "_lvl";
                var bkKey = id + "_bookmark";

                if(oldData.contains(lvlKey)) SkillManager.setSkillLevel(player, skill, oldData.getIntOr(lvlKey, 0));

                if(oldData.contains(bkKey)) SkillManager.bookmarkSkill(player, skill);
            }
        }
        data.putTag(MIGRATION_TAG_V2);
    }

    //MIGRATION V3 DELETED
    //MIGRATION V4 (7.0.0)
    private static final String MIGRATION_TAG_V4 = "tyzs_migrated_v4";
    public static void processMigrationV4(ServerPlayer player){
        var data = player.getData(PlayerData.DATA);

        var currentAdrenalineLvl = data.getSkillLevel("adrenaline");
        if(currentAdrenalineLvl <= 0) {
            data.putTag(MIGRATION_TAG_V4);
            return;
        }

        var spToRefund = 0;
        var pricesSave = new int[]{2, 4, 6};
        for(int i = 0; i < currentAdrenalineLvl; i++){
            spToRefund += pricesSave[i];
        }

        if(spToRefund > 0){
            data.setSkillLevel("adrenaline", 0);
            SpManager.tryAddSp(player, spToRefund);
            player.sendSystemMessage(Component.literal("§e[Tyzs Skills] §rAdrenaline skill removed, SP refunded: §6+" + spToRefund + " SP"));
        }
        data.putTag(MIGRATION_TAG_V4);
    }

}
