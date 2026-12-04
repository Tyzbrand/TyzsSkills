package com.tyzsskills.api.interfaces;

import com.tyzsskills.api.model.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnmodifiableView;

import java.util.Map;

public interface ISkillCache {
    int getSkillLevel(@NotNull String skillId);
    @NotNull @UnmodifiableView Map<String, Integer> getOwnedSkills();

    boolean isSkillBookMarked(@NotNull String skillId);

    boolean isSkillDeactivated(@NotNull String skillId);

    @Nullable ISkill getSkill(@NotNull String skillId);
    @NotNull @UnmodifiableView Map<String, ISkill> getAllSkills();


    @NotNull Context.Skill getSkillContext(String skillId);
}
