package com.hihelloy.work.sonicrunner;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;

/** Small helpers for behavior that differs between button-driven and keyboard-driven UIs. */
public final class PlatformUtils {

    private PlatformUtils() {
    }

    /**
     * True on Android, iOS, and the web (TeaVM) build — these get on-screen
     * buttons for pause/shop. Desktop (LWJGL2/LWJGL3) relies on keyboard
     * shortcuts instead and doesn't show these buttons.
     */
    public static boolean hasOnScreenButtons() {
        Application.ApplicationType type = Gdx.app.getType();
        return type == Application.ApplicationType.Android
            || type == Application.ApplicationType.iOS
            || type == Application.ApplicationType.WebGL;
    }
}
