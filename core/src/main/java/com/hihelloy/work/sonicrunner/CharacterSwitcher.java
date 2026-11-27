package com.hihelloy.work.sonicrunner;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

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
        for (int i = 0; i < order.length; i++) {
            index = (index + 1) % order.length;
            if (GameData.isUnlocked(order[index])) break;
        }
    }
}
