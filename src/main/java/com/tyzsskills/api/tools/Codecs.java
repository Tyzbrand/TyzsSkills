package com.tyzsskills.api.tools;

import com.mojang.serialization.Codec;
import com.tyzsskills.api.records.Cooldown;

import java.util.Map;

public class Codecs {
    //RAWS
    public static final Codec<Map<String, Integer>> STRING_INT_MAP = Codec.unboundedMap(Codec.STRING, Codec.INT);
    public static final Codec<Map<String, Cooldown>> STRING_COOLDOWN_MAP = Codec.unboundedMap(Codec.STRING, Cooldown.CODEC);

    //PRIMITIVES
    public static final Codec<Integer> INT_AS_STRING = Codec.STRING.xmap(Integer::parseInt, String::valueOf);

    //SPECIFICS
    public static final Codec<Map<Integer, String>> INT_STRING_MAP = Codec.unboundedMap(INT_AS_STRING, Codec.STRING);
}
