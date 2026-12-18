package com.tyzsskills.impl.server.skills;

import com.tyzsskills.api.model.SkillConfiguration;
import com.tyzsskills.api.records.Modifier;
import com.tyzsskills.api.records.SkillPrefab;
import com.tyzsskills.api.records.ValueSet;
import com.tyzsskills.impl.server.effects.skillEffects.*;
import com.tyzsskills.impl.server.registries.TagRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class SkillPresets {

    public static List<SkillPrefab> getDefaultSkills(){
        List<SkillPrefab> finalList = new ArrayList<>();

        finalList.addAll(getAbilitySkills());
        finalList.addAll(getFightSkills());
        finalList.addAll(getMiscSkills());

        return finalList;
    }

    private static List<SkillPrefab> getAbilitySkills(){
        List<SkillPrefab> finalList = new ArrayList<>();
        var category = "abilities";

        finalList.add(SkillPrefab.generic("health_boost", category, List.of(4, 5, 6, 8, 10, 12, 15, 17, 20, 23))
                        .addModifier(new Modifier("minecraft:generic.max_health",
                                AttributeModifier.Operation.ADD_VALUE,
                                List.of(2.0f, 4.0f, 6.0f, 8.0f, 10.0f, 12.0f, 14.0f, 16.0f, 18.0f, 20.0f),
                                "skill.tyzs_skills.unit.half_hearts"))
                .build());

        finalList.add(SkillPrefab.generic("oxygen_boost", category, List.of(2, 3, 5, 8))
                .addModifier(new Modifier("minecraft:generic.oxygen_bonus",
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE,
                        List.of(25f, 50f, 75f, 100f),
                        "skill.tyzs_skills.unit.percentage"))
                .build());

        finalList.add(SkillPrefab.generic("block_reach", category, List.of(8, 14, 23, 34))
                .addModifier(new Modifier("minecraft:player.block_interaction_range",
                        AttributeModifier.Operation.ADD_VALUE,
                        List.of(1f, 2f, 3f, 4f),
                        "skill.tyzs_skills.unit.blocks"))
                .build());

        finalList.add(SkillPrefab.generic("attack_damage", category, List.of(7, 12, 20))
                .addModifier(new Modifier("minecraft:generic.attack_damage",
                        AttributeModifier.Operation.ADD_VALUE,
                        List.of(1f, 2f, 3f),
                        "skill.tyzs_skills.unit.damage"))
                .build());

        finalList.add(SkillPrefab.generic("sneak_speed", category, List.of(5, 6, 8, 10, 13))
                .addModifier(new Modifier("minecraft:player.sneaking_speed",
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE,
                        List.of(20f, 40f, 60f, 80f, 100f),
                        "skill.tyzs_skills.unit.percentage"))
                .build());

        finalList.add(SkillPrefab.generic("speed_boost", category, List.of(7, 9, 12, 16, 20))
                .addModifier(new Modifier("minecraft:generic.movement_speed",
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE,
                        List.of(15f, 30f, 45f, 60f, 75f),
                        "skill.tyzs_skills.unit.percentage"))
                .build());


        finalList.add(SkillPrefab.generic("step_height", category, List.of(5, 8, 13))
                .addModifier(new Modifier("minecraft:generic.step_height",
                        AttributeModifier.Operation.ADD_VALUE,
                        List.of(0.5f, 1f, 1.5f),
                        "skill.tyzs_skills.unit.blocks"))
                .build());

        finalList.add(SkillPrefab.generic("swim_speed", category, List.of(3, 4, 6, 8, 10))
                .addModifier(new Modifier("neoforge:swim_speed",
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE,
                        List.of(15f, 30f, 45f, 60f, 75f),
                        "skill.tyzs_skills.unit.percentage"))
                .build());

        finalList.add(SkillPrefab.generic("excavation", category, List.of(3, 3, 4, 4, 4, 5, 5, 6, 7, 7, 8, 9, 9, 10, 11))
                .addModifier(new Modifier("minecraft:player.block_break_speed",
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE,
                        List.of(10f, 20f, 30f, 40f, 50f, 60f, 70f, 80f, 90f, 100f, 110f, 120f, 130f, 140f, 150f),
                        "skill.tyzs_skills.unit.percentage"))
                .build());

        finalList.add(SkillPrefab.generic("overload", category, List.of(8, 17))
                .addModifier(new Modifier("tyzs_skills:extra_spell_slots", AttributeModifier.Operation.ADD_VALUE, List.of(1f, 2f), "skill.tyzs_skills.unit.spell_slot"))
                .build());

        finalList.add(SkillPrefab.generic("mountaineer", category, List.of(3, 3, 4, 5, 6, 8, 9))
                .addModifier(new Modifier("tyzs_skills:climb_speed",
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE,
                        List.of(25f, 50f, 75f, 100f, 125f, 150f, 175f),
                        "skill.tyzs_skills.unit.percentage"))
                .build());

        return finalList;
    }

    private static List<SkillPrefab> getFightSkills(){
        List<SkillPrefab> finalList = new ArrayList<>();
        var category = "combat";

        finalList.add(SkillPrefab.immutable("venomous_attack", category, List.of(3, 4, 6, 8, 10))
                .addCustomValue("success_probability", new ValueSet(List.of(3f, 8f, 14f, 25f, 40f), "skill.tyzs_skills.unit.percentage"))
                .withBehavior(new VenomousStrikeEffect())
                .withConfig(new SkillConfiguration().withParameters(makeTag(tag -> {tag.put("entity_blacklist", new ListTag());})))
                .build());

        finalList.add(SkillPrefab.immutable("critical_hit", category, List.of(5, 6, 8, 10, 13))
                .addCustomValue("success_probability", new ValueSet(List.of(5f, 10f, 15f, 20f, 25f), "skill.tyzs_skills.unit.percentage"))
                .withBehavior(new WeakPointEffect())
                .withConfig(new SkillConfiguration().withParameters(makeTag(tag -> {tag.put("entity_blacklist", new ListTag());})))
                .build());

        finalList.add(SkillPrefab.immutable("damage_deal", category, List.of(6, 7, 10, 13, 16))
                .addCustomValue("success_probability", new ValueSet(List.of(3f, 7f, 11f, 15f, 20f), "skill.tyzs_skills.unit.percentage"))
                .withBehavior(new DeflectionEffect())
                .withConfig(new SkillConfiguration().withParameters(makeTag(tag -> {tag.put("entity_blacklist", new ListTag());})))
                .build());

        finalList.add(SkillPrefab.immutable("bloodlust", category, List.of(6, 9, 14, 20))
                .addCustomValue("health_percentage", new ValueSet(List.of(3f, 7f, 11f, 15f), "skill.tyzs_skills.unit.percentage"))
                .withBehavior(new BloodlustEffect())
                .withConfig(new SkillConfiguration().withParameters(makeTag(tag -> {tag.put("entity_blacklist", new ListTag());})))
                .build());

        finalList.add(SkillPrefab.immutable("resistance", category, List.of(8, 10, 12, 16, 20, 24))
                .addCustomValue("damage_resistance", new ValueSet(List.of(7f, 15f, 20f, 30f, 35f, 45f), "skill.tyzs_skills.unit.percentage"))
                .withBehavior(new GritEffect())
                .build());

        finalList.add(SkillPrefab.immutable("backstab", category, List.of(3, 4, 6, 8, 11))
                .addCustomValue("damage_buff", new ValueSet(List.of(5f, 10f, 15f, 20f, 25f), "skill.tyzs_skills.unit.percentage"))
                .withBehavior(new BackstabEffect())
                .withConfig(new SkillConfiguration().withParameters(makeTag(tag -> {tag.put("entity_blacklist", new ListTag());})))
                .build());

        finalList.add(SkillPrefab.immutable("rage", category, List.of(4, 5, 7, 10, 13))
                .addCustomValue("damage_buff", new ValueSet(List.of(10f, 20f, 30f, 40f, 50f), "skill.tyzs_skills.unit.percentage_damage"))
                .addCustomValue("health_threshold", new ValueSet(List.of(10f, 10f, 20f, 20f, 30f), "skill.tyzs_skills.unit.percentage"))
                .withBehavior(new BerserkerEffect())
                .build());

        finalList.add(SkillPrefab.immutable("resilience", category, List.of(2, 2, 2, 3, 3, 4, 4, 4, 5))
                .addCustomValue("effect_time_reduction", new ValueSet(List.of(15f, 25f, 35f, 45f, 55f, 65f, 75f, 85f, 95f), "skill.tyzs_skills.unit.percentage"))
                .withBehavior(new ResilienceEffect())
                .build());

        finalList.add(SkillPrefab.immutable("jinxed", category, List.of(2, 4, 6))
                .addCustomValue("success_probability", new ValueSet(List.of(3f, 5f, 7f), "skill.tyzs_skills.unit.percentage"))
                .withBehavior(new JinxEffect())
                .build());

        finalList.add(SkillPrefab.immutable("true_strike", category, List.of(10, 18, 32))
                .addCustomValue("success_probability", new ValueSet(List.of(3f, 6f, 9f), "skill.tyzs_skills.unit.percentage"))
                .withBehavior(new TrueStrikeEffect())
                .withConfig(new SkillConfiguration().withParameters(makeTag(tag -> {tag.put("entity_blacklist", new ListTag());})))
                .build());

        finalList.add(SkillPrefab.immutable("sunder_armor", category, List.of(8, 10, 13, 17, 22))
                .addCustomValue("success_probability", new ValueSet(List.of( 3f, 6f, 9f, 12f, 15f), "skill.tyzs_skills.unit.percentage"))
                .addCustomValue("damage_percentage", new ValueSet(List.of(20f, 40f, 60f, 80f, 100f), "skill.tyzs_skills.unit.percentage_damage"))
                .withBehavior(new SunderArmorEffect())
                .build());

        finalList.add(SkillPrefab.immutable("stealth", category, List.of(6, 7, 10, 13, 16))
                .addCustomValue("range_reduction", new ValueSet(List.of(10f, 20f, 30f, 40f, 50f), "skill.tyzs_skills.unit.percentage"))
                .withBehavior(new LowProfileEffect())
                .build());

        return finalList;
    }

    private static List<SkillPrefab> getMiscSkills(){
        List<SkillPrefab> finalList = new ArrayList<>();
        var category = "misc";

        finalList.add(SkillPrefab.generic("swift_learn", category, List.of(13, 16, 21, 27))
                .addModifier(new Modifier("tyzs_skills:skill_xp_multiplier",
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE,
                        List.of(15f, 30f, 45f, 60f),
                        "skill.tyzs_skills.unit.percentage"))
                .build());

        finalList.add(SkillPrefab.immutable("nutrition", category, List.of(5, 6, 8, 10, 13))
                .addCustomValue("nutrition_bonus", new ValueSet(List.of(5f, 10f, 15f, 20f, 25f), "skill.tyzs_skills.unit.percentage"))
                .withBehavior(new GourmetEffect())
                .withConfig(new SkillConfiguration().withParameters(makeTag(tag -> {tag.put("food_blacklist", new ListTag());})))
                .build());

        finalList.add(SkillPrefab.immutable("experience_boost", category, List.of(8, 10, 14, 18, 23))
                .addCustomValue("bonus_percentage", new ValueSet(List.of(20f, 40f, 60f, 80f, 100f), "skill.tyzs_skills.unit.percentage"))
                .withBehavior(new WisdomEffect())
                .build());


        finalList.add(SkillPrefab.immutable("magnet", category, List.of(9, 13, 20, 29))
                .addCustomValue("block_radius", new ValueSet(List.of(3f, 5f, 7f, 10f), "skill.tyzs_skills.unit.block_radius"))
                .withBehavior(new LodestoneEffect())
                .withConfig(new SkillConfiguration()
                        .withTags(List.of(TagRegistry.SNEAK_PREVENTION))
                        .withParameters(makeTag(tag -> {tag.put("item_blacklist", new ListTag());})))
                .build());

        finalList.add(SkillPrefab.immutable("spare_parts", category, List.of(7, 9, 13, 18, 23))
                .addCustomValue("refund_chance", new ValueSet(List.of(4f, 8f, 12f, 16f, 20f), "skill.tyzs_skills.unit.percentage"))
                .addCustomValue("max_materials", new ValueSet(List.of(1f, 1f, 2f, 2f, 3f), "skill.tyzs_skills.unit.item"))
                .withBehavior(new SparePartsEffect())
                .withConfig(new SkillConfiguration().withParameters(makeTag(tag -> {
                    tag.put("product_blacklist", new ListTag());
                    tag.put("ingredient_blacklist", new ListTag());})))
                .build());

        finalList.add(SkillPrefab.immutable("twist_of_fate", category, List.of(6, 8, 11, 15, 20))
                .addCustomValue("loot_multiplier", new ValueSet(List.of(10f, 20f, 30f, 40f, 50f), "skill.tyzs_skills.unit.percentage"))
                .withBehavior(new TwistOfFateEffect())
                .withConfig(new SkillConfiguration().withParameters(makeTag(tag -> {
                    tag.put("container_blacklist", new ListTag());
                    tag.put("item_blacklist", new ListTag());})))
                .build());

        finalList.add(SkillPrefab.immutable("keepsake", category, List.of(6, 7, 8, 9, 10, 12, 13, 15, 17))
                .addCustomValue("saved_slots", new ValueSet(List.of(1f, 2f, 3f, 4f, 5f, 6f, 7f, 8f, 9f), "skill.tyzs_skills.unit.slot"))
                .withBehavior(new KeepsakeEffect())
                .withConfig(new SkillConfiguration().withParameters(makeTag(tag -> {tag.put("item_blacklist", new ListTag());})))
                .build());

        finalList.add(SkillPrefab.immutable("haggler", category, List.of(2, 3, 5, 8))
                .addCustomValue("block_radius", new ValueSet(List.of(10f, 15f, 20f, 25f), "skill.tyzs_skills.unit.block_radius"))
                .addCustomValue("villager_speed", new ValueSet(List.of(0f, 5f, 5f, 10f), "skill.tyzs_skills.unit.percentage"))
                .withBehavior(new PiedPiperEffect())
                .build());

        finalList.add(SkillPrefab.immutable("green_thumb", category, List.of(6, 8, 11, 15, 19))
                .addCustomValue("success_probability", new ValueSet(List.of(15f, 30f, 45f, 60f, 75f), "skill.tyzs_skills.unit.percentage"))
                .withBehavior(new GreenThumbEffect())
                .withConfig(new SkillConfiguration().withParameters(makeTag(tag -> {tag.put("block_blacklist", new ListTag());})))
                .build());

        finalList.add(SkillPrefab.immutable("shepherd_s_blessing", category, List.of(2, 2, 2, 2, 3, 3, 3, 3, 3, 4, 4, 4, 4, 5, 5))
                .addCustomValue("growth_speed", new ValueSet(List.of(50f, 100f, 150f, 200f, 250f, 300f, 350f, 400f, 450f, 500f, 550f, 600f, 650f, 700f, 750f), "skill.tyzs_skills.unit.percentage"))
                .withBehavior(new ShepherdsBlessingEffect())
                .withConfig(new SkillConfiguration().withParameters(makeTag(tag -> {tag.put("entity_blacklist", new ListTag());})))
                .build());

        finalList.add(SkillPrefab.immutable("recoil", category, List.of(8, 12, 18, 25))
                .addCustomValue("repulse_speed", new ValueSet(List.of(1.25f, 1.75f, 2.25f, 2.75f), "skill.tyzs_skills.unit.power"))
                .addCustomValue("durability_penalty", new ValueSet(List.of(-2f, -5f, -8f, -11f), "skill.tyzs_skills.unit.durability"))
                .withBehavior(new RecoilEffect())
                .withConfig(new SkillConfiguration()
                        .withTags(List.of(TagRegistry.SNEAK_PREVENTION))
                        .withParameters(makeTag(tag -> {tag.put("item_blacklist", new ListTag());})))
                .build());

        finalList.add(SkillPrefab.immutable("divine_salvation", category, List.of(9, 9))
                .addCustomValue("reprieve_duration", new ValueSet(List.of(5f, 5f), "skill.tyzs_skills.unit.seconds"))
                .addCustomValue("repulse_power", new ValueSet(List.of(5f, 5f), "skill.tyzs_skills.unit.power"))
                .addCustomValue("repulse_radius", new ValueSet(List.of(7f, 7f), "skill.tyzs_skills.unit.block_radius"))
                .withBehavior(new DivineSalvationEffect())
                .withConfig(new SkillConfiguration().withTags(List.of(TagRegistry.CONSUMABLE)))
                .build());

        finalList.add(SkillPrefab.immutable("deep_rest", category, List.of(6, 7, 10, 13, 16))
                .addCustomValue("food_recovery", new ValueSet(List.of(12f, 25f, 38f, 50f, 64f), "skill.tyzs_skills.unit.percentage"))
                .withBehavior(new DeepRestEffect())
                .build());

        finalList.add(SkillPrefab.immutable("scythe_sweep", category, List.of(6, 7))
                .addCustomValue("block_radius", new ValueSet(List.of(3f, 5f), "skill.tyzs_skills.unit.block_radius"))
                .withBehavior(new ScytheSweepEffect())
                .withConfig(new SkillConfiguration().withTags(List.of(TagRegistry.SNEAK_PREVENTION)))
                .build());

        return finalList;
    }

    //Utils
    private static @NotNull CompoundTag makeTag(Consumer<CompoundTag> populator){
        var specificParameters = new CompoundTag();
        populator.accept(specificParameters);
        return specificParameters;
    }
}
