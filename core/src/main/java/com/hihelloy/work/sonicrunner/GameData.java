package com.hihelloy.work.sonicrunner;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

/**
 * Wrapper around the platform Preferences store for everything that should
 * survive closing the app / logging out: the persistent ring wallet, which
 * characters are unlocked, and how many spare lives (from the Chili Dog
 * item) are banked. Preferences are backed by native storage on every
 * libGDX platform (including browser localStorage on the web build), so
 * this is genuinely persistent everywhere, not just within a session.
 */
public final class GameData {

    private static final String PREFS_NAME = "sonic-runner-save";
    private static final String RINGS_KEY = "rings";
    private static final String EXTRA_LIVES_KEY = "extra-lives";
    private static final String UNLOCK_KEY_PREFIX = "unlocked-";

    /** Ring cost to unlock Tails or Knuckles. Sonic is always free. */
    public static final int CHARACTER_UNLOCK_COST = 200;
    /** Ring cost to unlock Silver, who flies and has telekinesis. */
    public static final int SILVER_UNLOCK_COST = 300;
    /** Ring cost for a Chili Dog (one extra life). */
    public static final int CHILI_DOG_COST = 100;

    private GameData() {
    }

    private static Preferences prefs() {
        return Gdx.app.getPreferences(PREFS_NAME);
    }

    /**
     * Forces any pending writes to persistent storage. Every mutation below
     * already flushes on its own, but this is called defensively on
     * lifecycle events (losing focus, backgrounding, a browser tab going
     * hidden) as a second safety net -- important on the web build, where
     * there's no guarantee of a clean shutdown before the tab just closes.
     */
    public static void flush() {
        prefs().flush();
    }

    // --- Ring wallet ---------------------------------------------------

    public static int getRings() {
        return prefs().getInteger(RINGS_KEY, 0);
    }

    /** Adds (or, with a negative amount, subtracts) rings, clamped at zero. */
    public static void addRings(int amount) {
        Preferences p = prefs();
        int updated = Math.max(0, p.getInteger(RINGS_KEY, 0) + amount);
        p.putInteger(RINGS_KEY, updated);
        p.flush();
    }

    /** Spends rings if there are enough; returns whether the purchase went through. */
    public static boolean spendRings(int amount) {
        Preferences p = prefs();
        int current = p.getInteger(RINGS_KEY, 0);
        if (current < amount) return false;
        p.putInteger(RINGS_KEY, current - amount);
        p.flush();
        return true;
    }

    // --- Character unlocks ----------------------------------------------

    public static boolean isUnlocked(Character character) {
        if (character == Character.SONIC) return true;
        return prefs().getBoolean(UNLOCK_KEY_PREFIX + character.name(), false);
    }

    public static void unlock(Character character) {
        Preferences p = prefs();
        p.putBoolean(UNLOCK_KEY_PREFIX + character.name(), true);
        p.flush();
    }

    // --- Extra lives (Chili Dog) -----------------------------------------

    public static int getExtraLives() {
        return prefs().getInteger(EXTRA_LIVES_KEY, 0);
    }

    public static void addExtraLife() {
        Preferences p = prefs();
        p.putInteger(EXTRA_LIVES_KEY, p.getInteger(EXTRA_LIVES_KEY, 0) + 1);
        p.flush();
    }

    /** Consumes one extra life if available; returns whether one was consumed. */
    public static boolean consumeExtraLife() {
        Preferences p = prefs();
        int current = p.getInteger(EXTRA_LIVES_KEY, 0);
        if (current <= 0) return false;
        p.putInteger(EXTRA_LIVES_KEY, current - 1);
        p.flush();
        return true;
    }
}
