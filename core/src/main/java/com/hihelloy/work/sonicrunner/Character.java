package com.hihelloy.work.sonicrunner;

public enum Character {
    SONIC,
    TAILS,
    KNUCKLES,
    SILVER;

    public String displayName() {
        switch (this) {
            case TAILS: return "TAILS";
            case KNUCKLES: return "KNUCKLES";
            case SILVER: return "SILVER";
            default: return "SONIC";
        }
    }

    public int unlockCost() {
        switch (this) {
            case SONIC: return 0;
            case SILVER: return GameData.SILVER_UNLOCK_COST;
            default: return GameData.CHARACTER_UNLOCK_COST;
        }
    }

    public boolean hasPsychokinesis() {
        return this == SILVER;
    }
}
