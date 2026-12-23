package com.tyzsskills.integration.tyzs_lib.settings;

import com.tyzsskills.api.Enums;
import com.tyzsskills.api.records.SettingMeta;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Objects;

public abstract sealed class Setting<T, S extends Setting<T, S>> permits IntSetting, BoolSetting, FloatSetting, ColorSetting, EnumSetting {
    private final SettingMeta meta;
    private final Enums.SettingType type;
    private final T defaultValue;
    private volatile T value;

    protected String comment = "";
    @SuppressWarnings("unchecked")
    public final S withComment(String comment){this.comment = comment; return (S)this;}

    public Setting(@NotNull SettingMeta meta, Enums.SettingType type, @NotNull T defaultValue) {
        this.meta = meta;
        this.type = type;
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }

    public @NotNull String range() {
        return String.format("default: %s", getDefault());
    }

    public final @NotNull SettingMeta meta() {return meta;}
    public final @NotNull T getDefault() {return defaultValue;}

    public final boolean isDefault(){return Objects.equals(value, defaultValue);}
    public final Enums.SettingType type(){return type;}
    public final @NotNull String comment(){return comment;}

    public boolean is(Enums.SettingTag tag){return meta.tags().contains(tag);}
    public boolean isClient(){return meta.group().category().isClient();}
    public Enums.SettingCategory category(){return meta.group().category();}
    public Enums.SettingGroup group(){return meta.group();}
    public final @NotNull String key(){return meta.key();}

    @SuppressWarnings("unchecked")
    public S withTags(Enums.SettingTag... tags){
        meta.tags().addAll(Arrays.stream(tags).toList()); return (S)this;
    }

    public void set(@NotNull T value){this.value = validate(value);}
    public @NotNull T get() {return value;}
    public final void reset(){set(defaultValue);}
    public @NotNull String serialize(){return String.valueOf(get());}

    protected abstract @NotNull T validate(@NotNull T raw);

    protected abstract void parse(@NotNull String raw);
    public final void safeParse(@NotNull String raw){
        try{parse(raw);}
        catch (Exception ex){throw new IllegalStateException("Unable to parse setting with key: " + meta.key(), ex);}
    }

    public abstract S buildCopy();
    public S copy(){
        var copy = buildCopy();
        copy.set(get());
        copy.withComment(comment());
        return copy;
    }
}
