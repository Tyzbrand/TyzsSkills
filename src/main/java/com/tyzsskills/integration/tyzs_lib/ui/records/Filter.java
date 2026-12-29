package com.tyzsskills.integration.tyzs_lib.ui.records;

import java.util.function.Predicate;
import java.util.regex.Pattern;

public record Filter(Predicate<String> filter) {

    private static final Pattern INT_PATTERN = Pattern.compile("^-?\\d*$");
    private static final Pattern FLOAT_PATTERN = Pattern.compile("^-?\\d*(\\.\\d*)?$");
    private static final Pattern COLOR_PATTERN = Pattern.compile("^#?[0-9a-fA-F]{0,8}$");

    public static Filter character(Predicate<Character> filter){
        return new Filter(txt -> txt.chars().allMatch(c -> filter.test((char)c)));
    }

    public static Filter word(Predicate<String> filter){
        return new Filter(filter);
    }

    public static Filter maxChars(int maxChars){return new Filter(txt -> txt.length() <= maxChars);}

    public static Filter regex(String reg){
        var pattern = Pattern.compile(reg);
        return new Filter(txt -> pattern.matcher(txt).matches());
    }

    public static Filter isInteger(){
        return new Filter(txt -> {
            if(!INT_PATTERN.matcher(txt).matches()) return false;
            if(txt.isEmpty() || txt.equals("-")) return true;

            try {Integer.parseInt(txt); return true;}
            catch (NumberFormatException ex) {return false;}
        });
    }

    public static Filter isFloat(){
        return new Filter(txt -> {
            if(!FLOAT_PATTERN.matcher(txt).matches()) return false;
            if(txt.isEmpty() || txt.equals("-") || txt.equals(".") || txt.equals("-.")) return true;

            try {
                var value = Float.parseFloat(txt);
                return !Float.isInfinite(value) && !Float.isNaN(value);
            }
            catch (NumberFormatException ex) {return false;}
        });
    }

    public static Filter isColor(){
        return new Filter(txt -> COLOR_PATTERN.matcher(txt).matches());
    }


}
