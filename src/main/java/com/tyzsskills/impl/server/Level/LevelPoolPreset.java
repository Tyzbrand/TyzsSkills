package com.tyzsskills.impl.server.Level;

import com.tyzsskills.api.records.LevelData;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.Map;

public class LevelPoolPreset {

    @NotNull
    public static Map<Integer, LevelData> getLevelDataPreset(){
        var map = new LinkedHashMap<Integer, LevelData>();

        map.put(1, new LevelData(200, 2));
        map.put(2, new LevelData(250, 2));
        map.put(3, new LevelData(300, 2));
        map.put(4, new LevelData(350, 6));
        map.put(5, new LevelData(400, 3));
        map.put(6, new LevelData(450, 3));
        map.put(7, new LevelData(500, 3));
        map.put(8, new LevelData(575, 3));
        map.put(9, new LevelData(650, 10));

        map.put(10, new LevelData(725, 4));
        map.put(11, new LevelData(800, 4));
        map.put(12, new LevelData(900, 4));
        map.put(13, new LevelData(1000, 4));
        map.put(14, new LevelData(1100, 12));
        map.put(15, new LevelData(1200, 5));
        map.put(16, new LevelData(1325, 5));
        map.put(17, new LevelData(1450, 5));
        map.put(18, new LevelData(1575, 5));
        map.put(19, new LevelData(1700, 15));

        map.put(20, new LevelData(1850, 6));
        map.put(21, new LevelData(2000, 6));
        map.put(22, new LevelData(2150, 6));
        map.put(23, new LevelData(2300, 6));
        map.put(24, new LevelData(2475, 18));
        map.put(25, new LevelData(2650, 7));
        map.put(26, new LevelData(2825, 7));
        map.put(27, new LevelData(3000, 7));
        map.put(28, new LevelData(3200, 7));
        map.put(29, new LevelData(3400, 22));

        map.put(30, new LevelData(3600, 8));
        map.put(31, new LevelData(3800,8));
        map.put(32, new LevelData(4025, 8));
        map.put(33, new LevelData(4250, 8));
        map.put(34, new LevelData(4475, 26));
        map.put(35, new LevelData(4700, 9));
        map.put(36, new LevelData(4950, 9));
        map.put(37, new LevelData(5200, 9));
        map.put(38, new LevelData(5450, 9));
        map.put(39, new LevelData(5700, 30));

        map.put(40, new LevelData(5975, 11));
        map.put(41, new LevelData(6250, 11));
        map.put(42, new LevelData(6525, 11));
        map.put(43, new LevelData(6825, 11));
        map.put(44, new LevelData(7125, 34));
        map.put(45, new LevelData(7425, 12));
        map.put(46, new LevelData(7750, 12));
        map.put(47, new LevelData(8075, 12));
        map.put(48, new LevelData(8400, 12));
        map.put(49, new LevelData(8750, 38));

        map.put(50, new LevelData(9100, 14));
        map.put(51, new LevelData(9450, 14));
        map.put(52, new LevelData(9825, 14));
        map.put(53, new LevelData(10200, 14));
        map.put(54, new LevelData(10575, 42));
        map.put(55, new LevelData(10975, 15));
        map.put(56, new LevelData(11375, 15));
        map.put(57, new LevelData(11775, 15));
        map.put(58, new LevelData(12200, 15));
        map.put(59, new LevelData(12625, 46));

        map.put(60, new LevelData(13050, 17));
        map.put(61, new LevelData(13500, 17));
        map.put(62, new LevelData(13950, 17));
        map.put(63, new LevelData(14400, 17));
        map.put(64, new LevelData(14875, 50));
        map.put(65, new LevelData(15350, 18));
        map.put(66, new LevelData(15825, 18));
        map.put(67, new LevelData(16325, 18));
        map.put(68, new LevelData(16825, 18));
        map.put(69, new LevelData(17325, 55));

        map.put(70, new LevelData(17850, 20));
        map.put(71, new LevelData(18375, 20));
        map.put(72, new LevelData(18900, 20));
        map.put(73, new LevelData(19450, 20));
        map.put(74, new LevelData(20000, 60));

        map.put(-1, new LevelData(20000, 30));

        return map;
    }


}
