package com.tyzsskills.api;

public class Enums {

    public enum SkillType {GENERIC, CUSTOM, IMMUTABLE}
    public enum ResetType {ALL, METADATA, SKILLS, SPELLS, STATS, QUOTAS}

    public enum SortingDirection {ASCENDING, DESCENDING}
    public enum SortingType {DEFAULT, NAME, PRICE, LEVEL}
    public enum MenuFocus {SKILL, SPELL}
    public enum WheelMode {CAST, ASSIGN}
    public enum SettingsMode {MAIN, CLIENT, SERVER}

    public enum SkillAction {PURCHASE, REFUND, BULK_PURCHASE, BULK_REFUND, BOOKMARK, DEACTIVATION}
    public enum SpellAction{PURCHASE, ASSIGNMENT, UNASSIGNMENT, CAST, PROPERTY_PURCHASE}

    public enum LimitType {REAL_TIME, GAME_TIME}

    public enum FileBehavior {MERGE, OVERWRITE}

    public enum PermissionLevel{
        NONE(0), MODERATOR(1), OPERATOR(2), ADMIN(3), OWNER(4);

        PermissionLevel(int level) {this.level = level;}
        private final int level;
        public int level(){return level;}
    }

    //SETTINGS
    public enum SettingCategory {
        SERVER_GENERAL(false),
        DEATH_PENALTIES(false),
        LIMITS(false),
        XP(false),
        SERVER_PERFORMANCE(false),
        PERMISSIONS(false),

        CLIENT_GENERAL(true),
        OVERLAYS(true),
        ACCESSIBILITY(true),
        CLIENT_PERFORMANCE(true);


        private final boolean isClient;

        SettingCategory(boolean isClient) {this.isClient = isClient;}

        public boolean isClient() {return isClient;}
        public String label(){
            return isClient ? name().replace("CLIENT_", "")
                    : name().replace("SERVER_", "");
        }
    }
    public enum SettingGroup{
        //SERVER
        SERVER_GENERAL_MISC(SettingCategory.SERVER_GENERAL),
        SERVER_GENERAL_MULTIPLIERS(SettingCategory.SERVER_GENERAL),

        DEATH_PENALTIES(SettingCategory.DEATH_PENALTIES),

        LIMITS_CAP(SettingCategory.LIMITS),
        LIMIT_LIMITS(SettingCategory.LIMITS),

        XP_BOOL(SettingCategory.XP),
        XP_VALUES(SettingCategory.XP),

        SERVER_PERFORMANCE(SettingCategory.SERVER_PERFORMANCE),

        PERMISSIONS(SettingCategory.PERMISSIONS),

        //CLIENT
        CLIENT_GENERAL_MISC(SettingCategory.CLIENT_GENERAL),
        CLIENT_GENERAL_INVENTORY(SettingCategory.CLIENT_GENERAL),

        OVERLAYS_BOOL(SettingCategory.OVERLAYS),
        OVERLAYS_META(SettingCategory.OVERLAYS),
        OVERLAYS_XP(SettingCategory.OVERLAYS),
        OVERLAYS_LVL(SettingCategory.OVERLAYS),
        OVERLAYS_SKILL(SettingCategory.OVERLAYS),

        ACCESSIBILITY_MISC(SettingCategory.ACCESSIBILITY),
        ACCESSIBILITY_FOV(SettingCategory.ACCESSIBILITY),
        ACCESSIBILITY_SEARCH(SettingCategory.ACCESSIBILITY),

        CLIENT_PERFORMANCE(SettingCategory.CLIENT_PERFORMANCE);

        private final SettingCategory cat;
        public SettingCategory category(){return cat;}
        SettingGroup(SettingCategory cat){this.cat = cat;}
    }

    public enum SettingType { BOOL, INT, FLOAT, COLOR, ENUM}
    public enum SettingTag {NEED_RESTART, EXPERIMENTAL}

    //UI
    public enum ScalePivot {TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT, CENTER}
    public enum TextAlignment {LEFT, CENTER, RIGHT}
    public enum OverlayAnchor {TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT, CENTER}

    public enum BorderType {NONE, INNER, OUTER}
    public enum BackgroundType {NONE, CUT, FULL}
    public enum ScrollBarType {AUTO, HIDDEN, FORCED}


}
