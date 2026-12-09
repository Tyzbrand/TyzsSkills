package com.tyzsskills.api.records;

import com.google.gson.JsonObject;
import com.google.gson.JsonSerializer;
import com.tyzsskills.api.tools.FormatTools;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.ArrayList;
import java.util.List;

public record SpellProperty(String key, String spellId, List<Integer> prices, float baseValue, List<Float> values, String displayName, String description, String unit) {
    public SpellProperty {
        prices = prices == null ? List.of() : List.copyOf(prices);
        values = values == null ? List.of() : List.copyOf(values);
    }

    public SpellProperty(String key, List<Integer> prices, float baseValue, List<Float> values, String displayName, String description, String unit){
        this(key, null, prices, baseValue, values, displayName, description, unit);
    }

    public SpellProperty withSpellId(String spellId) {
        if(this.spellId != null && this.spellId.equalsIgnoreCase(spellId)) return this;
        return new SpellProperty(
                key, spellId, prices, baseValue, values,
                displayName, description, unit
        );
    }

    public String spellId(){
        if(spellId == null) throw new IllegalStateException("Property with missing spell Id.");
        return spellId;
    }

    public String getFullId() {
        return spellId() + ":" + key;
    }

    public float getValue(int lvl){
        if(lvl <= 0 || values.isEmpty()) return baseValue;

        var index = lvl - 1;
        if(index >= values.size()) return values.getLast();

        return values.get(index);
    }

    public int getPrice(int lvl){
        if(lvl <= 0 || prices.isEmpty()) return Integer.MAX_VALUE;

        var index = lvl - 1;
        if(index >= prices.size()) return prices.getLast();

        return prices.get(index);
    }

    public int getMaximumLevel(){return Math.min(values.size(), prices.size());}

    //region COOLDOWN
    public static final String COOLDOWN_KEY = "cooldown";
    public boolean isCooldown(){return key.equalsIgnoreCase(COOLDOWN_KEY);}
    public MutableComponent getFormatedCooldown(float value){
        if(!isCooldown()) return Component.literal("Not a Cooldown.");

        var decoupledTime = FormatTools.decoupledTime((int)value);
        var root = Component.empty();

        if(decoupledTime.hours() > 0)
            root.append(Component.literal(" " + decoupledTime.hours()))
                    .append(Component.translatable("skill.tyzs_skills.unit.hours"));

        if(decoupledTime.minutes() > 0)
            root.append(Component.literal(" " + decoupledTime.minutes()))
                    .append(Component.translatable("skill.tyzs_skills.unit.minutes"));

        if(decoupledTime.seconds() > 0 || (decoupledTime.hours() <= 0 && decoupledTime.minutes() <= 0))
            root.append(Component.literal(" " + decoupledTime.seconds()))
                    .append(Component.translatable("skill.tyzs_skills.unit.seconds"));

        return root.withStyle(ChatFormatting.GREEN);
    }
    //endregion

    //region NETWORK
    public void writeToBuffer(FriendlyByteBuf buffer){
        buffer.writeUtf(key);
        buffer.writeUtf(spellId());
        buffer.writeFloat(baseValue);

        buffer.writeCollection(prices, FriendlyByteBuf::writeInt);
        buffer.writeCollection(values, FriendlyByteBuf::writeFloat);

        buffer.writeUtf(displayName);
        buffer.writeUtf(description);
        buffer.writeUtf(unit);
    }

    public static SpellProperty readFromBuffer(FriendlyByteBuf buffer){
        var readKey = buffer.readUtf();
        var readSkillId = buffer.readUtf();
        var readBaseValue = buffer.readFloat();

        var readPrices = buffer.readCollection(ArrayList::new, FriendlyByteBuf::readInt);
        var readValues = buffer.readCollection(ArrayList::new, FriendlyByteBuf::readFloat);

        var readDisplayName = buffer.readUtf();
        var readDescription = buffer.readUtf();
        var readUnit = buffer.readUtf();

        return new SpellProperty(readKey, readSkillId, readPrices, readBaseValue, readValues, readDisplayName, readDescription, readUnit);
    }
    //endregion

    //region JSON
    public static final JsonSerializer<SpellProperty> SERIALIZER = (src, typeOfSrc, ctx) -> {
        var obj = new JsonObject();
        obj.addProperty("key", src.key());
        obj.add("prices", ctx.serialize(src.prices()));
        obj.addProperty("baseValue", src.baseValue());
        obj.add("values", ctx.serialize(src.values()));
        obj.addProperty("displayName", src.displayName());
        obj.addProperty("description", src.description());
        obj.addProperty("unit", src.unit());
        return obj;
    };
    //endregion
}
