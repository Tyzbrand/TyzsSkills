package com.tyzsskills.impl.server.attachments;

import com.mojang.serialization.Codec;
import com.tyzsskills.Tyzsskills;
import com.tyzsskills.api.records.Cooldown;
import com.tyzsskills.api.tools.Codecs;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.util.ValueIOSerializable;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnmodifiableView;

import java.util.*;
import java.util.function.Supplier;

public class PlayerData implements ValueIOSerializable {

    //SKILLS
    private final Map<String, Integer> playerSkills = new HashMap<>();
    private final Map<String, Integer> playerSkillsView = Collections.unmodifiableMap(playerSkills);
    private final List<String> playerBookmarks = new ArrayList<>();
    private final List<String> playerBookmarksView = Collections.unmodifiableList(playerBookmarks);
    private final List<String> playerDeactivations = new ArrayList<>();
    private final List<String> playerDeactivationsView = Collections.unmodifiableList(playerDeactivations);

    //SPELLS
    private final List<String> playerSpells = new ArrayList<>();
    private final List<String> playerSpellsView = Collections.unmodifiableList(playerSpells);
    private final Map<String, Integer> playerSpellsProperties = new HashMap<>();
    private final Map<String, Integer> playerSpellsPropertiesView = Collections.unmodifiableMap(playerSpellsProperties);
    private final Map<Integer, String> playerSpellSlots = new HashMap<>();
    private final Map<Integer, String> playerSpellSlotsView = Collections.unmodifiableMap(playerSpellSlots);
    private final Map<String, Cooldown> playerSpellCooldowns = new HashMap<>();
    private final Map<String, Cooldown> playerSpellCooldownsView = Collections.unmodifiableMap(playerSpellCooldowns);

    //METADATA
    private int playerLevel = 1;
    private int playerSP = 0;
    private float playerXP = 0f;

    //LIMITS
    private long lastResetBucket = -1L;
    private float xpQuota = 0f;
    private int spQuota = 0;

    //COMPAT
    private final Set<String> compatibility_tags = new HashSet<>();

    //IMPL
    public void copyFrom(PlayerData old){
        playerSkills.clear(); playerSkills.putAll(old.playerSkills);
        playerBookmarks.clear(); playerBookmarks.addAll(old.playerBookmarks);
        playerDeactivations.clear(); playerDeactivations.addAll(old.playerDeactivations);

        playerSpells.clear(); playerSpells.addAll(old.playerSpells);
        playerSpellsProperties.clear(); playerSpellsProperties.putAll(old.playerSpellsProperties);
        playerSpellSlots.clear(); playerSpellSlots.putAll(old.playerSpellSlots);

        playerSpellCooldowns.clear(); playerSpellCooldowns.putAll(old.playerSpellCooldowns);
        playerLevel = old.playerLevel;
        playerSP = old.playerSP;
        playerXP = old.playerXP;

        lastResetBucket = old.lastResetBucket;
        xpQuota = old.xpQuota;
        spQuota = old.spQuota;

        compatibility_tags.clear(); compatibility_tags.addAll(old.compatibility_tags);
    }

    //region SKILLS
    //-----------------Skill level-----------------
    public void setSkillLevel(String id, int lvl){
        if(id == null || lvl < 0) return;

        if(lvl == 0 && playerSkills.containsKey(id)) playerSkills.remove(id);
        else playerSkills.put(id, lvl);
    }
    public int getSkillLevel(String id){return playerSkills.getOrDefault(id, 0);}
    public @NotNull @UnmodifiableView Map<String, Integer> getOwnedSkill(){return playerSkillsView;}

    //-----------------Bookmarks-----------------
    public void triggerBookmark(String id){
        if(playerBookmarks.contains(id)) playerBookmarks.remove(id);
        else playerBookmarks.add(id);
    }
    public @NotNull @UnmodifiableView List<String> getBookmarks(){return playerBookmarksView;}
    public boolean isBookmarked(String id){return playerBookmarks.contains(id);}

    //-----------------Deactivations-----------------
    public void triggerDeactivation(String id){
        if(playerDeactivations.contains(id)) playerDeactivations.remove(id);
        else playerDeactivations.add(id);
    }
    public @NotNull @UnmodifiableView List<String> getDeactivatedSkills(){return playerDeactivationsView;}
    public boolean isDeactivated(String id){return playerDeactivations.contains(id);}
    //endregion

    //region SPELLS
    //-----------------Properties-----------------
    public void setSpellPropertyLevel(String propertyFullId, int lvl){
        if(propertyFullId == null  || lvl < 0) return;

        if(lvl == 0 && playerSpellsProperties.containsKey(propertyFullId)) playerSpellsProperties.remove(propertyFullId);
        else playerSpellsProperties.put(propertyFullId, lvl);
    }

    public void resetPropertyLevels(){
        playerSpellsProperties.clear();
    }

    public int getPropertyLevel(String propertyFullId){
        return playerSpellsProperties.getOrDefault(propertyFullId, 0);
    }

    public @NotNull @UnmodifiableView Map<String, Integer> getPlayerProperties(){return playerSpellsPropertiesView;}

    //-----------------Spells-----------------
    public void purchaseSpell(String spellId){
        if(spellId == null) return;
        playerSpells.add(spellId);
    }

    public void resetSpellLevels(){
        playerSpells.clear();
    }

    public boolean isSpellPurchased(String spellId){
        if(spellId == null) return false;
        return playerSpells.contains(spellId);
    }

    public @NotNull @UnmodifiableView List<String> getPlayerSpells(){return playerSpellsView;}

    //-----------------Slots-----------------
    public boolean tryAssignSpell(String spellId, int slot){
        if(spellId == null || !isSpellPurchased(spellId)) return false;

        playerSpellSlots.values().remove(spellId);
        playerSpellSlots.put(slot, spellId);

        return true;
    }
    public void unassignSpell(int slot){
        playerSpellSlots.remove(slot);
    }

    public void resetSlots(){
        playerSpellSlots.clear();
    }

    public boolean isSpellAssigned(String spellId){
        return spellId != null && playerSpellSlots.containsValue(spellId);
    }
    public boolean isSlotFree(int slot){
        return !playerSpellSlots.containsKey(slot);
    }

    public @NotNull @UnmodifiableView Map<Integer, String> getPlayerSlots(){return playerSpellSlotsView;}

    //-----------------Cooldowns-----------------
    public void addCooldown(String spellId, Cooldown cooldown){
        playerSpellCooldowns.put(spellId, cooldown);
    }
    public void removeCooldown(String spellId){
        playerSpellCooldowns.remove(spellId);
    }
    public @Nullable Cooldown getCooldown(String spellId){
        return playerSpellCooldowns.get(spellId);
    }
    public @NotNull @UnmodifiableView Map<String, Cooldown> getPlayerSpellCooldowns(){
        return playerSpellCooldownsView;
    }

    public void resetCooldowns(){playerSpellCooldowns.clear();}

    //endregion

    //region DATA
    //-----------------Level-----------------
    public void setLevel(int lvl){playerLevel = Math.max(1, lvl);}
    public int getLevel(){return playerLevel;}


    //-----------------SP-----------------
    public void setSP(int sp){playerSP = Math.max(0, sp);}
    public int getSP(){return playerSP;}


    //-----------------XP-----------------
    public void setXP(float xp){playerXP = Math.max(0f, xp);}
    public float getXP(){return playerXP;}


    //-----------------COMPATIBILITY-----------------
    public void putTag(String tag){if(tag != null) compatibility_tags.add(tag);}
    public boolean hasMigrated(String tag){return tag != null && compatibility_tags.contains(tag);}
    //endregion

    //region LIMITS
    public void earnXp(float amount){if(amount > 0f) xpQuota += amount;}
    public float getXpQuota(){return xpQuota;}

    public void earnSp(int amount){if(amount > 0) spQuota += amount;}
    public int getSpQuota(){return spQuota;}

    public long getLastResetBucket() {return lastResetBucket;}

    public void resetLimits(long newBucket){
        xpQuota = 0f;
        spQuota = 0;
        lastResetBucket = newBucket;
    }
    //endregion

    //region SERIALIZATION
    @Override
    public void serialize(@NotNull ValueOutput out) {
        out.store("skill_levels", Codecs.STRING_INT_MAP, playerSkills);

        var bookmarks = out.list("skill_bookmarks", Codec.STRING);
        playerBookmarks.forEach(bookmarks::add);

        var deactivations = out.list("skill_deactivations", Codec.STRING);
        playerDeactivations.forEach(deactivations::add);

        var spells = out.list("spells", Codec.STRING);
        playerSpells.forEach(spells::add);

        out.store("property_levels", Codecs.STRING_INT_MAP, playerSpellsProperties);
        out.store("spell_slots", Codecs.INT_STRING_MAP, playerSpellSlots);
        out.store("spell_cooldowns", Codecs.STRING_COOLDOWN_MAP, playerSpellCooldowns);

        out.putInt("skill_level", playerLevel);
        out.putInt("skill_point", playerSP);
        out.putFloat("skill_xp", playerXP);

        var compatibilityTags = out.list("compatibility_tags", Codec.STRING);
        compatibility_tags.forEach(compatibilityTags::add);

        out.putLong("last_reset_bucket", lastResetBucket);
        out.putFloat("xp_quota", xpQuota);
        out.putInt("sp_quota", spQuota);
    }

    @Override
    public void deserialize(@NotNull ValueInput in) {
        playerBookmarks.clear();
        playerDeactivations.clear();
        playerSkills.clear();

        playerSpellsProperties.clear();
        playerSpells.clear();
        playerSpellSlots.clear();
        playerSpellCooldowns.clear();

        in.read("skill_levels", Codecs.STRING_INT_MAP).ifPresent(playerSkills::putAll);
        in.listOrEmpty("skill_bookmarks", Codec.STRING).forEach(playerBookmarks::add);
        in.listOrEmpty("skill_deactivations", Codec.STRING).forEach(playerDeactivations::add);

        in.listOrEmpty("spells", Codec.STRING).forEach(playerSpells::add);
        in.read("property_levels", Codecs.STRING_INT_MAP).ifPresent(playerSpellsProperties::putAll);
        in.read("spell_slots", Codecs.INT_STRING_MAP).ifPresent(playerSpellSlots::putAll);
        in.read("spell_cooldowns", Codecs.STRING_COOLDOWN_MAP).ifPresent(playerSpellCooldowns::putAll);

        playerLevel = in.getIntOr("skill_level", 1);
        playerSP = in.getIntOr("skill_point", 0);
        playerXP = in.getFloatOr("skill_xp", 0f);

        in.listOrEmpty("compatibility_tags", Codec.STRING).forEach(compatibility_tags::add);

        lastResetBucket = in.getLongOr("last_reset_bucket", -1L);
        xpQuota = in.getFloatOr("xp_quota", 0f);
        spQuota = in.getIntOr("sp_quota", 0);
    }
    //endregion

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Tyzsskills.MODID);

    public static final Supplier<AttachmentType<PlayerData>> DATA = ATTACHMENT_TYPES.register(
            "player_skill_data",
            () -> AttachmentType.serializable(PlayerData::new).build());
}
