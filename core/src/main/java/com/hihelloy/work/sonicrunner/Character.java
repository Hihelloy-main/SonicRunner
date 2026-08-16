package com.hihelloy.work.sonicrunner;

/** The playable characters, cycled through by {@link CharacterSwitcher}. */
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

    /** Ring cost to unlock this character. Sonic is always free (0). */
    public int unlockCost() {
        switch (this) {
            case SONIC: return 0;
            case SILVER: return GameData.SILVER_UNLOCK_COST;
            default: return GameData.CHARACTER_UNLOCK_COST;
        }
    }

    /** Only Silver can fly (double-jump) and use telekinesis. */
    public boolean hasPsychokinesis() {
        return this == SILVER;
    }
}
