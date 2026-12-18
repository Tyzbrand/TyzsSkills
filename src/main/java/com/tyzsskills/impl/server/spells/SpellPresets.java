package com.tyzsskills.impl.server.spells;

import com.tyzsskills.api.records.SpellPrefab;
import com.tyzsskills.api.records.SpellProperty;
import com.tyzsskills.impl.server.effects.spellEffects.*;

import java.util.List;


public class SpellPresets {
    public static List<SpellPrefab> getDefaultSpells(){
        return List.of(BURST, VOID_LINK, RETREAT, DEJA_VU, SIXTH_SENSE);
    }


    private static final SpellPrefab BURST =
            SpellPrefab.builder("burst", 35)
                    .withBehavior(new BurstEffect())
                    .addProperty(new SpellProperty(
                            SpellProperty.COOLDOWN_KEY,
                            List.of(3, 5, 8, 11),
                            12f, List.of(10f, 8f, 6f, 4f),
                            "property.tyzs_skills.global.cooldown.displayName",
                            "property.tyzs_skills.global.cooldown.description",
                            "skill.tyzs_skills.unit.seconds"))
                    .addProperty(new SpellProperty(
                            "burst_speed",
                            List.of(3, 4, 6, 8),
                                    .8f, List.of(0.95f, 1.1f, 1.25f, 1.4f),
                            "property.tyzs_skills.burst.speed.displayName",
                            "property.tyzs_skills.burst.speed.description",
                            "skill.tyzs_skills.unit.power"))
                    .build();

    private static final SpellPrefab VOID_LINK =
            SpellPrefab.builder("void_link", 32)
                    .withBehavior(new VoidLinkEffect())
                    .addProperty(new SpellProperty(
                            SpellProperty.COOLDOWN_KEY,
                            List.of(2, 3, 4, 6, 8),
                            120f, List.of(90f, 60f, 45f, 30f, 15f),
                            "property.tyzs_skills.global.cooldown.displayName",
                            "property.tyzs_skills.global.cooldown.description",
                            "skill.tyzs_skills.unit.seconds"))
                    .build();

    private static final SpellPrefab RETREAT =
            SpellPrefab.builder("retreat", 23)
                    .withBehavior(new RetreatEffect())
                    .addProperty(new SpellProperty(
                            SpellProperty.COOLDOWN_KEY,
                            List.of(3, 9),
                            480f, List.of(300f, 120f),
                            "property.tyzs_skills.global.cooldown.displayName",
                            "property.tyzs_skills.global.cooldown.description",
                            "skill.tyzs_skills.unit.seconds"))
                    .addProperty(new SpellProperty(
                            "teleportation_delay",
                            List.of(3, 8),
                            12f, List.of(8f, 4f),
                            "property.tyzs_skills.global.teleportation_delay.displayName",
                            "property.tyzs_skills.global.teleportation_delay.description",
                            "skill.tyzs_skills.unit.seconds"))
                    .build();

    private static final SpellPrefab DEJA_VU =
            SpellPrefab.builder("deja_vu", 35)
                    .withBehavior(new DejaVuEffect())
                    .addProperty(new SpellProperty(
                            SpellProperty.COOLDOWN_KEY,
                            List.of(2, 4, 7),
                            150f, List.of(120f, 100f, 80f),
                            "property.tyzs_skills.global.cooldown.displayName",
                            "property.tyzs_skills.global.cooldown.description",
                            "skill.tyzs_skills.unit.seconds"))
                    .addProperty(new SpellProperty(
                            "teleportation_delay",
                            List.of(4, 11),
                            5f, List.of(10f, 15f),
                            "property.tyzs_skills.global.teleportation_delay.displayName",
                            "property.tyzs_skills.global.teleportation_delay.description",
                            "skill.tyzs_skills.unit.seconds"))
                    .build();

    private static final SpellPrefab SIXTH_SENSE =
            SpellPrefab.builder("sixth_sense", 26)
                    .withBehavior(new SixthSenseEffect())
                    .addProperty(new SpellProperty(
                            SpellProperty.COOLDOWN_KEY,
                            List.of(4, 13),
                            45f, List.of(35f, 25f),
                            "property.tyzs_skills.global.cooldown.displayName",
                            "property.tyzs_skills.global.cooldown.description",
                            "skill.tyzs_skills.unit.seconds"))
                    .addProperty(new SpellProperty(
                            "effect_duration",
                            List.of(2, 4, 7),
                            4f, List.of(6f, 8f, 10f),
                            "property.tyzs_skills.sixth_sense.glow_duration.displayName",
                            "property.tyzs_skills.sixth_sense.glow_duration.description",
                            "skill.tyzs_skills.unit.seconds"))
                    .addProperty(new SpellProperty(
                            "block_radius",
                            List.of(4, 5, 6, 8, 10),
                            10f, List.of(13f, 16f, 19f, 22f, 25f),
                            "property.tyzs_skills.sixth_sense.radius.displayName",
                            "property.tyzs_skills.sixth_sense.radius.description",
                            "skill.tyzs_skills.unit.block_radius"))
                    .build();
}
