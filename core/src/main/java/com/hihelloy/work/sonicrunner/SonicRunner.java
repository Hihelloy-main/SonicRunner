package com.hihelloy.work.sonicrunner;

import com.badlogic.gdx.Game;
import com.hihelloy.work.sonicrunner.screens.DisclaimerScreen;

/**
 * Entry point shared by every platform. Loads the shared assets once and
 * starts the game on the disclaimer screen.
 */
public class SonicRunner extends Game {

    private Assets assets;
    private CharacterSwitcher characterSwitcher;

    @Override
    public void create() {
        assets = new Assets();
        assets.load();
        characterSwitcher = new CharacterSwitcher();
        setScreen(new DisclaimerScreen(this));
    }

    public Assets getAssets() {
        return assets;
    }

    public CharacterSwitcher getCharacterSwitcher() {
        return characterSwitcher;
    }

    @Override
    public void dispose() {
        super.dispose();
        if (assets != null) assets.dispose();
    }

    /**
     * Called when the app loses focus, is backgrounded (mobile), or a
     * browser tab is hidden (web) -- exactly the moments a player might
     * "log out" without a clean shutdown, so the ring wallet gets an extra
     * explicit save here on top of flushing on every individual change.
     */
    @Override
    public void pause() {
        super.pause();
        GameData.flush();
    }
}
