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
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.hihelloy.work.sonicrunner.Assets;
import com.hihelloy.work.sonicrunner.CharacterSwitcher;
import com.hihelloy.work.sonicrunner.GameData;
import com.hihelloy.work.sonicrunner.PlatformUtils;
import com.hihelloy.work.sonicrunner.SonicRunner;
import com.hihelloy.work.sonicrunner.entities.Motobug;
import com.hihelloy.work.sonicrunner.entities.Player;
import com.hihelloy.work.sonicrunner.entities.Ring;

import static com.hihelloy.work.sonicrunner.screens.DisclaimerScreen.WORLD_HEIGHT;
import static com.hihelloy.work.sonicrunner.screens.DisclaimerScreen.WORLD_WIDTH;

public class GameScreen extends ScreenAdapter {

    private static final float BG_PIECE_WIDTH = 1920f;
    private static final float BG_SCALE = 2f;
    private static final float PLATFORM_SCALE = 4f;
    private static final float BG_SCROLL_SPEED = 100f;
    private static final float GROUND_TOP_Y = 832f;

    private static final int RING_PICKUP_REWARD = 1;
    private static final int MOTOBUG_KILL_REWARD = 10;

    private static final float BUTTON_SIZE = 210f;
    private static final float BUTTON_MARGIN = 44f;
    private static final float BUTTON_GAP = 70f;
    private static final float BUTTON_TOUCH_PADDING = 28f;

    private static final float DOUBLE_JUMP_WINDOW = 1f;
    private static final float STOP_FLIGHT_COOLDOWN = 2f;
    private static final float TELEKINESIS_RANGE = 700f;
    private static final float TELEKINESIS_COOLDOWN = 3f;
    private static final float FIRE_STRIKE_DURATION = 0.35f;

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
    private final Array<Motobug> motobugs = new Array<>();
    private final Array<Ring> rings = new Array<>();
    private final Array<FireStrike> fireStrikes = new Array<>();

    private boolean controlsHintVisible = true;

    private int ringsThisRun = 0;
    private float gameSpeed = 300f;
    private float speedRampTimer = 0f;

    private float motobugSpawnTimer;
    private float ringSpawnTimer;

    private float elapsedTime = 0f;
    private float lastJumpPressTime = -100f;
    private float lastStopFlightPressTime = -100f;
    private float telekinesisCooldown = 0f;

    private boolean gameOver = false;
    private boolean paused = false;

    private static final class FireStrike {
        final float x;
        final float targetY;
        float elapsed = 0f;

        FireStrike(float x, float targetY) {
            this.x = x;
            this.targetY = targetY;
        }
    }

    public GameScreen(SonicRunner game) {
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

        motobugSpawnTimer = MathUtils.random(0.5f, 2.5f);
        ringSpawnTimer = MathUtils.random(0.5f, 3f);

        assets.citySong.stop();
        assets.citySong.play();
    }

    @Override
    public void render(float delta) {
        handleGlobalInput();

        if (!paused && !gameOver) update(delta);

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        draw(batch);
        if (paused) drawPauseOverlay(batch);
        batch.end();
    }

    private Rectangle pauseButtonBounds() {
        return new Rectangle(WORLD_WIDTH - BUTTON_MARGIN - BUTTON_SIZE, BUTTON_MARGIN, BUTTON_SIZE, BUTTON_SIZE);
    }

    private Rectangle shopButtonBounds() {
        return new Rectangle(WORLD_WIDTH - BUTTON_MARGIN - BUTTON_SIZE * 2 - BUTTON_GAP, BUTTON_MARGIN,
            BUTTON_SIZE, BUTTON_SIZE);
    }

    private Rectangle telekinesisButtonBounds() {
        return new Rectangle(WORLD_WIDTH - BUTTON_MARGIN - BUTTON_SIZE, WORLD_HEIGHT - BUTTON_MARGIN - BUTTON_SIZE,
            BUTTON_SIZE, BUTTON_SIZE);
    }

    private boolean touchedButton(Rectangle bounds) {
        Vector2 world = viewport.unproject(new Vector2(Gdx.input.getX(), Gdx.input.getY()));
        float pad = BUTTON_TOUCH_PADDING;
        return world.x >= bounds.x - pad && world.x <= bounds.x + bounds.width + pad
            && world.y >= bounds.y - pad && world.y <= bounds.y + bounds.height + pad;
    }

    private void handleGlobalInput() {
        if (gameOver) return;

        boolean touchDevice = PlatformUtils.hasOnScreenButtons();
        boolean shopRequested = Gdx.input.isKeyJustPressed(Input.Keys.NUM_6)
            || (touchDevice && Gdx.input.justTouched() && touchedButton(shopButtonBounds()));

        if (shopRequested) {
            if (!paused) setPaused(true);
            game.setScreen(new ShopScreen(game, this));
            return;
        }

        boolean escapePressed = Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE);

        if (paused) {
            if (escapePressed || (touchDevice && Gdx.input.justTouched())) {
                setPaused(false);
            }
            return;
        }

        if (escapePressed) {
            setPaused(true);
        } else if (touchDevice && Gdx.input.justTouched() && touchedButton(pauseButtonBounds())) {
            setPaused(true);
        }
    }

    private void setPaused(boolean value) {
        paused = value;
        if (paused) {
            assets.citySong.pause();
        } else {
            assets.citySong.play();
        }
    }

    private void update(float delta) {
        elapsedTime += delta;

        boolean touchedTelekinesis = player.getCharacter().hasPsychokinesis()
            && Gdx.input.justTouched() && touchedButton(telekinesisButtonBounds());

        boolean stopFlightRequested = Gdx.input.isKeyJustPressed(Input.Keys.SHIFT_RIGHT)
            || (Gdx.input.justTouched() && !touchedTelekinesis);
        boolean flightStopped = false;
        if (player.isFlying() && stopFlightRequested
            && (elapsedTime - lastStopFlightPressTime) >= STOP_FLIGHT_COOLDOWN) {
            lastStopFlightPressTime = elapsedTime;
            player.stopFlying();
            flightStopped = true;
        }

        boolean jumpPressed = (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) || Gdx.input.justTouched())
            && !touchedTelekinesis && !flightStopped;

        if (touchedTelekinesis) {
            triggerTelekinesis();
        }

        if (controlsHintVisible && jumpPressed) {
            controlsHintVisible = false;
        }

        if (characterSwitcher.update(delta)) {
            player.setCharacter(characterSwitcher.current(), assets);
        }

        if (jumpPressed) {
            boolean secondPressInWindow = (elapsedTime - lastJumpPressTime) <= DOUBLE_JUMP_WINDOW;
            lastJumpPressTime = elapsedTime;

            if (player.getCharacter().hasPsychokinesis() && !player.isFlying() && secondPressInWindow) {
                player.startFlying();
                assets.hyperRingSfx.play(0.5f);
            } else if (player.isGrounded()) {
                player.jump();
                assets.jumpSfx.play(0.5f);
            }
        }

        player.update(delta);

        if (telekinesisCooldown > 0f) telekinesisCooldown -= delta;
        updateFireStrikes(delta);

        speedRampTimer += delta;
        if (speedRampTimer >= 1f) {
            speedRampTimer -= 1f;
            gameSpeed += 50f;
        }

        scrollBackground(delta);
        scrollPlatforms(delta);
        updateMotobugs(delta);
        updateRings(delta);
        handleCollisions();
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
        platformX[platformFront] -= gameSpeed * delta;
        platformX[back] = platformX[platformFront] + platformWidth;
    }

    private void updateMotobugs(float delta) {
        motobugSpawnTimer -= delta;
        if (motobugSpawnTimer <= 0f) {
            motobugs.add(new Motobug(assets, 1950f, 773f));
            motobugSpawnTimer = MathUtils.random(0.5f, 2.5f);
        }

        float speed = gameSpeed < 3000f ? gameSpeed + 300f : gameSpeed;
        for (int i = motobugs.size - 1; i >= 0; i--) {
            Motobug m = motobugs.get(i);
            if (!m.isBeingDestroyed()) {
                m.pos.x -= speed * delta;
            }
            m.update(delta);
            if ((m.pos.x < 0 && !m.isBeingDestroyed()) || m.dead) motobugs.removeIndex(i);
        }
    }

    private void updateRings(float delta) {
        ringSpawnTimer -= delta;
        if (ringSpawnTimer <= 0f) {
            rings.add(new Ring(assets, 1950f, 745f));
            ringSpawnTimer = MathUtils.random(0.5f, 3f);
        }

        for (int i = rings.size - 1; i >= 0; i--) {
            Ring r = rings.get(i);
            r.pos.x -= gameSpeed * delta;
            r.update(delta);
            if (r.pos.x < 0 || r.collected) rings.removeIndex(i);
        }
    }

    private void updateFireStrikes(float delta) {
        for (int i = fireStrikes.size - 1; i >= 0; i--) {
            FireStrike fs = fireStrikes.get(i);
            fs.elapsed += delta;
            if (fs.elapsed >= FIRE_STRIKE_DURATION) fireStrikes.removeIndex(i);
        }
    }

    private void earnRings(int amount) {
        ringsThisRun += amount;
        GameData.addRings(amount);
    }

    private void triggerTelekinesis() {
        if (telekinesisCooldown > 0f) return;

        boolean hitAny = false;
        for (Motobug m : motobugs) {
            if (m.isBeingDestroyed()) continue;
            if (Math.abs(m.pos.x - player.pos.x) <= TELEKINESIS_RANGE) {
                m.startDestruction();
                fireStrikes.add(new FireStrike(m.pos.x, m.pos.y));
                earnRings(MOTOBUG_KILL_REWARD);
                hitAny = true;
            }
        }

        if (hitAny) {
            player.startTelekinesisCast();
            assets.destroySfx.play(0.6f);
            player.showPopup("TELEKINESIS!", 1f);
        }
        telekinesisCooldown = TELEKINESIS_COOLDOWN;
    }

    private void handleCollisions() {
        for (int i = rings.size - 1; i >= 0; i--) {
            Ring r = rings.get(i);
            if (player.bounds().overlaps(r.bounds())) {
                assets.ringSfx.play(0.5f);
                r.collected = true;
                earnRings(RING_PICKUP_REWARD);
                player.showPopup("+" + RING_PICKUP_REWARD, 1f);
            }
        }

        for (int i = motobugs.size - 1; i >= 0; i--) {
            Motobug m = motobugs.get(i);
            if (m.isBeingDestroyed() || !player.bounds().overlaps(m.bounds())) continue;

            if (!player.isGrounded()) {
                assets.destroySfx.play(0.5f);
                assets.hyperRingSfx.play(0.5f);
                m.dead = true;
                if (!player.isFlying()) player.jump();
                earnRings(MOTOBUG_KILL_REWARD);
                player.showPopup("+" + MOTOBUG_KILL_REWARD, 1f);
                continue;
            }

            if (GameData.consumeExtraLife()) {
                assets.hyperRingSfx.play(0.5f);
                m.dead = true;
                player.showPopup("SAVED!", 1.5f);
                continue;
            }

            assets.hurtSfx.play(0.5f);
            assets.citySong.pause();


            gameOver = true;
            game.setScreen(new GameOverScreen(game, ringsThisRun));
        }
    }

    private void draw(SpriteBatch batch) {
        Texture bg = assets.chemicalBg;
        float bgW = bg.getWidth() * BG_SCALE;
        float bgH = bg.getHeight() * BG_SCALE;
        float parallaxY = -player.pos.y / 10f - 50f;
        batch.setColor(1, 1, 1, 0.8f);
        batch.draw(bg, bgX[0], parallaxY, bgW, bgH, 0, 0, bg.getWidth(), bg.getHeight(), false, true);
        batch.draw(bg, bgX[1], parallaxY, bgW, bgH, 0, 0, bg.getWidth(), bg.getHeight(), false, true);
        batch.setColor(Color.WHITE);

        Texture plat = assets.platforms;
        float platH = plat.getHeight() * PLATFORM_SCALE;
        batch.draw(plat, platformX[0], 450, platformWidth, platH, 0, 0, plat.getWidth(), plat.getHeight(), false, true);
        batch.draw(plat, platformX[1], 450, platformWidth, platH, 0, 0, plat.getWidth(), plat.getHeight(), false, true);

        for (Ring r : rings) r.draw(batch);
        for (Motobug m : motobugs) m.draw(batch);
        drawFireStrikes(batch);
        player.draw(batch);

        if (!player.popupText.isEmpty()) {
            BitmapFont popupFont = assets.font(24f);
            popupFont.setColor(1, 1, 0, 1);
            popupFont.draw(batch, player.popupText, player.pos.x + 30, player.pos.y - 10);
            popupFont.setColor(Color.WHITE);
        }

        BitmapFont ringsFont = assets.font(72f);
        ringsFont.setColor(1f, 0.85f, 0.1f, 1f);
        ringsFont.draw(batch, "RINGS : " + GameData.getRings(), 20, 20 + ringsFont.getCapHeight());
        ringsFont.setColor(Color.WHITE);

        if (player.isFlying()) {
            BitmapFont flyFont = assets.font(36f);
            flyFont.setColor(0.55f, 1f, 1f, 1f);
            flyFont.draw(batch, "FLYING : " + MathUtils.ceil(player.getFlightTimeRemaining()) + "s",
                20, 20 + ringsFont.getCapHeight() + 50);
            flyFont.setColor(Color.WHITE);

            BitmapFont stopHint = assets.font(22f);
            String hintText = PlatformUtils.hasOnScreenButtons() ? "Tap to land early" : "Right Shift to land early";
            stopHint.draw(batch, hintText, 20, 20 + ringsFont.getCapHeight() + 84);
        }

        boolean touchDevice = PlatformUtils.hasOnScreenButtons();
        float characterLabelY = touchDevice ? BUTTON_MARGIN + BUTTON_SIZE + 20 : 30;
        BitmapFont characterFont = assets.font(32f);
        characterFont.draw(batch, player.getCharacter().displayName(), 0, characterLabelY, WORLD_WIDTH - 20, Align.right, false);

        if (touchDevice) {
            drawIconButton(shopButtonBounds(), "$", 0.5f);
            if (!paused) drawIconButton(pauseButtonBounds(), "II", 0.5f);
        }

        if (player.getCharacter().hasPsychokinesis() && !paused) {
            float alpha = telekinesisCooldown > 0f ? 0.25f : 0.55f;
            drawIconButton(telekinesisButtonBounds(), "*", alpha);
        }

        if (controlsHintVisible) {
            BitmapFont hintFont = assets.font(64f);
            hintFont.draw(batch, "Press Space/Click/Touch to Jump!", 0, WORLD_HEIGHT / 2f, WORLD_WIDTH, Align.center, false);
        }
    }

    private void drawFireStrikes(SpriteBatch batch) {
        for (FireStrike fs : fireStrikes) {
            float t = Math.min(1f, fs.elapsed / FIRE_STRIKE_DURATION);
            float currentY = fs.targetY * t;
            float beamHalfWidth = 40f;

            batch.setColor(1f, 0.4f, 0.05f, 0.5f);
            batch.draw(pixel, fs.x - beamHalfWidth, 0, beamHalfWidth * 2, currentY);

            batch.setColor(1f, 0.85f, 0.3f, 0.9f);
            batch.draw(pixel, fs.x - beamHalfWidth * 0.35f, 0, beamHalfWidth * 0.7f, currentY);

            if (t > 0.1f) {
                float flareSize = 90f * (1f - t * 0.4f);
                batch.setColor(1f, 0.9f, 0.5f, 0.8f * (1f - t));
                batch.draw(pixel, fs.x - flareSize / 2f, currentY - flareSize / 2f, flareSize, flareSize);
            }
            batch.setColor(Color.WHITE);
        }
    }

    private void drawIconButton(Rectangle btn, String glyph, float bgAlpha) {
        batch.setColor(0f, 0f, 0f, bgAlpha);
        batch.draw(pixel, btn.x, btn.y, btn.width, btn.height);
        batch.setColor(Color.WHITE);
        BitmapFont icon = assets.font(56f);
        icon.draw(batch, glyph, btn.x, btn.y + btn.height * 0.7f, btn.width, Align.center, false);
    }

    private void drawPauseOverlay(SpriteBatch batch) {
        batch.setColor(0f, 0f, 0f, 0.75f);
        batch.draw(pixel, 0, 0, WORLD_WIDTH, WORLD_HEIGHT);
        batch.setColor(Color.WHITE);

        BitmapFont title = assets.font(120f);
        title.setColor(1f, 0.82f, 0.1f, 1f);
        title.draw(batch, "SONIC RUNNER", 0, WORLD_HEIGHT / 2f - 160, WORLD_WIDTH, Align.center, false);
        title.setColor(Color.WHITE);

        BitmapFont pausedFont = assets.font(72f);
        pausedFont.draw(batch, "PAUSED", 0, WORLD_HEIGHT / 2f - 20, WORLD_WIDTH, Align.center, false);

        BitmapFont hintFont = assets.font(32f);
        String hint = PlatformUtils.hasOnScreenButtons() ? "Tap anywhere to resume" : "Press ESC to resume  \u2022  6 for Shop";
        hintFont.draw(batch, hint, 0, WORLD_HEIGHT / 2f + 60, WORLD_WIDTH, Align.center, false);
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
