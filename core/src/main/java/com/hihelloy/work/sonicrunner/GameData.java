package com.hihelloy.work.sonicrunner;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

public final class GameData {

    private static final String PREFS_NAME = "sonic-runner-save";
    private static final String RINGS_KEY = "rings";
    private static final String EXTRA_LIVES_KEY = "extra-lives";
    private static final String UNLOCK_KEY_PREFIX = "unlocked-";

    public static final int CHARACTER_UNLOCK_COST = 200;
    public static final int SILVER_UNLOCK_COST = 300;
    public static final int CHILI_DOG_COST = 100;

    private GameData() {
    }

    private static Preferences prefs() {
        return Gdx.app.getPreferences(PREFS_NAME);
    }

    public static void flush() {
        prefs().flush();
    }

    public static int getRings() {
        return prefs().getInteger(RINGS_KEY, 0);
    }

    public static void addRings(int amount) {
        Preferences p = prefs();
        int updated = Math.max(0, p.getInteger(RINGS_KEY, 0) + amount);
        p.putInteger(RINGS_KEY, updated);
        p.flush();
    }

    public static boolean spendRings(int amount) {
        Preferences p = prefs();
        int current = p.getInteger(RINGS_KEY, 0);
        if (current < amount) return false;
        p.putInteger(RINGS_KEY, current - amount);
        p.flush();
        return true;
    }

    public static boolean isUnlocked(Character character) {
        if (character == Character.SONIC) return true;
        return prefs().getBoolean(UNLOCK_KEY_PREFIX + character.name(), false);
    }

    public static void unlock(Character character) {
        Preferences p = prefs();
        p.putBoolean(UNLOCK_KEY_PREFIX + character.name(), true);
        p.flush();
    }

    public static int getExtraLives() {
        return prefs().getInteger(EXTRA_LIVES_KEY, 0);
    }

    public static void addExtraLife() {
        Preferences p = prefs();
        p.putInteger(EXTRA_LIVES_KEY, p.getInteger(EXTRA_LIVES_KEY, 0) + 1);
        p.flush();
    }

    public static boolean consumeExtraLife() {
        Preferences p = prefs();
        int current = p.getInteger(EXTRA_LIVES_KEY, 0);
        if (current <= 0) return false;
        p.putInteger(EXTRA_LIVES_KEY, current - 1);
        p.flush();
        return true;
    }
}
