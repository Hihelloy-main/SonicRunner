package com.hihelloy.work.sonicrunner.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.hihelloy.work.sonicrunner.Assets;
import com.hihelloy.work.sonicrunner.CharacterSwitcher;
import com.hihelloy.work.sonicrunner.GameData;
import com.hihelloy.work.sonicrunner.PlatformUtils;
import com.hihelloy.work.sonicrunner.SonicRunner;
import com.hihelloy.work.sonicrunner.entities.Player;

import static com.hihelloy.work.sonicrunner.screens.DisclaimerScreen.WORLD_HEIGHT;
import static com.hihelloy.work.sonicrunner.screens.DisclaimerScreen.WORLD_WIDTH;

public class MainMenuScreen extends ScreenAdapter {

    private static final float BG_PIECE_WIDTH = 1920f;
    private static final float BG_SCROLL_SPEED = 100f;
    private static final float PLATFORM_SCROLL_SPEED = 4000f;
    private static final float BG_SCALE = 2f;
    private static final float PLATFORM_SCALE = 4f;
    private static final float GROUND_TOP_Y = 832f;

    private static final float SHOP_BUTTON_SIZE = 210f;
    private static final float SHOP_BUTTON_MARGIN = 44f;
    private static final float SHOP_BUTTON_TOUCH_PADDING = 28f;

    private final SonicRunner game;
    private final Assets assets;
    private final CharacterSwitcher characterSwitcher;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final SpriteBatch batch;
    private final Texture pixel;

    private final float[] bgX = new float[2];
    private final float[] platformX = new float[2];
    private int bgFront = 0;
    private int platformFront = 0;
    private final float platformWidth;

    private final Player player;

    public MainMenuScreen(SonicRunner game) {
        this.game = game;
        this.assets = game.getAssets();
        this.characterSwitcher = game.getCharacterSwitcher();
        this.camera = new OrthographicCamera();
        this.camera.setToOrtho(true, WORLD_WIDTH, WORLD_HEIGHT);
        this.viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        this.batch = new SpriteBatch();

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        this.pixel = new Texture(pixmap);
        pixmap.dispose();

        bgX[0] = 0f;
        bgX[1] = BG_PIECE_WIDTH;

        platformWidth = assets.platforms.getWidth() * PLATFORM_SCALE;
        platformX[0] = 0f;
        platformX[1] = 384f;

        player = new Player(assets, characterSwitcher.current(), 200f, GROUND_TOP_Y);
    }

    @Override
    public void render(float delta) {
        if (characterSwitcher.update(delta)) {
            player.setCharacter(characterSwitcher.current(), assets);
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_6)) {
            game.setScreen(new ShopScreen(game));
            return;
        }

        if (PlatformUtils.isCoopAvailable() && Gdx.input.isKeyJustPressed(Input.Keys.C)) {
            game.setScreen(new CoopGameScreen(game));
            return;
        }

        boolean touchUi = PlatformUtils.hasOnScreenButtons();
        if (touchUi && Gdx.input.justTouched() && touchedShopButton()) {
            game.setScreen(new ShopScreen(game));
            return;
        }

        if (jumpPressed()) {
            game.setScreen(new GameScreen(game));
            return;
        }

        player.update(delta);
        scrollBackground(delta);
        scrollPlatforms(delta);

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        Texture bg = assets.chemicalBg;
        float bgW = bg.getWidth() * BG_SCALE;
        float bgH = bg.getHeight() * BG_SCALE;
        batch.setColor(1, 1, 1, 0.8f);
        batch.draw(bg, bgX[0], 0, bgW, bgH, 0, 0, bg.getWidth(), bg.getHeight(), false, true);
        batch.draw(bg, bgX[1], 0, bgW, bgH, 0, 0, bg.getWidth(), bg.getHeight(), false, true);
        batch.setColor(Color.WHITE);

        Texture plat = assets.platforms;
        float platH = plat.getHeight() * PLATFORM_SCALE;
        batch.draw(plat, platformX[0], 450, platformWidth, platH, 0, 0, plat.getWidth(), plat.getHeight(), false, true);
        batch.draw(plat, platformX[1], 450, platformWidth, platH, 0, 0, plat.getWidth(), plat.getHeight(), false, true);

        player.draw(batch);

        BitmapFont title = assets.font(96f);
        title.draw(batch, "SONIC RING RUN", 0, 200, WORLD_WIDTH, Align.center, false);

        BitmapFont prompt = assets.font(32f);
        prompt.draw(batch, "Press Space/Click/Touch to Play", 0, WORLD_HEIGHT / 2f - 200, WORLD_WIDTH, Align.center, false);

        BitmapFont ringsFont = assets.font(36f);
        ringsFont.setColor(1f, 0.85f, 0.1f, 1f);
        ringsFont.draw(batch, "RINGS: " + GameData.getRings(), 0, 40, WORLD_WIDTH / 2f, Align.left, false);
        ringsFont.setColor(Color.WHITE);

        BitmapFont characterFont = assets.font(32f);
        characterFont.draw(batch, "Character: " + player.getCharacter().displayName(), 0, 30, WORLD_WIDTH - 20, Align.right, false);
        BitmapFont switchHint = assets.font(24f);
        switchHint.draw(batch, "Press 5 (or tap 4x fast) to switch", 0, 70, WORLD_WIDTH - 20, Align.right, false);

        if (!touchUi) {
            BitmapFont shopHint = assets.font(24f);
            shopHint.draw(batch, "Press 6 for the shop", 0, 100, WORLD_WIDTH - 20, Align.right, false);
        } else {
            Rectangle btn = shopButtonBounds();
            batch.setColor(0f, 0f, 0f, 0.5f);
            batch.draw(pixel, btn.x, btn.y, btn.width, btn.height);
            batch.setColor(Color.WHITE);
            BitmapFont shopIcon = assets.font(48f);
            shopIcon.draw(batch, "$", btn.x, btn.y + btn.height * 0.68f, btn.width, Align.center, false);
        }

        if (PlatformUtils.isCoopAvailable()) {
            BitmapFont coopHint = assets.font(24f);
            coopHint.setColor(0.6f, 0.9f, 1f, 1f);
            coopHint.draw(batch, "Press C for 2-player Co-op", 0, 130, WORLD_WIDTH - 20, Align.right, false);
            coopHint.setColor(Color.WHITE);
        }

        batch.end();
    }

    private Rectangle shopButtonBounds() {
        return new Rectangle(WORLD_WIDTH - SHOP_BUTTON_MARGIN - SHOP_BUTTON_SIZE, SHOP_BUTTON_MARGIN,
            SHOP_BUTTON_SIZE, SHOP_BUTTON_SIZE);
    }

    private boolean touchedShopButton() {
        Vector2 world = viewport.unproject(new Vector2(Gdx.input.getX(), Gdx.input.getY()));
        Rectangle bounds = shopButtonBounds();
        float pad = SHOP_BUTTON_TOUCH_PADDING;
        return world.x >= bounds.x - pad && world.x <= bounds.x + bounds.width + pad
            && world.y >= bounds.y - pad && world.y <= bounds.y + bounds.height + pad;
    }

    private void scrollBackground(float delta) {
        int back = 1 - bgFront;
        if (bgX[back] < 0) {
            bgX[bgFront] = bgX[back] + BG_PIECE_WIDTH * 2;
            int t = bgFront; bgFront = back; back = t;
        }
        bgX[bgFront] -= BG_SCROLL_SPEED * delta;
        bgX[back] = bgX[bgFront] + BG_PIECE_WIDTH * 2;
    }

    private void scrollPlatforms(float delta) {
        int back = 1 - platformFront;
        if (platformX[back] < 0) {
            platformX[platformFront] = platformX[back] + platformWidth;
            int t = platformFront; platformFront = back; back = t;
        }
        platformX[platformFront] -= PLATFORM_SCROLL_SPEED * delta;
        platformX[back] = platformX[platformFront] + platformWidth;
    }

    private boolean jumpPressed() {
        return Gdx.input.isKeyJustPressed(Input.Keys.SPACE) || Gdx.input.justTouched();
    }

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        batch.dispose();
        pixel.dispose();
    }
}
