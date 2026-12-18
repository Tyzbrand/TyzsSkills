package com.tyzsskills.impl.server.registries;

import com.tyzsskills.api.records.SkillTag;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class TagRegistry {
    private static final Map<String, SkillTag> TAGS = new HashMap<>();

    //FIXED TAGS
    public static final SkillTag CONSUMABLE =
            builder("consumable", "stag.tyzs_skills.consumable", 0xFF193986);

    public static final SkillTag ATTRIBUTE =
            builder("attribute", "stag.tyzs_skills.attribute", 0xFF7F2F74);

    public static final SkillTag SNEAK_PREVENTION =
            builder("sneak_prevention", "stag.tyzs_skills.sneak_prevention", 0xFF7F4732);



    //DYNAMIC TAGS
    public static final SkillTag ACTIVE =
            builder("active", "stag.tyzs_skills.active", 0xFF367536);

    public static final SkillTag INACTIVE =
            builder("inactive", "stag.tyzs_skills.inactive", 0xFF753636);

    public static final SkillTag PERMANENT =
            builder("permanent", "stag.tyzs_skills.permanent", 0xFF0C2952);

    public static final SkillTag ASSIGNED =
            builder("assigned", "stag.tyzs_skills.assigned", 0xFF367536);

    public static final SkillTag UNASSIGNED =
            builder("unassigned", "stag.tyzs_skills.unassigned", 0xFF753636);

    public static final SkillTag LOCKED =
            builder("locked", "stag.tyzs_skills.locked", 0xFF757575);


    public static @Nullable SkillTag getTag(@NotNull String tagId){return TAGS.get(tagId);}

    private static SkillTag builder(String id, String displayName, int color){
        var sTag = new SkillTag(id, displayName, color);
        TAGS.put(id, sTag);
        return sTag;
    }
}
