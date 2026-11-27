package com.hihelloy.work.sonicrunner;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;

public final class PlatformUtils {

    private PlatformUtils() {
    }

    public static boolean hasOnScreenButtons() {
        Application.ApplicationType type = Gdx.app.getType();
        return type == Application.ApplicationType.Android
            || type == Application.ApplicationType.iOS
            || type == Application.ApplicationType.WebGL;
    }

    public static boolean isMobile() {
        Application.ApplicationType type = Gdx.app.getType();
        return type == Application.ApplicationType.Android || type == Application.ApplicationType.iOS;
    }

    public static boolean isCoopAvailable() {
        return !isMobile();
    }
}
