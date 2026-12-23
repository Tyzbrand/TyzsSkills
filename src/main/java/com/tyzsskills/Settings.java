package com.tyzsskills;

import com.tyzsskills.api.Enums;
import com.tyzsskills.api.records.SettingMeta;
import com.tyzsskills.impl.server.core.ErrorManager;
import com.tyzsskills.integration.tyzs_lib.settings.*;
import net.neoforged.fml.loading.FMLPaths;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnmodifiableView;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

@ApiStatus.Internal
public final class Settings {
    public static final String CONFIG_VERSION = "7.17";

    private static final Map<String, Setting<?, ?>> SERVER_REGISTRY = new LinkedHashMap<>();
    private static final Collection<Setting<?, ?>> SERVER_REGISTRY_VIEW = Collections.unmodifiableCollection(SERVER_REGISTRY.values());

    private static final Map<String, Setting<?, ?>> CLIENT_REGISTRY = new LinkedHashMap<>();
    private static final Collection<Setting<?, ?>> CLIENT_REGISTRY_VIEW = Collections.unmodifiableCollection(CLIENT_REGISTRY.values());

    //IMPLEMENTATION
    public static @NotNull <T extends Setting<?, ?>> T register(T setting){
        var registry = registry(setting);
        var key = setting.key();

        if(registry.containsKey(key)) throw new IllegalStateException("Duplicate setting key: " + key);
        registry.put(key, setting);

        return setting;
    }

    //LIFE CYCLE
    private static void saveSettings(boolean isClient){Parser.writeSettings(isClient);}
    private static void resetSettings(boolean isClient){registry(isClient).values().forEach(Setting::reset);}
    private static void readSettings(boolean isClient){
        resetSettings(isClient);
        Parser.parseSettings(isClient);
    }


    //GETTERS
    private static @Nullable Setting<?, ?> getByKey(@NotNull String key, boolean isClient){
        return isClient ? CLIENT_REGISTRY.get(key) : SERVER_REGISTRY.get(key);
    }
    private static @NotNull Map<String, Setting<?, ?>> registry(Setting<?, ?> setting){
        return registry(setting.isClient());
    }
    private static @NotNull Map<String, Setting<?, ?>> registry(boolean isClient){
        return isClient ? CLIENT_REGISTRY : SERVER_REGISTRY;
    }

    //BUILDERS
    public static @NotNull BoolSetting bool(String key, Enums.SettingGroup grp, boolean def){
        var setting = new BoolSetting(new SettingMeta(key, grp), def);
        return Settings.register(setting);
    }
    public static @NotNull IntSetting integer(String key, Enums.SettingGroup grp, int def, int min, int max){
        var setting = new IntSetting(new SettingMeta(key, grp), def, min, max);
        return Settings.register(setting);
    }
    public static @NotNull FloatSetting fl(String key, Enums.SettingGroup grp, float def, float min, float max){
        var setting = new FloatSetting(new SettingMeta(key, grp), def, min, max);
        return Settings.register(setting);
    }
    public static @NotNull ColorSetting color(String key, Enums.SettingGroup grp, String def){
        var setting = new ColorSetting(new SettingMeta(key, grp), def);
        return Settings.register(setting);
    }
    public static <E extends Enum<E>> @NotNull EnumSetting<E> enumerator(String key, Enums.SettingGroup grp, E def){
        var setting = new EnumSetting<>(new SettingMeta(key, grp), def);
        return Settings.register(setting);
    }

    //DATA
    public static final class Server {
        public static void init(){}

        public static void resetSettings(){Settings.resetSettings(false);}
        public static void saveSettings(){Settings.saveSettings(false);}
        public static void readSettings(){Settings.readSettings(false);}
        public static @NotNull @UnmodifiableView Collection<Setting<?, ?>> getSettings(){
            return SERVER_REGISTRY_VIEW;
        }

        public static @Nullable Setting<?, ?> getByKey(@NotNull String key){
            return SERVER_REGISTRY.get(key);
        }

        public static @NotNull Map<String, String> serializeSettings() {
            return SERVER_REGISTRY.values().stream().collect(Collectors.toMap(Setting::key, Setting::serialize));
        }

        //GENERAL
        public static final BoolSetting USE_SPELLS =
                bool("use_spells", Enums.SettingGroup.SERVER_GENERAL_MISC, true)
                        .withComment("Play with spells (may cause unbalanced gameplay if false).");
        public static final BoolSetting PURCHASE_SYSTEM =
                bool("purchase_sys", Enums.SettingGroup.SERVER_GENERAL_MISC, true)
                        .withComment("Players can buy skills, spells and properties.");
        public static final BoolSetting REFUND_SYSTEM =
                bool("refund_sys", Enums.SettingGroup.SERVER_GENERAL_MISC, true)
                        .withComment("Players can refund skills.");
        public static final FloatSetting REFUND_PERCENTAGE =
                fl("refund_percentage", Enums.SettingGroup.SERVER_GENERAL_MISC, 30f, 0f, 100f)
                        .withComment("Percentage of the original price refunded.");
        public static final IntSetting BASE_SPELL_SLOTS =
                integer("base_spell_slots", Enums.SettingGroup.SERVER_GENERAL_MISC, 3, 0, 25)
                        .withComment("Number of available spell slots (doesn't depend on the attribute).");
        public static final BoolSetting CREATIVE_SKILL_EFFECTS =
                bool("skill_effects_in_creative", Enums.SettingGroup.SERVER_GENERAL_MISC, true)
                        .withComment("Trigger skill effects while in creative.");
        public static final BoolSetting CREATIVE_SPELL_CASTS =
                bool("cast_spells_in_creative", Enums.SettingGroup.SERVER_GENERAL_MISC, true)
                        .withComment("Trigger spell casts while in creative.");
        public static final BoolSetting AUTO_CLEAN_FILES =
                bool("auto_clean_custom_files", Enums.SettingGroup.SERVER_GENERAL_MISC, true)
                        .withComment("Automatically remove unchanged default fields from custom JSON files.");


        public static final FloatSetting XP_BASE_MULTIPLIER =
                fl("xp_base_multiplier", Enums.SettingGroup.SERVER_GENERAL_MULTIPLIERS, 1f, 0f, Float.MAX_VALUE)
                        .withComment("XP gains multiplier (doesn't depend on the attribute).");
        public static final FloatSetting SP_BASE_MULTIPLIER =
                fl("sp_base_multiplier", Enums.SettingGroup.SERVER_GENERAL_MULTIPLIERS, 1f, 0f, Float.MAX_VALUE)
                        .withComment("SP gains multiplier (doesn't depend on the attribute).");



        //DEATH PENALTIES
        public static final FloatSetting DEATH_XP_LOSS =
                fl("death_xp_loss", Enums.SettingGroup.DEATH_PENALTIES, 0f, 0f, 100f)
                        .withComment("Percentage of XP to remove.");
        public static final FloatSetting DEATH_SP_LOSS =
                fl("death_sp_loss", Enums.SettingGroup.DEATH_PENALTIES, 0f, 0f, 100f)
                        .withComment("Percentage of points to remove.");
        public static final IntSetting DEATH_LEVEL_LOSS =
                integer("death_lvl_loss", Enums.SettingGroup.DEATH_PENALTIES, 0, 0, Integer.MAX_VALUE)
                        .withComment("Number of levels to remove.");
        public static final FloatSetting DEATH_SKILL_LOSS =
                fl("death_skill_loss", Enums.SettingGroup.DEATH_PENALTIES, 0f, 0f, 100f)
                        .withComment("Percentage chance for each skill to lose one level.");


        //LIMITS
        public static final EnumSetting<Enums.LimitType> LIMIT_TYPE =
                enumerator("limit_type", Enums.SettingGroup.LIMIT_LIMITS, Enums.LimitType.GAME_TIME)
                        .withComment("Time reference for limit resets (GAME_TIME = world time, REAL_TIME = server clock).");
        public static final IntSetting LIMIT_RESET_INTERVAL =
                integer("limit_reset_interval", Enums.SettingGroup.LIMIT_LIMITS, 0, 0, Integer.MAX_VALUE)
                        .withComment("Reset interval (min) for XP and SP gain limits (0 = disabled).");
        public static final FloatSetting XP_LIMIT =
                fl("xp_gains_limit", Enums.SettingGroup.LIMIT_LIMITS, 0f, 0f, Float.MAX_VALUE)
                        .withComment("Maximum XP a player can earn per reset interval (0 = no quota).");
        public static final IntSetting SP_LIMIT =
                integer("sp_gains_limit", Enums.SettingGroup.LIMIT_LIMITS, 0, 0, Integer.MAX_VALUE)
                        .withComment("Maximum SP a player can earn per reset interval (0 = no quota).");

        public static final IntSetting LEVEL_CAP =
                integer("level_cap", Enums.SettingGroup.LIMITS_CAP, 0, 0, Integer.MAX_VALUE)
                        .withComment("Maximum level a player can reach (0 = no maximum).");
        public static final IntSetting SP_CAP =
                integer("sp_cap", Enums.SettingGroup.LIMITS_CAP, 0, 0, Integer.MAX_VALUE)
                        .withComment("Maximum SP a player can hold at once (0 = no maximum).");


        //XP VALUES
        public static final BoolSetting EARN_XP_IN_CREATIVE =
                bool("earn_in_creative", Enums.SettingGroup.XP_BOOL, false)
                        .withComment("Earn XP while in creative.");
        public static final BoolSetting PREVENT_XP_FROM_PLACED_BLOCKS =
                bool("prevent_xp_from_marked", Enums.SettingGroup.XP_BOOL, true)
                        .withComment("Prevent manually placed blocks from providing XP.");
        public static final BoolSetting EARN_FROM_EATING =
                bool("earn_from_eating", Enums.SettingGroup.XP_BOOL, true)
                        .withComment("Earn XP by eating food.");
        public static final BoolSetting EARN_FROM_KILLING =
                bool("earn_from_killing", Enums.SettingGroup.XP_BOOL, true)
                        .withComment("Earn XP by killing entities.");
        public static final BoolSetting EARN_FROM_MINING =
                bool("earn_from_mining", Enums.SettingGroup.XP_BOOL, true)
                        .withComment("Earn XP by mining blocks.");

        public static final FloatSetting GAINS_FROM_SLEEPING =
                fl("sleep_gains", Enums.SettingGroup.XP_VALUES, 25f, 0f, Float.MAX_VALUE)
                        .withComment("XP gains from sleeping.");
        public static final FloatSetting GAINS_FROM_FISHING =
                fl("fish_gains", Enums.SettingGroup.XP_VALUES, 7f, 0f, Float.MAX_VALUE)
                        .withComment("XP gains from fishing.");
        public static final FloatSetting GAINS_FROM_CRAFTING =
                fl("craft_gains", Enums.SettingGroup.XP_VALUES, .2f, 0f, Float.MAX_VALUE)
                        .withComment("XP gains from crafting.");
        public static final FloatSetting GAINS_FROM_BREEDING =
                fl("breed_gains", Enums.SettingGroup.XP_VALUES, 15f, 0f, Float.MAX_VALUE)
                        .withComment("XP gains from breeding animals.");
        public static final FloatSetting GAINS_FROM_TASKS =
                fl("task_gains", Enums.SettingGroup.XP_VALUES, 25f, 0f, Float.MAX_VALUE)
                        .withComment("XP gains from completing tasks.");
        public static final FloatSetting GAINS_FROM_GOALS =
                fl("goal_gains", Enums.SettingGroup.XP_VALUES, 100f, 0f, Float.MAX_VALUE)
                        .withComment("XP gains from completing goals.");
        public static final FloatSetting GAINS_FROM_CHALLENGES =
                fl("challenge_gains", Enums.SettingGroup.XP_VALUES, 250f, 0f, Float.MAX_VALUE)
                        .withComment("XP gains from completing challenges.");
        public static final FloatSetting GAINS_FROM_BIOMES =
                fl("new_biome_gains", Enums.SettingGroup.XP_VALUES, 45f, 0f, Float.MAX_VALUE)
                        .withComment("XP gains from discovering new biomes.");
        public static final FloatSetting GAINS_FROM_DIMENSIONS =
                fl("new_dimension_gains", Enums.SettingGroup.XP_VALUES, 500f, 0f, Float.MAX_VALUE)
                        .withComment("XP gains from discovering new dimensions.");

        //PERFORMANCES
        public static final BoolSetting SMOOTH_ITEM_MOVEMENT =
                bool("smooth_item_movements", Enums.SettingGroup.SERVER_PERFORMANCE, true)
                        .withComment("Smooth item movement for 'Magnet' skill (can cause network lag on big servers).");
        public static final IntSetting WORLD_CHECKS_FREQUENCY =
                integer("world_checks_frequency", Enums.SettingGroup.SERVER_PERFORMANCE, 5, 1, 60)
                        .withComment("Interval (sec) between biome and dimension discovery checks (higher values reduce server load on big servers).");
        public static final BoolSetting TRIGGER_SKILL_OVERLAY =
                bool("trigger_skill_overlay", Enums.SettingGroup.SERVER_PERFORMANCE, true)
                        .withComment("Send a packet when a skill is triggered (may increase network traffic on big servers). If false, skill overlays will not be displayed on clients.");


        //PERMISSIONS
        public static final EnumSetting<Enums.PermissionLevel> DATA_CHANGES_PERM =
                enumerator("data_changes_perm", Enums.SettingGroup.PERMISSIONS, Enums.PermissionLevel.OPERATOR)
                        .withComment("Permission level required to use the xp/skill/level/points command.");

        public static final EnumSetting<Enums.PermissionLevel> RELOAD_PERM =
                enumerator("mod_reload_perm", Enums.SettingGroup.PERMISSIONS, Enums.PermissionLevel.ADMIN)
                        .withComment("Permission level required to use the reload command.");

        public static final EnumSetting<Enums.PermissionLevel> RESET_PERM =
                enumerator("data_reset_perm", Enums.SettingGroup.PERMISSIONS, Enums.PermissionLevel.ADMIN)
                        .withComment("Permission level required to use the reset command.");

        public static final EnumSetting<Enums.PermissionLevel> SERVER_SETTINGS_PERM =
                enumerator("server_settings_perm", Enums.SettingGroup.PERMISSIONS, Enums.PermissionLevel.ADMIN)
                        .withComment("Permission level required to change settings in the menu.")
                        .withTags(Enums.SettingTag.EXPERIMENTAL);

        public static final EnumSetting<Enums.PermissionLevel> PEEK_PERM =
                enumerator("peek_perm", Enums.SettingGroup.PERMISSIONS, Enums.PermissionLevel.MODERATOR)
                        .withComment("Permission level required to use the peek command.");
    }
    public static final class Client {
        public static void init(){}

        public static void resetSettings(){Settings.resetSettings(true);}
        public static void saveSettings(){Settings.saveSettings(true);}
        public static void readSettings(){Settings.readSettings(true);}
        public static @NotNull @UnmodifiableView Collection<Setting<?, ?>> getSettings(){
            return CLIENT_REGISTRY_VIEW;
        }

        public static @Nullable Setting<?, ?> getByKey(@NotNull String key){
            return CLIENT_REGISTRY.get(key);
        }


        //GENERAL
        public static final BoolSetting SHOW_DEBUG =
                bool("show_debug", Enums.SettingGroup.CLIENT_GENERAL_MISC, false)
                        .withComment("Display debug messages in the chat.");
        public static final FloatSetting UI_VOLUME =
                fl("ui_volume", Enums.SettingGroup.CLIENT_GENERAL_MISC, 70f, 0f, 100f)
                        .withComment("Volume of menu clicks.");
        public static final BoolSetting RENDER_SHADOWS =
                bool("render_icon_shadows", Enums.SettingGroup.CLIENT_GENERAL_MISC, true)
                        .withComment("Render shadows behind some menu elements.");
        public static final FloatSetting TOOLTIP_SCALES =
                fl("tooltip_scales", Enums.SettingGroup.CLIENT_GENERAL_MISC, .87f, .5f, 30f)
                        .withComment("Scale of all menu tooltips.");

        public static final BoolSetting INVENTORY_BUTTON =
                bool("show_inventory_button", Enums.SettingGroup.CLIENT_GENERAL_INVENTORY, true)
                        .withComment("Show the menu button in the inventory.");
        public static final IntSetting INVENTORY_X =
                integer("inventory_button_x", Enums.SettingGroup.CLIENT_GENERAL_INVENTORY, 3, -1000, 1000)
                        .withComment("Inventory button x position.");
        public static final IntSetting INVENTORY_Y =
                integer("inventory_button_y", Enums.SettingGroup.CLIENT_GENERAL_INVENTORY, 3, -1000, 1000)
                        .withComment("Inventory button y position.");
        public static final FloatSetting INVENTORY_SCALE =
                fl("inventory_button_scale", Enums.SettingGroup.CLIENT_GENERAL_INVENTORY, .75f, .1f, 30f)
                        .withComment("Inventory button scale.");

        //OVERLAYS
        public static final BoolSetting OVERLAY_CREATIVE =
                bool("overlays_in_creative", Enums.SettingGroup.OVERLAYS_BOOL, false)
                        .withComment("Display overlays while in creative.");

        public static final IntSetting META_OFFSET_X =
                integer("metadata_overlay_offset_x", Enums.SettingGroup.OVERLAYS_META, 0, -1000, 1000)
                        .withComment("Level up and XP gain overlays x offset.");
        public static final IntSetting META_OFFSET_Y =
                integer("metadata_overlay_offset_y", Enums.SettingGroup.OVERLAYS_META, 0, -1000, 1000)
                        .withComment("Level up and XP gain overlays y offset.");
        public static final FloatSetting META_SCALE =
                fl("metadata_overlay_scale", Enums.SettingGroup.OVERLAYS_META, .8f, .1f, 30f)
                        .withComment("Level up and XP gain overlays scale.");
        
        public static final BoolSetting XP_OVERLAY =
                bool("show_xp_overlay", Enums.SettingGroup.OVERLAYS_XP, true)
                        .withComment("Display an overlay when earning XP.");
        public static final BoolSetting Xp_OVERLAY_PROGRESS =
                bool("show_xp_overlay_progress", Enums.SettingGroup.OVERLAYS_XP, true);
        public static final FloatSetting XP_OVERLAY_THRESHOLD =
                fl("xp_overlay_threshold", Enums.SettingGroup.OVERLAYS_XP, 0f, 0f, Float.MAX_VALUE)
                        .withComment("Minimum amount of XP required to trigger the XP gain overlay.");
        public static final FloatSetting XP_DURATION =
                fl("xp_overlay_duration", Enums.SettingGroup.OVERLAYS_XP, 3f, .5f, 60f)
                        .withComment("XP gain overlay duration (sec).");
        public static final ColorSetting XP_BG =
                color("xp_overlay_bg_color", Enums.SettingGroup.OVERLAYS_XP, "#FF000000")
                        .withComment("XP gain overlay background color.");
        public static final ColorSetting XP_BD =
                color("xp_overlay_bd_color", Enums.SettingGroup.OVERLAYS_XP, "#FFFFFFFF")
                        .withComment("XP gain overlay border color.");
        
        public static final BoolSetting LVL_OVERLAY =
                bool("show_lvl_overlay", Enums.SettingGroup.OVERLAYS_LVL, true)
                        .withComment("Display an overlay when leveling up.");
        public static final FloatSetting LVL_DURATION =
                fl("lvl_overlay_duration", Enums.SettingGroup.OVERLAYS_LVL, 4f, .5f, 60f)
                        .withComment("Level up overlay duration (sec).");
        public static final ColorSetting LVL_BG =
                color("lvl_overlay_bg_color", Enums.SettingGroup.OVERLAYS_LVL, "#FF000000")
                        .withComment("Level up overlay background color.");
        public static final ColorSetting LVL_BD =
                color("lvl_overlay_bd_color", Enums.SettingGroup.OVERLAYS_LVL, "#FFD6AD55")
                        .withComment("Level up overlay border color.");

        public static final BoolSetting SKILL_OVERLAY =
                bool("show_skill_overlay", Enums.SettingGroup.OVERLAYS_SKILL, true)
                        .withComment("Display an overlay when a compatible skill is triggered.");
        public static final IntSetting SKILL_OFFSET_X =
                integer("skill_overlay_offset_x", Enums.SettingGroup.OVERLAYS_SKILL, 0, -1000, 1000)
                        .withComment("Skill overlay x offset.");
        public static final IntSetting SKILL_OFFSET_Y =
                integer("skill_overlay_offset_y", Enums.SettingGroup.OVERLAYS_SKILL, 0, -1000, 1000)
                        .withComment("Skill overlay y offset.");
        public static final FloatSetting SKILL_SCALE =
                fl("skill_overlay_scale", Enums.SettingGroup.OVERLAYS_SKILL, .8f, .1f, 30f)
                        .withComment("Skill overlay scale.");
        public static final FloatSetting SKILL_DURATION =
                fl("skill_overlay_duration", Enums.SettingGroup.OVERLAYS_SKILL, 3f, .5f, 60f)
                        .withComment("Skill overlay duration (sec).");
        public static final ColorSetting SKILL_BG =
                color("skill_overlay_bg_color", Enums.SettingGroup.OVERLAYS_SKILL, "#FF000000")
                        .withComment("Skill overlay background color.");
        public static final ColorSetting SKILL_BD =
                color("skill_overlay_bd_color", Enums.SettingGroup.OVERLAYS_SKILL, "#FFFFFFFF")
                        .withComment("Skill overlay border color.");

        //ACCESSIBILITY
        public static final FloatSetting MENU_SCROLL_SPEED =
                fl("menu_scroll_speed", Enums.SettingGroup.ACCESSIBILITY_MISC, 20f, 1f, 100f)
                        .withComment("Scroll bar speed in the menu.");

        public static final BoolSetting EXTEND_TOOLTIPS =
                bool("auto_extend_tooltips", Enums.SettingGroup.ACCESSIBILITY_MISC, false)
                        .withComment("Skill and Spells tooltips are automatically extended.");

        public static final BoolSetting QUERY_PERSISTENCE =
                bool("keep_search_query", Enums.SettingGroup.ACCESSIBILITY_SEARCH, true)
                        .withComment("Keep search query between menu openings.");
        public static final BoolSetting QUERY_TOLERANCE =
                bool("allow_query_typos", Enums.SettingGroup.ACCESSIBILITY_SEARCH, false)
                        .withComment("Allow typos in the search bar.")
                        .withTags(Enums.SettingTag.EXPERIMENTAL);

        public static final FloatSetting FOV_REDUCTION =
                fl("fov_reduction", Enums.SettingGroup.ACCESSIBILITY_FOV, .95f, 0f, 1f)
                        .withComment("Reduces the FOV increase caused by speed skills (0 = vanilla FOV, 1 = full reduction).");


        //PERFORMANCES
        public static final BoolSetting RENDER_PLAYER =
                bool("render_player", Enums.SettingGroup.CLIENT_PERFORMANCE, true)
                        .withComment("Render a 3D view of the player in the menu (can lower FPS in the menu with some mods/shaders).");

    }

    private static class Parser {
        private static String header(boolean isClient){
            var prefix = isClient ? "Client Settings, " : "Server Settings, ";
            return prefix + Settings.CONFIG_VERSION;
        }

        private static @NotNull Path mainPath(boolean isClient){
            var fileName = isClient ? "client_settings.cfg" : "server_settings.cfg";
            return FMLPaths.CONFIGDIR.get().resolve("tyzs_skills").resolve(fileName);
        }

        public static void writeSettings(boolean isClient){
            var path = mainPath(isClient);
            var sideMark = isClient ? "client" : "server";

            try{
                Files.createDirectories(path.getParent());}
            catch (IOException ex){
                throw new IllegalStateException("Unable to init Tyz's Skills config folders (" + sideMark + ")");
            }

            var settings = isClient ? new ArrayList<>(Client.getSettings()) : new ArrayList<>(Server.getSettings());
            settings.sort(Comparator.comparingInt(setting -> setting.category().ordinal()));

            var prevCat = settings.getFirst().category();

            var sb = new StringBuilder();
            comment(sb, header(isClient));
            brk(sb);
            brk(sb);
            cat(sb, prevCat.label());

            for(var setting : settings){
                var currentCat = setting.category();
                if(currentCat != prevCat){
                    brk(sb);
                    prevCat = currentCat;
                    cat(sb, currentCat.label());
                }

                var comment = setting.comment();
                for(var tag : setting.meta().tags()) comment = String.format("[%s] %s", tag.name(), comment);
                if(!comment.isEmpty()) comment(sb, comment);

                range(sb, setting);
                value(sb, setting);

                brk(sb);
            }

            var finalString = sb.toString();
            try {Files.writeString(path, finalString, StandardCharsets.UTF_8);}
            catch (IOException ex){throw new IllegalStateException("Unable to write Tyz's Skills default settings (" + sideMark + ")", ex);}
        }
        public static void parseSettings(boolean isClient){
            var path = mainPath(isClient);
            if(!Files.exists(path)) {
                writeSettings(isClient);
                return;
            }

            var sideMark = isClient ? "client" : "server";

            List<String> lines;
            try{lines = Files.readAllLines(path, StandardCharsets.UTF_8);}
            catch(IOException ex){throw new IllegalStateException("Unable to read Tyz's Skills settings ("+ sideMark + ")", ex);}

            var fileVersion = "";
            var foundKeys = new HashSet<>();
            var hasInconsistencies = false;

            for(var rawLine : lines){
                var line = rawLine.trim();

                if(line.startsWith("#" + header(isClient))){
                    fileVersion = line.split(",", 2)[1].trim();
                    continue;
                }

                if(line.startsWith("#") || line.startsWith("~") || line.startsWith("[") || line.isEmpty()) continue;

                var parts = line.split("=", 2);
                if(parts.length < 2) continue;

                var key = parts[0].trim();
                var value = parts[1].trim();

                var setting = Settings.getByKey(key, isClient);
                if(setting == null) {
                    hasInconsistencies = true;
                    continue;
                }
                else if (!foundKeys.add(key)) hasInconsistencies = true;


                try{setting.safeParse(value);}
                catch (IllegalStateException ex){
                    ErrorManager.registerSettingWarn(key, "invalid value format", isClient);
                }
            }

            var sizes = isClient ? CLIENT_REGISTRY.size() : SERVER_REGISTRY.size();
            var missingKeys = foundKeys.size() != sizes;
            var changedVersion = !Settings.CONFIG_VERSION.equalsIgnoreCase(fileVersion);

            if(hasInconsistencies || missingKeys ||changedVersion) writeSettings(isClient);
        }

        //UTILS
        private static void brk(StringBuilder sb){sb.append("\n");}
        private static void cat(StringBuilder sb, String cat){sb.append(String.format("[%s]", cat)); brk(sb);}
        private static void comment(StringBuilder sb, String comment){sb.append(String.format("#%s", comment)); brk(sb);}
        private static void range(StringBuilder sb, Setting<?, ?> set){sb.append(String.format("#~%s", set.range())); brk(sb);}
        private static void value(StringBuilder sb, Setting<?, ?> set){sb.append(String.format("%s = %s", set.meta().key(), set.get())); brk(sb);}
    }
}
