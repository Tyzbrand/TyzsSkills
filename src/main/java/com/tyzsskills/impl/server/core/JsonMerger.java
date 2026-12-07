package com.tyzsskills.impl.server.core;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.tyzsskills.api.tools.JsonLoadTools;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;

@ApiStatus.Internal
public class JsonMerger {
    public static @NotNull JsonArray mergeArrayByKey(@NotNull JsonArray baseArray, @NotNull JsonArray overrideArray, @NotNull String keyField){
        var map = new LinkedHashMap<String, JsonObject>();

        for(var entry : baseArray){
            if(!entry.isJsonObject()) continue;
            var obj = entry.getAsJsonObject();
            var key = JsonLoadTools.getSafeElement(obj, keyField, JsonPrimitive::getAsString);

            if(key == null) continue;
            key = key.toLowerCase();

            map.put(key, obj.deepCopy());
        }

        for(var entry : overrideArray){
            if(!entry.isJsonObject()) continue;

            var obj = entry.getAsJsonObject();
            var key = JsonLoadTools.getSafeElement(obj, keyField, JsonPrimitive::getAsString);

            if(key == null) continue;
            key = key.toLowerCase();

            if (map.containsKey(key)) map.put(key, shallowMerge(map.get(key), obj));
            else map.put(key, obj.deepCopy());
        }

        var result = new JsonArray();
        for(var obj : map.values()) result.add(obj);
        return result;
    }

    public static @NotNull JsonObject mergeSkill(@NotNull JsonObject defaultSkill, @NotNull JsonObject customSkill){
        var merged = shallowMerge(defaultSkill, customSkill);

        if(isObject(defaultSkill, "config") && isObject(customSkill, "config")) {
            merged.add("config", shallowMerge(
                    defaultSkill.getAsJsonObject("config"),
                    customSkill.getAsJsonObject("config")
            ));
        }

        if(isObject(defaultSkill, "customValues") && isObject(customSkill, "customValues")) {
            var mergedValues = defaultSkill.getAsJsonObject("customValues").deepCopy();
            var customValues = customSkill.getAsJsonObject("customValues");

            for(var entry : customValues.entrySet()) {
                var valKey = entry.getKey();
                if (entry.getValue().isJsonObject() && isObject(mergedValues, valKey)) {
                    mergedValues.add(valKey, shallowMerge(mergedValues.getAsJsonObject(valKey), entry.getValue().getAsJsonObject()));
                }
                else mergedValues.add(valKey, entry.getValue().deepCopy());
            }
            merged.add("customValues", mergedValues);
        }

        if(isArray(defaultSkill, "modifiers") && isArray(customSkill, "modifiers")) {
            merged.add("modifiers", mergeArrayByKey(defaultSkill.getAsJsonArray("modifiers"),
                    customSkill.getAsJsonArray("modifiers"), "attribute"));
        }
        return merged;
    }

    public static @NotNull JsonObject mergeSpell(@NotNull JsonObject defaultSpell, @NotNull JsonObject customSpell) {
        var merged = shallowMerge(defaultSpell, customSpell);

        if(isArray(defaultSpell, "properties") && isArray(customSpell, "properties")) {
            merged.add("properties", mergeArrayByKey(defaultSpell.getAsJsonArray("properties"),
                    customSpell.getAsJsonArray("properties"), "key"));
        }
        return merged;
    }

    public static @NotNull JsonObject mergeData(@NotNull JsonObject defaultData, @NotNull JsonObject customData) {
        var merged = defaultData.deepCopy();

        for(var entry : customData.entrySet()) {
            var key = entry.getKey();
            var customVal = entry.getValue();

            if(customVal.isJsonObject() && isObject(merged, key)) merged.add(key, shallowMerge(merged.getAsJsonObject(key), customVal.getAsJsonObject()));
            else merged.add(key, customVal.deepCopy());
        }
        return merged;
    }

    //Utils
    private static @NotNull JsonObject shallowMerge(@NotNull JsonObject base, @NotNull JsonObject override){
        var result = base.deepCopy();
        for(var entry : override.entrySet()) result.add(entry.getKey(), entry.getValue().deepCopy());
        return result;
    }
    private static boolean isObject(@NotNull JsonObject parent, @NotNull String key) {
        return parent.has(key) && parent.get(key).isJsonObject();
    }
    private static boolean isArray(@NotNull JsonObject parent, @NotNull String key) {
        return parent.has(key) && parent.get(key).isJsonArray();
    }
}
