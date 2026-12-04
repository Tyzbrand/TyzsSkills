package com.tyzsskills.impl.client.wrappers;

import com.tyzsskills.api.interfaces.ISkill;
import com.tyzsskills.api.interfaces.ISkillCache;
import com.tyzsskills.api.model.Context;
import com.tyzsskills.impl.client.cache.ClientCache;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnmodifiableView;

import java.util.Map;

public class SkillCacheWrapper implements ISkillCache {
    @Override
    public int getSkillLevel(@NotNull String skillId) {
        return ClientCache.get().SKILLS.getSkillLevel(skillId);
    }

    @Override
    public @NotNull @UnmodifiableView Map<String, Integer> getOwnedSkills() {
        return ClientCache.get().SKILLS.getOwnedSkills();
    }

    @Override
    public boolean isSkillBookMarked(@NotNull String skillId) {
        return ClientCache.get().SKILLS.isSkillBookMarked(skillId);
    }

    @Override
    public boolean isSkillDeactivated(@NotNull String skillId) {
        return ClientCache.get().SKILLS.isSkillDeactivated(skillId);
    }

    @Override
    public @Nullable ISkill getSkill(@NotNull String skillId) {
        return ClientCache.get().SKILLS.getSkill(skillId);
    }

    @Override
    public @NotNull @UnmodifiableView Map<String, ISkill> getAllSkills() {
        return ClientCache.get().SKILLS.getAllSkills();
    }

    @Override
    public @NotNull Context.Skill getSkillContext(String skillId) {
        return ClientCache.get().SKILLS.getSkillContext(skillId);
    }
}
