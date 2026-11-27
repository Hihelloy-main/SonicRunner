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
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.hihelloy.work.sonicrunner.Assets;
import com.hihelloy.work.sonicrunner.Character;
import com.hihelloy.work.sonicrunner.CharacterSwitcher;
import com.hihelloy.work.sonicrunner.GameData;
import com.hihelloy.work.sonicrunner.SonicRunner;
import com.hihelloy.work.sonicrunner.entities.Motobug;
import com.hihelloy.work.sonicrunner.entities.Player;
import com.hihelloy.work.sonicrunner.entities.Ring;

import static com.hihelloy.work.sonicrunner.screens.DisclaimerScreen.WORLD_HEIGHT;
import static com.hihelloy.work.sonicrunner.screens.DisclaimerScreen.WORLD_WIDTH;

public class CoopGameScreen extends ScreenAdapter {

    private static final float BG_PIECE_WIDTH = 1920f;
    private static final float BG_SCALE = 2f;
    private static final float PLATFORM_SCALE = 4f;
    private static final float BG_SCROLL_SPEED = 100f;
    private static final float GROUND_TOP_Y = 832f;

    private static final int RING_PICKUP_REWARD = 1;
    private static final int MOTOBUG_KILL_REWARD = 10;

    private static final float SPEED_MULTIPLIER = 2f;

    private static final float DOUBLE_JUMP_WINDOW = 1f;
    private static final float STOP_FLIGHT_COOLDOWN = 2f;
    private static final float TELEKINESIS_RANGE = 700f;
    private static final float TELEKINESIS_COOLDOWN = 3f;
    private static final float FIRE_STRIKE_DURATION = 0.35f;

    private static final float RESPAWN_COOLDOWN = 10f;
    private static final float DEATH_RING_PENALTY_FRACTION = 0.05f;

    private static final float PLAYER1_X = 140f;
    private static final float PLAYER2_X = 260f;

    private static final int P1_JUMP_KEY = Input.Keys.W;
    private static final int P1_LAND_KEY = Input.Keys.S;
    private static final int P1_TELEKINESIS_KEY = Input.Keys.E;
    private static final int P2_JUMP_KEY = Input.Keys.UP;
    private static final int P2_LAND_KEY = Input.Keys.DOWN;
    private static final int P2_TELEKINESIS_KEY = Input.Keys.SHIFT_RIGHT;

    private final SonicRunner game;
    private final Assets assets;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final SpriteBatch batch;
    private final Texture pixel;

    private final float[] bgX = new float[2];
    private final float[] platformX = new float[2];
    private int bgFront = 0;
    private int platformFront = 0;
    private final float platformWidth;

    private final CoPlayer p1;
    private final CoPlayer p2;
    private final Array<Motobug> motobugs = new Array<>();
    private final Array<Ring> rings = new Array<>();
    private final Array<FireStrike> fireStrikes = new Array<>();

    private boolean controlsHintVisible = true;

    private float gameSpeed = 300f;
    private float speedRampTimer = 0f;

    private float motobugSpawnTimer;
    private float ringSpawnTimer;

    private float elapsedTime = 0f;

    private boolean matchOver = false;
    private boolean paused = false;

    private static final class CoPlayer {
        final Player entity;
        final String label;
        final int jumpKey;
        final int landKey;
        final int telekinesisKey;

        boolean alive = true;
        float respawnRemaining = 0f;
        float lastJumpPressTime = -100f;
        float lastStopFlightPressTime = -100f;
        float telekinesisCooldown = 0f;
        int ringsThisRun = 0;

        CoPlayer(Player entity, String label, int jumpKey, int landKey, int telekinesisKey) {
            this.entity = entity;
            this.label = label;
            this.jumpKey = jumpKey;
            this.landKey = landKey;
            this.telekinesisKey = telekinesisKey;
        }
    }

    private static final class FireStrike {
        final float x;
        final float targetY;
        float elapsed = 0f;

        FireStrike(float x, float targetY) {
            this.x = x;
            this.targetY = targetY;
        }
    }

    public CoopGameScreen(SonicRunner game) {
        this.game = game;
        this.assets = game.getAssets();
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

        CharacterSwitcher characterSwitcher = game.getCharacterSwitcher();
        Character p1Character = characterSwitcher.current();
        Character p2Character = GameData.isUnlocked(Character.TAILS) ? Character.TAILS : Character.SONIC;

        Player p1Entity = new Player(assets, p1Character, PLAYER1_X, GROUND_TOP_Y);
        Player p2Entity = new Player(assets, p2Character, PLAYER2_X, GROUND_TOP_Y);
        p1 = new CoPlayer(p1Entity, "P1", P1_JUMP_KEY, P1_LAND_KEY, P1_TELEKINESIS_KEY);
        p2 = new CoPlayer(p2Entity, "P2", P2_JUMP_KEY, P2_LAND_KEY, P2_TELEKINESIS_KEY);

        motobugSpawnTimer = MathUtils.random(0.25f, 1.25f);
        ringSpawnTimer = MathUtils.random(0.25f, 1.5f);

        assets.citySong.stop();
        assets.citySong.play();
    }

    @Override
    public void render(float delta) {
        handleGlobalInput();

        if (!paused && !matchOver) update(delta);

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        draw(batch);
        if (paused) drawPauseOverlay(batch);
        batch.end();
    }

    private void handleGlobalInput() {
        if (matchOver) return;

        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_6)) {
            if (!paused) setPaused(true);
            game.setScreen(new ShopScreen(game, this));
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            setPaused(!paused);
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

        updatePlayerInput(p1, delta);
        updatePlayerInput(p2, delta);
        if (matchOver) return;

        speedRampTimer += delta;
        if (speedRampTimer >= 1f) {
            speedRampTimer -= 1f;
            gameSpeed += 50f;
        }

        scrollBackground(delta);
        scrollPlatforms(delta);
        updateMotobugs(delta);
        updateRings(delta);
        updateFireStrikes(delta);

        handleCollisions(p1);
        if (!matchOver) handleCollisions(p2);
    }

    private void updatePlayerInput(CoPlayer cp, float delta) {
        if (!cp.alive) {
            cp.respawnRemaining -= delta;
            if (cp.respawnRemaining <= 0f) cp.alive = true;
            return;
        }

        boolean telekinesisPressed = cp.entity.getCharacter().hasPsychokinesis()
            && Gdx.input.isKeyJustPressed(cp.telekinesisKey);
        if (telekinesisPressed) triggerTelekinesis(cp);

        boolean landPressed = Gdx.input.isKeyJustPressed(cp.landKey);
        boolean flightStopped = false;
        if (cp.entity.isFlying() && landPressed
            && (elapsedTime - cp.lastStopFlightPressTime) >= STOP_FLIGHT_COOLDOWN) {
            cp.lastStopFlightPressTime = elapsedTime;
            cp.entity.stopFlying();
            flightStopped = true;
        }

        boolean jumpPressed = Gdx.input.isKeyJustPressed(cp.jumpKey) && !flightStopped;
        if (controlsHintVisible && jumpPressed) controlsHintVisible = false;

        if (jumpPressed) {
            boolean secondPressInWindow = (elapsedTime - cp.lastJumpPressTime) <= DOUBLE_JUMP_WINDOW;
            cp.lastJumpPressTime = elapsedTime;

            if (cp.entity.getCharacter().hasPsychokinesis() && !cp.entity.isFlying() && secondPressInWindow) {
                cp.entity.startFlying();
                assets.hyperRingSfx.play(0.5f);
            } else if (cp.entity.isGrounded()) {
                cp.entity.jump();
                assets.jumpSfx.play(0.5f);
            }
        }

        cp.entity.update(delta);
        if (cp.telekinesisCooldown > 0f) cp.telekinesisCooldown -= delta;
    }

    private void scrollBackground(float delta) {
        float speed = BG_SCROLL_SPEED * SPEED_MULTIPLIER;
        int back = 1 - bgFront;
        if (bgX[back] < 0) {
            bgX[bgFront] = bgX[back] + BG_PIECE_WIDTH * 2;
            int t = bgFront; bgFront = back; back = t;
        }
        bgX[bgFront] -= speed * delta;
        bgX[back] = bgX[bgFront] + BG_PIECE_WIDTH * 2;
    }

    private void scrollPlatforms(float delta) {
        float speed = gameSpeed * SPEED_MULTIPLIER;
        int back = 1 - platformFront;
        if (platformX[back] < 0) {
            platformX[platformFront] = platformX[back] + platformWidth;
            int t = platformFront; platformFront = back; back = t;
        }
        platformX[platformFront] -= speed * delta;
        platformX[back] = platformX[platformFront] + platformWidth;
    }

    private void updateMotobugs(float delta) {
        motobugSpawnTimer -= delta;
        if (motobugSpawnTimer <= 0f) {
            motobugs.add(new Motobug(assets, 1950f, 773f));
            motobugSpawnTimer = MathUtils.random(0.25f, 1.25f);
        }

        float speed = (gameSpeed < 3000f ? gameSpeed + 300f : gameSpeed) * SPEED_MULTIPLIER;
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
            ringSpawnTimer = MathUtils.random(0.25f, 1.5f);
        }

        float speed = gameSpeed * SPEED_MULTIPLIER;
        for (int i = rings.size - 1; i >= 0; i--) {
            Ring r = rings.get(i);
            r.pos.x -= speed * delta;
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

    private void earnRings(CoPlayer cp, int amount) {
        cp.ringsThisRun += amount;
        GameData.addRings(amount);
    }

    private void triggerTelekinesis(CoPlayer cp) {
        if (cp.telekinesisCooldown > 0f) return;

        boolean hitAny = false;
        for (Motobug m : motobugs) {
            if (m.isBeingDestroyed()) continue;
            if (Math.abs(m.pos.x - cp.entity.pos.x) <= TELEKINESIS_RANGE) {
                m.startDestruction();
                fireStrikes.add(new FireStrike(m.pos.x, m.pos.y));
                earnRings(cp, MOTOBUG_KILL_REWARD);
                hitAny = true;
            }
        }

        if (hitAny) {
            cp.entity.startTelekinesisCast();
            assets.destroySfx.play(0.6f);
            cp.entity.showPopup("TELEKINESIS!", 1f);
        }
        cp.telekinesisCooldown = TELEKINESIS_COOLDOWN;
    }

    private void handleCollisions(CoPlayer cp) {
        if (!cp.alive || matchOver) return;

        for (int i = rings.size - 1; i >= 0; i--) {
            Ring r = rings.get(i);
            if (cp.entity.bounds().overlaps(r.bounds())) {
                assets.ringSfx.play(0.5f);
                r.collected = true;
                earnRings(cp, RING_PICKUP_REWARD);
                cp.entity.showPopup("+" + RING_PICKUP_REWARD, 1f);
            }
        }

        for (int i = motobugs.size - 1; i >= 0; i--) {
            Motobug m = motobugs.get(i);
            if (m.isBeingDestroyed() || !cp.entity.bounds().overlaps(m.bounds())) continue;

            if (!cp.entity.isGrounded()) {
                assets.destroySfx.play(0.5f);
                assets.hyperRingSfx.play(0.5f);
                m.dead = true;
                if (!cp.entity.isFlying()) cp.entity.jump();
                earnRings(cp, MOTOBUG_KILL_REWARD);
                cp.entity.showPopup("+" + MOTOBUG_KILL_REWARD, 1f);
                continue;
            }

            if (GameData.consumeExtraLife()) {
                assets.hyperRingSfx.play(0.5f);
                m.dead = true;
                cp.entity.showPopup("SAVED!", 1.5f);
                continue;
            }

            assets.hurtSfx.play(0.5f);
            m.dead = true;
            killPlayer(cp);
            return;
        }
    }

    private void killPlayer(CoPlayer cp) {
        CoPlayer teammate = (cp == p1) ? p2 : p1;
        boolean teammateAlreadyDown = !teammate.alive;

        int currentRings = GameData.getRings();
        int penalty = Math.round(currentRings * DEATH_RING_PENALTY_FRACTION);
        penalty = MathUtils.clamp(penalty, 0, currentRings);
        GameData.addRings(-penalty);
        cp.entity.showPopup("-" + penalty, 1.5f);

        boolean walletWentNegative = GameData.getRings() < 0;

        cp.alive = false;
        cp.respawnRemaining = RESPAWN_COOLDOWN;

        if (teammateAlreadyDown || walletWentNegative) {
            endMatch();
        }
    }

    private void endMatch() {
        matchOver = true;
        assets.citySong.pause();
        int totalRingsEarned = p1.ringsThisRun + p2.ringsThisRun;
        game.setScreen(new GameOverScreen(game, totalRingsEarned, true));
    }

    private void draw(SpriteBatch batch) {
        Texture bg = assets.chemicalBg;
        float bgW = bg.getWidth() * BG_SCALE;
        float bgH = bg.getHeight() * BG_SCALE;
        float parallaxY = -Math.min(p1.entity.pos.y, p2.entity.pos.y) / 10f - 50f;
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

        drawPlayer(batch, p1);
        drawPlayer(batch, p2);

        BitmapFont ringsFont = assets.font(72f);
        ringsFont.setColor(1f, 0.85f, 0.1f, 1f);
        ringsFont.draw(batch, "RINGS : " + GameData.getRings(), 20, 20 + ringsFont.getCapHeight());
        ringsFont.setColor(Color.WHITE);

        BitmapFont speedFont = assets.font(28f);
        speedFont.setColor(0.6f, 0.9f, 1f, 1f);
        speedFont.draw(batch, "CO-OP \u00d72 SPEED", 20, 20 + ringsFont.getCapHeight() + 46);
        speedFont.setColor(Color.WHITE);

        if (controlsHintVisible) {
            BitmapFont hintFont = assets.font(40f);
            hintFont.draw(batch, "P1: W jump \u2022 S land \u2022 E telekinesis", 0, WORLD_HEIGHT / 2f - 30,
                WORLD_WIDTH, Align.center, false);
            hintFont.draw(batch, "P2: \u2191 jump \u2022 \u2193 land \u2022 RShift telekinesis", 0, WORLD_HEIGHT / 2f + 30,
                WORLD_WIDTH, Align.center, false);
        }
    }

    private void drawPlayer(SpriteBatch batch, CoPlayer cp) {
        BitmapFont labelFont = assets.font(22f);
        labelFont.draw(batch, cp.label, cp.entity.pos.x - 40, cp.entity.pos.y - cp.entity.height / 2f - 10,
            80, Align.center, false);

        if (!cp.alive) {
            BitmapFont respawnFont = assets.font(30f);
            respawnFont.setColor(1f, 0.4f, 0.3f, 1f);
            int secondsLeft = MathUtils.ceil(cp.respawnRemaining);
            respawnFont.draw(batch, cp.label + " respawns in " + secondsLeft + "s",
                cp.entity.pos.x - 150, GROUND_TOP_Y - 40, 300, Align.center, false);
            respawnFont.setColor(Color.WHITE);
            return;
        }

        cp.entity.draw(batch);

        if (!cp.entity.popupText.isEmpty()) {
            BitmapFont popupFont = assets.font(24f);
            popupFont.setColor(1, 1, 0, 1);
            popupFont.draw(batch, cp.entity.popupText, cp.entity.pos.x + 30, cp.entity.pos.y - 10);
            popupFont.setColor(Color.WHITE);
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

    private void drawPauseOverlay(SpriteBatch batch) {
        batch.setColor(0f, 0f, 0f, 0.75f);
        batch.draw(pixel, 0, 0, WORLD_WIDTH, WORLD_HEIGHT);
        batch.setColor(Color.WHITE);

        BitmapFont title = assets.font(120f);
        title.setColor(1f, 0.82f, 0.1f, 1f);
        title.draw(batch, "SONIC RUNNER", 0, WORLD_HEIGHT / 2f - 160, WORLD_WIDTH, Align.center, false);
        title.setColor(Color.WHITE);

        BitmapFont pausedFont = assets.font(72f);
        pausedFont.draw(batch, "CO-OP PAUSED", 0, WORLD_HEIGHT / 2f - 20, WORLD_WIDTH, Align.center, false);

        BitmapFont hintFont = assets.font(32f);
        hintFont.draw(batch, "Press ESC to resume  \u2022  6 for Shop", 0, WORLD_HEIGHT / 2f + 60,
            WORLD_WIDTH, Align.center, false);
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
