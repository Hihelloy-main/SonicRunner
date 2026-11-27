package com.hihelloy.work.sonicrunner;

import com.badlogic.gdx.Game;
import com.hihelloy.work.sonicrunner.screens.DisclaimerScreen;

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

    @Override
    public void pause() {
        super.pause();
        GameData.flush();
    }
}
