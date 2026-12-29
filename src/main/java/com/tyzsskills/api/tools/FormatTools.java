package com.tyzsskills.api.tools;

import org.jetbrains.annotations.NotNull;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

public class FormatTools {
    private static final StringBuilder SB = new StringBuilder();

    public static String defaultFloat(float value){
        return FORMATER.get().format(value);
    }
    public static String bigFloat(float value){
        float absValue = Math.abs(value);

        if(absValue >= 1_000_000_000f){return FORMATER.get().format(value / 1_000_000_000f) + "B";}
        if (absValue >= 1_000_000f) {return FORMATER.get().format(value / 1_000_000f) + "M";}
        if (absValue >= 10_000f) {return FORMATER.get().format(value / 1_000f) + "k";}
        return FORMATER.get().format(value);
    }

    public static String timer(long totalSeconds) {
        if(totalSeconds < 0) return "--:--";

        var hours = totalSeconds / 3600;
        var minutes = (totalSeconds % 3600) / 60;
        var seconds = totalSeconds % 60;

        if(hours <= 0) return String.format("%02d:%02d", minutes, seconds);
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }

    public record DecoupledTime(int hours, int minutes, int seconds){ public static final DecoupledTime EMPTY = new DecoupledTime(0, 0, 0);}
    public static DecoupledTime decoupledTime(int totalSeconds){
        if(totalSeconds < 0) return DecoupledTime.EMPTY;

        var hours = totalSeconds / 3600;
        var mins = (totalSeconds % 3600) / 60;
        var secs = totalSeconds % 60;

        return new DecoupledTime(hours, mins, secs);
    }

    public static String title(@NotNull String source){
        SB.setLength(0);

        source = source.replace("_", " ");
        source = source.replace("-", " ");

       var capitalize = true;

       for(var c : source.toCharArray()){
           if(Character.isWhitespace(c)){
               capitalize = true;
               SB.append(c);
           }
           else{
               SB.append(capitalize ? Character.toUpperCase(c) : c);
               capitalize = false;
           }
       }

        return SB.toString();
    }

    private static final ThreadLocal<DecimalFormat> FORMATER = ThreadLocal.withInitial(() -> {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setDecimalSeparator('.');

        DecimalFormat format = new DecimalFormat("0.#", symbols);
        format.setRoundingMode(RoundingMode.DOWN);
        return format;
    });
}
