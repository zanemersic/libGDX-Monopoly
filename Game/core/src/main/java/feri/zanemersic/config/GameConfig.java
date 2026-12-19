package feri.zanemersic.config;

import feri.zanemersic.assets.RegionNames;

public class GameConfig {
    public static final float WORLD_WIDTH = 1920f;
    public static final float WORLD_HEIGHT = 1080f;
    public static final int PLAYER_HEALTH_START = 100;
    public static final int TROPHY_COST = 40;
    public static final int START_MONEY = 100;

    public static final String[] BOARD_LAYOUT = {
        RegionNames.START_TILE,              // 0  kot spodaj levo
        RegionNames.PROPERTY_UNOWNED_TILE,   // 1
        RegionNames.MONEY_TILE,              // 2
        RegionNames.PROPERTY_UNOWNED_TILE,   // 3
        RegionNames.FEE_TILE,                // 4
        RegionNames.PROPERTY_UNOWNED_TILE,   // 5
        RegionNames.SKIP_TILE,               // 6
        RegionNames.JAIL_TILE,               // 7  kot spodaj desno

        RegionNames.PROPERTY_UNOWNED_TILE,   // 8
        RegionNames.TREASURE_TILE,           // 9
        RegionNames.PROPERTY_UNOWNED_TILE,   // 10
        RegionNames.ROBBERY_TILE,            // 11
        RegionNames.PROPERTY_UNOWNED_TILE,   // 12
        RegionNames.SHIELD_TILE,             // 13
        RegionNames.TROPHY_TILE,             // 14 kot zgoraj desno

        RegionNames.PROPERTY_UNOWNED_TILE,   // 15
        RegionNames.SWITCH_TILE,             // 16
        RegionNames.PROPERTY_UNOWNED_TILE,   // 17
        RegionNames.MONEY_TILE,              // 18
        RegionNames.PROPERTY_UNOWNED_TILE,   // 19
        RegionNames.DESTROY_TILE,            // 20
        RegionNames.BANK_TILE,               // 21 kot zgoraj levo

        RegionNames.PROPERTY_UNOWNED_TILE,   // 22
        RegionNames.BLANK_TILE,              // 23
        RegionNames.PROPERTY_UNOWNED_TILE,   // 24
        RegionNames.FEE_TILE,                // 25
        RegionNames.PROPERTY_UNOWNED_TILE,   // 26
        RegionNames.TREASURE_TILE            // 27
    };

    public static final int MIN_PLAYERS = 2;
    public static final int MAX_PLAYERS = 4;

    public static final String[] BACKGROUNDS = {
        RegionNames.BACKGROUND_3,   // lighthouse-cove
        RegionNames.BACKGROUND_2,   // lantern-market
        RegionNames.BACKGROUND_1    // glasshouse-gardens
    };
    public static final String[] BACKGROUND_NAMES = { "HARBOR", "MARKET", "GARDENS" };

}
