package com.hihelloy.work.sonicrunner.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.hihelloy.work.sonicrunner.Assets;
import com.hihelloy.work.sonicrunner.GameData;
import com.hihelloy.work.sonicrunner.SonicRunner;

import static com.hihelloy.work.sonicrunner.screens.DisclaimerScreen.WORLD_HEIGHT;
import static com.hihelloy.work.sonicrunner.screens.DisclaimerScreen.WORLD_WIDTH;

public class GameOverScreen extends ScreenAdapter {

    private final SonicRunner game;
    private final Assets assets;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final SpriteBatch batch;

    private final int ringsThisRun;
    private final boolean coop;

    private float elapsed = 0f;

    public GameOverScreen(SonicRunner game, int ringsThisRun) {
        this(game, ringsThisRun, false);
    }

    public GameOverScreen(SonicRunner game, int ringsThisRun, boolean coop) {
        this.game = game;
        this.assets = game.getAssets();
        this.camera = new OrthographicCamera();
        this.camera.setToOrtho(true, WORLD_WIDTH, WORLD_HEIGHT);
        this.viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        this.batch = new SpriteBatch();

        this.ringsThisRun = ringsThisRun;
        this.coop = coop;
    }

    @Override
    public void render(float delta) {
        elapsed += delta;
        boolean canRestart = elapsed >= 1f;
        if (canRestart && (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) || Gdx.input.justTouched())) {
            game.setScreen(coop ? new CoopGameScreen(game) : new GameScreen(game));
            return;
        }

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        camera.update();

        float cy = WORLD_HEIGHT / 2f;

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        BitmapFont title = assets.font(96f);
        title.draw(batch, coop ? "CO-OP GAME OVER" : "GAME OVER", 0, cy - 260, WORLD_WIDTH, Align.center, false);

        BitmapFont earnedFont = assets.font(64f);
        earnedFont.setColor(1f, 0.85f, 0.1f, 1f);
        earnedFont.draw(batch, "+" + ringsThisRun + " RINGS THIS RUN", 0, cy - 100, WORLD_WIDTH, Align.center, false);
        earnedFont.setColor(Color.WHITE);


        BitmapFont lostFont = assets.font(48f);
        lostFont.setColor(1f, 0.4f, 0.3f, 1f);
        lostFont.draw(batch, "RINGS ARE NO LONGER LOST ON DEATH", 0, cy - 10, WORLD_WIDTH, Align.center, false);
        lostFont.setColor(Color.WHITE);


        BitmapFont totalFont = assets.font(48f);
        totalFont.draw(batch, "TOTAL RINGS : " + GameData.getRings(), 0, cy + 100, WORLD_WIDTH, Align.center, false);

        if (canRestart) {
            BitmapFont prompt = assets.font(64f);
            prompt.draw(batch, "Press Space/Click/Touch to Play Again", 0, cy + 250, WORLD_WIDTH, Align.center, false);
        }

        batch.end();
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
