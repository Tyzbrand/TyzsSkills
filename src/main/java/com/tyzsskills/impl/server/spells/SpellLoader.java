package com.tyzsskills.impl.server.spells;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.tyzsskills.api.records.SpellProperty;
import com.tyzsskills.api.tools.JsonLoadTools;
import com.tyzsskills.impl.server.core.ErrorManager;
import com.tyzsskills.impl.server.core.JsonCleaner;
import com.tyzsskills.impl.server.core.JsonMerger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SpellLoader {
    private final static Map<String, JsonObject> spellQueue = new HashMap<>();

    public static @Nullable JsonObject preloadSpell(JsonObject source, @NotNull String filename, boolean isDefault) {
        if (source == null) {
            ErrorManager.registerCompError(filename, "file is empty", false);
            return null;
        }

        var id = JsonLoadTools.resolveId(source, filename);
        if (id == null) {
            ErrorManager.registerCompError(filename, "invalid id", false);
            return null;
        }

        if(isDefault) {
            spellQueue.putIfAbsent(id, source);
            return null;
        }

        if(!spellQueue.containsKey(id)) {
            ErrorManager.registerCompError(filename, "unable to find the spell to overwrite", false);
            return null;
        }

        var originalSnapshot = source.deepCopy();
        var defaultSpell = spellQueue.get(id);
        var cleaned = JsonCleaner.cleanSpell(defaultSpell, source);
        var effectiveCustom = cleaned != null ? cleaned : source;

        spellQueue.put(id, JsonMerger.mergeSpell(defaultSpell, effectiveCustom));

        return (cleaned != null && !cleaned.equals(originalSnapshot)) ? cleaned : null;
    }

    public static void finalizePreloading() {
        for (var kvp : spellQueue.entrySet()) loadSpell(kvp.getKey(), kvp.getValue());
        spellQueue.clear();
    }

    private static void loadSpell(String id, JsonObject source){
        Boolean state = JsonLoadTools.getSafeElement(source, "active", JsonPrimitive::getAsBoolean);
        if(state == null) state = true;
        else if (!state) return;

        Integer price = JsonLoadTools.getSafeElement(source, "price", JsonPrimitive::getAsInt);
        if(price == null) {ErrorManager.registerCompError(id, "invalid price structure", false);return;}

        String icon = JsonLoadTools.getSafeElement(source, "icon", JsonPrimitive::getAsString);
        if(icon == null) icon = "tyzs_skills:textures/gui/spells/default.png";

        String displayName = JsonLoadTools.getSafeElement(source, "displayName", JsonPrimitive::getAsString);
        if(displayName == null) displayName = "Unknown spell";

        String description = JsonLoadTools.getSafeElement(source, "description", JsonPrimitive::getAsString);
        if(description == null) description = "Missing description";


        if(!source.has("properties") || !source.get("properties").isJsonArray()) {
            ErrorManager.registerCompError(id, "invalid properties structure", false);
            return;
        }

        var properties = new ArrayList<SpellProperty>();
        boolean hasCooldown = false;

        var propertiesArray = source.getAsJsonArray("properties");
        for(var property : propertiesArray){
            if(!property.isJsonObject()) {ErrorManager.registerCompError(id, "invalid property structure", false); continue;}

            var obj = property.getAsJsonObject();

            String key = JsonLoadTools.getSafeElement(obj, "key", JsonPrimitive::getAsString);
            if(key == null) continue;
            if(key.equalsIgnoreCase(SpellProperty.COOLDOWN_KEY)) hasCooldown = true;

            Float baseValue = JsonLoadTools.getSafeElement(obj, "baseValue", JsonPrimitive::getAsFloat);
            if(baseValue == null) baseValue = 0f;

            List<Integer> prices = JsonLoadTools.getSafeList(obj, "prices", JsonElement::getAsInt);
            if(prices == null) {
                ErrorManager.registerPropertyError(id, key, "invalid price structure", false);
                continue;
            }

            List<Float> values = JsonLoadTools.getSafeList(obj, "values", JsonElement::getAsFloat);
            if(values == null || values.size() < prices.size()) {
                ErrorManager.registerPropertyError(id, key, "invalid values structure", false);
                continue;
            }

            String propDisplayName = JsonLoadTools.getSafeElement(obj, "displayName", JsonPrimitive::getAsString);
            if(propDisplayName == null) propDisplayName = "Unknown property";

            String propDescription = JsonLoadTools.getSafeElement(obj, "description", JsonPrimitive::getAsString);
            if(propDescription == null) propDescription = "Missing description";

            String propUnit = JsonLoadTools.getSafeElement(obj, "unit", JsonPrimitive::getAsString);
            if(propUnit == null) propUnit = "";

            properties.add(new SpellProperty(key, id, prices, baseValue, values, propDisplayName, propDescription, propUnit));
        }
        if(!hasCooldown) {
            ErrorManager.registerCompError(id, "missing cooldown property", false);
            return;
        }

        SpellManager.registerSpell(new Spell(true, id, price, icon, displayName, description, properties));
    }
}
