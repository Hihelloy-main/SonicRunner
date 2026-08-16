package com.hihelloy.work.sonicrunner;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

/**
 * Cycles through {@link Character#values()} when the player presses "5" on a
 * keyboard, or taps the screen 4 times within a 2 second window (the gesture
 * used on touch-only platforms like iOS/Android where there's no "5" key).
 */
public class CharacterSwitcher {

    private static final float TAP_WINDOW_SECONDS = 2f;
    private static final int TAPS_REQUIRED = 4;

    private final Character[] order = Character.values();
    private int index = 0;

    private final float[] tapTimes = new float[TAPS_REQUIRED];
    private int tapCount = 0;
    private float elapsed = 0f;

    public Character current() {
        return order[index];
    }

    /** Call once per frame. Returns true the frame the selected character changes. */
    public boolean update(float delta) {
        elapsed += delta;
        boolean changed = false;

        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_5)) {
            advance();
            changed = true;
        }

        if (Gdx.input.justTouched()) {
            recordTap(elapsed);
            if (quadTapDetected()) {
                advance();
                tapCount = 0;
                changed = true;
            }
        }

        return changed;
    }

    private void recordTap(float time) {
        if (tapCount < tapTimes.length) {
            tapTimes[tapCount++] = time;
        } else {
            System.arraycopy(tapTimes, 1, tapTimes, 0, tapTimes.length - 1);
            tapTimes[tapTimes.length - 1] = time;
        }
    }

    private boolean quadTapDetected() {
        if (tapCount < TAPS_REQUIRED) return false;
        return (tapTimes[TAPS_REQUIRED - 1] - tapTimes[0]) <= TAP_WINDOW_SECONDS;
    }

    private void advance() {
        // Skip locked characters. Bounded by order.length so this always
        // terminates -- Sonic is always unlocked, so worst case we land
        // back where we started.
        for (int i = 0; i < order.length; i++) {
            index = (index + 1) % order.length;
            if (GameData.isUnlocked(order[index])) break;
        }
    }
}
