package com.tyzsskills.integration.tyzs_lib.ui.records;

public record Dimension(int x, int y, int width, int height, float scale) {
    public Dimension(int x, int y, int width, int height){
        this(x, y, width, height, 1f);
    }
}
