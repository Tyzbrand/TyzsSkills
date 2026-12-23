package com.tyzsskills.api.records;

import com.tyzsskills.api.Enums;

import java.util.HashSet;
import java.util.Set;

public record SettingMeta(String key, Enums.SettingGroup group, String displayName, String description, Set<Enums.SettingTag> tags) {
    public SettingMeta(String key, Enums.SettingGroup group) {
        this(key, group,
                String.format("settings.tyzs_skills.%s.%s.displayName", group.category().name().toLowerCase(), key),
                String.format("settings.tyzs_skills.%s.%s.description", group.category().name().toLowerCase(), key),
                new HashSet<>()
        );
    }

    public SettingMeta copy(){
        return new SettingMeta(key(), group(), displayName(), description(), new HashSet<>(tags()));
    }
}
