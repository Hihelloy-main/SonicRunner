package com.hihelloy.work.sonicrunner.screens;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.hihelloy.work.sonicrunner.SonicRunner;
public class DisclaimerScreen extends ScreenAdapter {

    public static final float WORLD_WIDTH = 1920f;
    public static final float WORLD_HEIGHT = 1080f;

    private final SonicRunner game;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final SpriteBatch batch;

    private float introTimer = 0f;
    private boolean showingIntro = true;

    public DisclaimerScreen(SonicRunner game) {
        this.game = game;
        this.camera = new OrthographicCamera();
        this.camera.setToOrtho(true, WORLD_WIDTH, WORLD_HEIGHT);
        this.viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        this.batch = new SpriteBatch();
    }

    @Override
    public void render(float delta) {
        if (showingIntro) {
            introTimer += delta;

            Gdx.gl.glClearColor(0, 0, 0, 1);
            Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

            camera.update();
            batch.setProjectionMatrix(camera.combined);
            batch.begin();

            BitmapFont font = game.getAssets().font(64f);
            font.setColor(1, 1, 1, 1);

            String introText =
                "Helloy Studios\n" +
                    "You're running on " + getPlatformName();

            font.draw(
                batch,
                introText,
                0,
                0,
                WORLD_WIDTH,
                Align.center,
                false
            );

            batch.end();


            if (introTimer >= 2f) {
                showingIntro = false;
            }

            return;
        }

        if (jumpPressed()) {
            game.setScreen(new MainMenuScreen(game));
            return;
        }

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        BitmapFont small = game.getAssets().font(32f);
        small.setColor(1, 1, 1, 1);

        small.draw(
            batch,
            "Sonic, Tails, Knuckles & Silver are owned by SEGA.\n" +
                "Character sprites are fan-made / reference sheets,\n" +
                "adapted for this multi-platform libGDX build.",
            60,
            100
        );

        BitmapFont big = game.getAssets().font(64f);
        big.draw(
            batch,
            "Press Space / Click / Touch to Start",
            0,
            WORLD_HEIGHT / 2f,
            WORLD_WIDTH,
            Align.center,
            false
        );

        batch.end();
    }

    private String getPlatformName() {
        Application.ApplicationType type = Gdx.app.getType();

        switch (type) {
            case Desktop:
                String os = System.getProperty("os.name", "Unknown OS");

                if (os.toLowerCase().contains("win")) {
                    return "Windows";
                } else if (os.toLowerCase().contains("mac")) {
                    return "macOS";
                } else if (os.toLowerCase().contains("linux")) {
                    return "Linux";
                }

                return os;

            case Android:
                return "Android";

            case iOS:
                return "iOS";

            case WebGL:
                return "Web (TeaVM)";

            default:
                return "Unknown";
        }
    }

    private boolean jumpPressed() {
        return Gdx.input.isKeyJustPressed(Input.Keys.SPACE)
            || Gdx.input.justTouched();
    }

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        batch.dispose();
    }
}
