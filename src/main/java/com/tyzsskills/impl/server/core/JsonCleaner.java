package com.tyzsskills.impl.server.core;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.tyzsskills.Settings;
import com.tyzsskills.api.tools.JsonLoadTools;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;

@ApiStatus.Internal
public class JsonCleaner {
    public static @Nullable JsonObject cleanSkill(@NotNull JsonObject defaultSkill, @NotNull JsonObject customSkill) {
        if(isLocked(customSkill)) return null;

        var cleaned = new JsonObject();
        if(customSkill.has("id")) cleaned.add("id", customSkill.get("id").deepCopy());

        for(var entry : customSkill.entrySet()) {
            var key = entry.getKey();
            var customVal = entry.getValue();

            if(key.equals("id")) continue;

            if(!defaultSkill.has(key)) {
                cleaned.add(key, customVal.deepCopy());
                continue;
            }

            var defaultVal = defaultSkill.get(key);

            if(key.equals("config") && customVal.isJsonObject() && defaultVal.isJsonObject()) {
                var cleanedConfig = cleanShallowObject(defaultVal.getAsJsonObject(), customVal.getAsJsonObject());
                if(!cleanedConfig.isEmpty()) cleaned.add("config", cleanedConfig);
                continue;
            }

            if(key.equals("customValues") && customVal.isJsonObject() && defaultVal.isJsonObject()) {
                var cleanedValues = cleanCustomValues(defaultVal.getAsJsonObject(), customVal.getAsJsonObject());
                if(!cleanedValues.isEmpty()) cleaned.add("customValues", cleanedValues);
                continue;
            }

            if(key.equals("modifiers") && customVal.isJsonArray() && defaultVal.isJsonArray()) {
                var cleanedMods = cleanArrayByKey(defaultVal.getAsJsonArray(), customVal.getAsJsonArray(), "attribute");
                if(!cleanedMods.isEmpty()) cleaned.add("modifiers", cleanedMods);
                continue;
            }

            if (!customVal.equals(defaultVal)) cleaned.add(key, customVal.deepCopy());
        }
        return cleaned;
    }

    public static @Nullable JsonObject cleanSpell(@NotNull JsonObject defaultSpell, @NotNull JsonObject customSpell) {
        if(isLocked(customSpell)) return null;

        var cleaned = new JsonObject();
        if(customSpell.has("id")) cleaned.add("id", customSpell.get("id").deepCopy());

        for(var entry : customSpell.entrySet()) {
            var key = entry.getKey();
            var customVal = entry.getValue();

            if(key.equals("id")) continue;

            if(!defaultSpell.has(key)) {
                cleaned.add(key, customVal.deepCopy());
                continue;
            }

            var defaultVal = defaultSpell.get(key);

            if(key.equals("properties") && customVal.isJsonArray() && defaultVal.isJsonArray()) {
                var cleanedProps = cleanArrayByKey(defaultVal.getAsJsonArray(), customVal.getAsJsonArray(), "key");
                if(!cleanedProps.isEmpty()) cleaned.add("properties", cleanedProps);
                continue;
            }

            if(!customVal.equals(defaultVal)) cleaned.add(key, customVal.deepCopy());
        }
        return cleaned;
    }

    public static @Nullable JsonObject cleanData(@NotNull JsonObject defaultData, @NotNull JsonObject customData) {
        if(isLocked(customData)) return null;

        var cleaned = new JsonObject();
        if(customData.has("behavior")) cleaned.add("behavior", customData.get("behavior").deepCopy());

        for(var entry : customData.entrySet()) {
            var key = entry.getKey();
            if(key.equals("behavior")) continue;

            var customVal = entry.getValue();
            if(!defaultData.has(key)) {
                cleaned.add(key, customVal.deepCopy());
                continue;
            }

            var defaultVal = defaultData.get(key);
            if(customVal.isJsonObject() && defaultVal.isJsonObject()) {
                var cleanedInner = cleanShallowObject(defaultVal.getAsJsonObject(), customVal.getAsJsonObject());
                if(!cleanedInner.isEmpty()) cleaned.add(key, cleanedInner);
                continue;
            }

            if(!customVal.equals(defaultVal)) cleaned.add(key, customVal.deepCopy());
        }
        return cleaned;
    }

    public static @Nullable JsonObject cleanCategories(@NotNull JsonObject defaultObj, @NotNull JsonObject customObj) {
        if(isLocked(customObj)) return null;

        var cleaned = new JsonObject();
        if(customObj.has("behavior")) cleaned.add("behavior", customObj.get("behavior").deepCopy());

        if(customObj.has("categories") && customObj.get("categories").isJsonArray()
                && defaultObj.has("categories") && defaultObj.get("categories").isJsonArray()) {

            var cleanedCats = cleanArrayByKey(defaultObj.getAsJsonArray("categories"),
                    customObj.getAsJsonArray("categories"), "id");

            if(!cleanedCats.isEmpty()) cleaned.add("categories", cleanedCats);
        }
        return cleaned;
    }

    //Utils
    private static boolean isLocked(@NotNull JsonObject obj) {
        if (!Settings.Server.AUTO_CLEAN_FILES.get()) return true;
        var lock = JsonLoadTools.getSafeElement(obj, "lock", JsonPrimitive::getAsBoolean);
        return lock != null && lock;
    }
    private static @NotNull JsonObject cleanShallowObject(@NotNull JsonObject defaultObj, @NotNull JsonObject customObj) {
        var result = new JsonObject();
        for(var entry : customObj.entrySet()) {
            var key = entry.getKey();
            var val = entry.getValue();

            if(!defaultObj.has(key) || !val.equals(defaultObj.get(key))) result.add(key, val.deepCopy());
        }
        return result;
    }
    private static @NotNull JsonObject cleanCustomValues(@NotNull JsonObject defaultValues, @NotNull JsonObject customValues) {
        var result = new JsonObject();
        for(var entry : customValues.entrySet()) {
            var valKey = entry.getKey();
            var customEntry = entry.getValue();

            if(!defaultValues.has(valKey) || !customEntry.isJsonObject() || !defaultValues.get(valKey).isJsonObject()) {
                result.add(valKey, customEntry.deepCopy());
                continue;
            }

            var cleanedInner = cleanShallowObject(defaultValues.getAsJsonObject(valKey), customEntry.getAsJsonObject());
            if(!cleanedInner.isEmpty()) result.add(valKey, cleanedInner);
        }
        return result;
    }
    private static @NotNull JsonArray cleanArrayByKey(@NotNull JsonArray defaultArray, @NotNull JsonArray customArray, @NotNull String keyField) {
        var defaultMap = new LinkedHashMap<String, JsonObject>();
        for(var entry : defaultArray) {
            if(!entry.isJsonObject()) continue;

            var obj = entry.getAsJsonObject();
            var key = JsonLoadTools.getSafeElement(obj, keyField, JsonPrimitive::getAsString);

            if (key != null) defaultMap.put(key.toLowerCase(), obj);
        }

        var result = new JsonArray();
        for(var entry : customArray) {
            if(!entry.isJsonObject()) continue;

            var customObj = entry.getAsJsonObject();
            var key = JsonLoadTools.getSafeElement(customObj, keyField, JsonPrimitive::getAsString);

            if(key == null) continue;

            var defaultObj = defaultMap.get(key.toLowerCase());
            if(defaultObj == null) {
                result.add(customObj.deepCopy());
                continue;
            }

            var diff = cleanShallowObject(defaultObj, customObj);
            if(!diff.isEmpty()) {
                var item = new JsonObject();
                item.add(keyField, customObj.get(keyField).deepCopy());

                for(var diffEntry : diff.entrySet()) item.add(diffEntry.getKey(), diffEntry.getValue());

                result.add(item);
            }
        }
        return result;
    }
}
