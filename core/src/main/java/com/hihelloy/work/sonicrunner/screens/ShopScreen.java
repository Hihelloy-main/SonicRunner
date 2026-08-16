package com.hihelloy.work.sonicrunner.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.hihelloy.work.sonicrunner.Assets;
import com.hihelloy.work.sonicrunner.Character;
import com.hihelloy.work.sonicrunner.GameData;
import com.hihelloy.work.sonicrunner.PlatformUtils;
import com.hihelloy.work.sonicrunner.SonicRunner;

import static com.hihelloy.work.sonicrunner.screens.DisclaimerScreen.WORLD_HEIGHT;
import static com.hihelloy.work.sonicrunner.screens.DisclaimerScreen.WORLD_WIDTH;

/** Lets the player spend the persistent ring wallet on character unlocks and items. */
public class ShopScreen extends ScreenAdapter {

    private static final int CARD_COUNT = 4;
    private static final float CARD_WIDTH = 420f;
    private static final float CARD_HEIGHT = 520f;
    private static final float CARD_GAP = 40f;
    private static final float CARD_TOP = 380f;

    private static final float BACK_BUTTON_SIZE = 90f;
    private static final float BACK_BUTTON_MARGIN = 30f;

    private final SonicRunner game;
    private final Assets assets;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final SpriteBatch batch;
    private final ShapeRenderer shapes;
    private final Screen returnTo;

    private String message = "";
    private float messageTimer = 0f;

    /** Opens the shop, returning to the main menu when closed. */
    public ShopScreen(SonicRunner game) {
        this(game, null);
    }

    /** Opens the shop, returning to {@code returnTo} (e.g. a paused GameScreen) when closed. */
    public ShopScreen(SonicRunner game, Screen returnTo) {
        this.game = game;
        this.returnTo = returnTo;
        this.assets = game.getAssets();
        this.camera = new OrthographicCamera();
        this.camera.setToOrtho(true, WORLD_WIDTH, WORLD_HEIGHT);
        this.viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        this.batch = new SpriteBatch();
        this.shapes = new ShapeRenderer();
    }

    /** Card 0=Tails, 1=Knuckles, 2=Silver, 3=Chili Dog. */
    private Rectangle cardBounds(int index) {
        float startX = (WORLD_WIDTH - (CARD_WIDTH * CARD_COUNT + CARD_GAP * (CARD_COUNT - 1))) / 2f;
        return new Rectangle(startX + index * (CARD_WIDTH + CARD_GAP), CARD_TOP, CARD_WIDTH, CARD_HEIGHT);
    }

    @Override
    public void render(float delta) {
        if (messageTimer > 0f) {
            messageTimer -= delta;
            if (messageTimer <= 0f) message = "";
        }

        handleInput();

        Gdx.gl.glClearColor(0.05f, 0.05f, 0.08f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        camera.update();

        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeType.Line);
        shapes.setColor(Color.WHITE);
        for (int i = 0; i < CARD_COUNT; i++) {
            Rectangle card = cardBounds(i);
            shapes.rect(card.x, card.y, card.width, card.height);
        }
        if (PlatformUtils.hasOnScreenButtons()) {
            shapes.rect(BACK_BUTTON_MARGIN, BACK_BUTTON_MARGIN, BACK_BUTTON_SIZE, BACK_BUTTON_SIZE);
        }
        shapes.end();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        BitmapFont title = assets.font(96f);
        title.draw(batch, "SHOP", 0, 140, WORLD_WIDTH, Align.center, false);

        BitmapFont ringsFont = assets.font(48f);
        ringsFont.setColor(1f, 0.85f, 0.1f, 1f);
        ringsFont.draw(batch, "RINGS: " + GameData.getRings(), 0, 260, WORLD_WIDTH, Align.center, false);
        ringsFont.setColor(Color.WHITE);

        drawCharacterCard(cardBounds(0), Character.TAILS);
        drawCharacterCard(cardBounds(1), Character.KNUCKLES);
        drawCharacterCard(cardBounds(2), Character.SILVER);
        drawChiliDogCard(cardBounds(3));

        if (PlatformUtils.hasOnScreenButtons()) {
            BitmapFont backFont = assets.font(48f);
            backFont.draw(batch, "<", BACK_BUTTON_MARGIN, BACK_BUTTON_MARGIN + BACK_BUTTON_SIZE / 2f + 18,
                BACK_BUTTON_SIZE, Align.center, false);
        }

        BitmapFont hint = assets.font(28f);
        String hintText = PlatformUtils.hasOnScreenButtons() ? "Tap an item to buy" : "Click an item to buy  \u2022  ESC to go back";
        hint.draw(batch, hintText, 0, WORLD_HEIGHT - 60, WORLD_WIDTH, Align.center, false);

        if (!message.isEmpty()) {
            BitmapFont msgFont = assets.font(36f);
            msgFont.setColor(1f, 0.4f, 0.3f, 1f);
            msgFont.draw(batch, message, 0, CARD_TOP - 40, WORLD_WIDTH, Align.center, false);
            msgFont.setColor(Color.WHITE);
        }

        batch.end();
    }

    private void drawCharacterCard(Rectangle card, Character character) {
        boolean unlocked = GameData.isUnlocked(character);

        BitmapFont name = assets.font(48f);
        name.draw(batch, character.displayName(), card.x, card.y + 90, card.width, Align.center, false);

        if (character.hasPsychokinesis()) {
            BitmapFont desc = assets.font(24f);
            desc.draw(batch, "Fly for 10s on double-jump.\nTelekinesis destroys enemies.",
                card.x, card.y + 150, card.width, Align.center, false);
        }

        BitmapFont status = assets.font(32f);
        if (unlocked) {
            status.setColor(0.4f, 1f, 0.4f, 1f);
            status.draw(batch, "UNLOCKED", card.x, card.y + card.height - 40, card.width, Align.center, false);
            status.setColor(Color.WHITE);
        } else {
            status.draw(batch, character.unlockCost() + " RINGS", card.x, card.y + card.height - 40, card.width, Align.center, false);
            BitmapFont buy = assets.font(28f);
            buy.draw(batch, PlatformUtils.hasOnScreenButtons() ? "TAP TO UNLOCK" : "CLICK TO UNLOCK",
                card.x, card.y + card.height - 210, card.width, Align.center, false);
        }
    }

    private void drawChiliDogCard(Rectangle card) {
        BitmapFont name = assets.font(48f);
        name.draw(batch, "CHILI DOG", card.x, card.y + 90, card.width, Align.center, false);

        BitmapFont status = assets.font(32f);
        status.draw(batch, GameData.CHILI_DOG_COST + " RINGS", card.x, card.y + card.height - 40, card.width, Align.center, false);

        BitmapFont desc = assets.font(24f);
        desc.draw(batch, "Grants an extra life.\nRespawn on the spot\nwith the rings you had.",
            card.x, card.y + card.height - 130, card.width, Align.center, false);

        BitmapFont owned = assets.font(28f);
        owned.draw(batch, "OWNED: " + GameData.getExtraLives(), card.x, card.y + card.height - 260, card.width, Align.center, false);

        BitmapFont buy = assets.font(28f);
        buy.draw(batch, PlatformUtils.hasOnScreenButtons() ? "TAP TO BUY" : "CLICK TO BUY",
            card.x, card.y + card.height - 320, card.width, Align.center, false);
    }

    private void goBack() {
        game.setScreen(returnTo != null ? returnTo : new MainMenuScreen(game));
    }

    private void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            goBack();
            return;
        }

        if (!Gdx.input.justTouched()) return;

        Vector3 world = camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));

        if (PlatformUtils.hasOnScreenButtons()) {
            Rectangle back = new Rectangle(BACK_BUTTON_MARGIN, BACK_BUTTON_MARGIN, BACK_BUTTON_SIZE, BACK_BUTTON_SIZE);
            if (back.contains(world.x, world.y)) {
                goBack();
                return;
            }
        }

        if (cardBounds(0).contains(world.x, world.y)) {
            buyCharacter(Character.TAILS);
        } else if (cardBounds(1).contains(world.x, world.y)) {
            buyCharacter(Character.KNUCKLES);
        } else if (cardBounds(2).contains(world.x, world.y)) {
            buyCharacter(Character.SILVER);
        } else if (cardBounds(3).contains(world.x, world.y)) {
            buyChiliDog();
        }
    }

    private void buyCharacter(Character character) {
        if (GameData.isUnlocked(character)) return;
        if (GameData.spendRings(character.unlockCost())) {
            GameData.unlock(character);
            assets.ringSfx.play(0.6f);
            showMessage(character.displayName() + " unlocked!");
        } else {
            showMessage("Not enough rings!");
        }
    }

    private void buyChiliDog() {
        if (GameData.spendRings(GameData.CHILI_DOG_COST)) {
            GameData.addExtraLife();
            assets.ringSfx.play(0.6f);
            showMessage("Chili Dog purchased!");
        } else {
            showMessage("Not enough rings!");
        }
    }

    private void showMessage(String text) {
        message = text;
        messageTimer = 2f;
    }

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        batch.dispose();
        shapes.dispose();
    }
}
