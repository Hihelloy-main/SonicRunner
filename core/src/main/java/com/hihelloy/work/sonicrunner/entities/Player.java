package com.hihelloy.work.sonicrunner.entities;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.hihelloy.work.sonicrunner.Assets;
import com.hihelloy.work.sonicrunner.Character;

/**
 * The character currently being controlled -- Sonic, Tails, Knuckles, or
 * Silver (see {@link Character}). Handles gravity-driven jumping and the
 * run/jump animation pair, and can switch between characters at runtime
 * (see {@link #setCharacter}) without resetting position, velocity, or run
 * state. Silver additionally gets a timed flight state (see
 * {@link #startFlying()}) and a telekinesis cast animation (see
 * {@link #startTelekinesisCast()}).
 */
public class Player {

    private static final float GRAVITY = 3100f;
    private static final float JUMP_VELOCITY = 1700f;

    private static final float FLIGHT_DURATION = 10f;
    private static final float FLIGHT_HOVER_HEIGHT = 320f;
    private static final float FLIGHT_RISE_SPEED = 6f;
    private static final float FLIGHT_BOB_SPEED = 3f;
    private static final float FLIGHT_BOB_AMOUNT = 18f;

    private static final float CAST_DURATION = 0.5f;

    /** Center position, in a top-left-origin / y-down coordinate space. */
    public final Vector2 pos = new Vector2();
    public float width;
    public float height;

    private final float groundTopY;
    private float velocityY = 0f;
    private boolean grounded = true;

    private Character character;
    private Animation<TextureRegion> runAnim;
    private Animation<TextureRegion> jumpAnim;
    private Animation<TextureRegion> flyAnim;
    private Animation<TextureRegion> telekinesisAnim;
    private float stateTime = 0f;
    private boolean jumping = false;

    private boolean flying = false;
    private float flightTimeRemaining = 0f;
    private float flightBobTime = 0f;

    private boolean casting = false;
    private float castTimeRemaining = 0f;

    /** Floating "+1" / "x2" style popup shown above the player after a ring or enemy hit. */
    public String popupText = "";
    private float popupTimer = 0f;

    public Player(Assets assets, Character character, float startX, float groundTopY) {
        this.groundTopY = groundTopY;
        this.pos.x = startX;
        setCharacter(character, assets);
        this.pos.y = restingCenterY();
    }

    /** Swaps the active character's sprites in place; position/velocity/run state is untouched. */
    public void setCharacter(Character character, Assets assets) {
        this.character = character;
        float scale = assets.scaleFor(character);
        TextureRegion sample = assets.runFrames(character)[0];
        float newWidth = sample.getRegionWidth() * scale;
        float newHeight = sample.getRegionHeight() * scale;

        this.width = newWidth;
        this.height = newHeight;
        if (grounded) {
            // Keep feet planted on the ground when height changes between characters.
            this.pos.y = restingCenterY();
        }

        this.runAnim = new Animation<>(assets.runFrameDuration(character), assets.runFrames(character));
        this.runAnim.setPlayMode(Animation.PlayMode.LOOP);
        this.jumpAnim = new Animation<>(assets.jumpFrameDuration(character), assets.jumpFrames(character));
        this.jumpAnim.setPlayMode(Animation.PlayMode.LOOP);
        this.flyAnim = new Animation<>(assets.jumpFrameDuration(character), assets.flyFrames(character));
        this.flyAnim.setPlayMode(Animation.PlayMode.LOOP);
        this.telekinesisAnim = new Animation<>(CAST_DURATION / 4f, assets.telekinesisFrames(character));
        this.telekinesisAnim.setPlayMode(Animation.PlayMode.LOOP);

        if (character != Character.SILVER) {
            flying = false;
            casting = false;
        }
    }

    public Character getCharacter() {
        return character;
    }

    private float restingCenterY() {
        return groundTopY - height / 2f;
    }

    public void jump() {
        velocityY = -JUMP_VELOCITY;
        grounded = false;
        jumping = true;
        stateTime = 0f;
    }

    public boolean isGrounded() {
        return grounded;
    }

    /** Starts Silver's timed flight (double-jump). No-op for other characters or if already flying. */
    public void startFlying() {
        if (character != Character.SILVER || flying) return;
        flying = true;
        jumping = false;
        grounded = false;
        velocityY = 0f;
        flightTimeRemaining = FLIGHT_DURATION;
        flightBobTime = 0f;
        stateTime = 0f;
    }

    public boolean isFlying() {
        return flying;
    }

    /** Manually ends flight early (e.g. Right Shift / a screen tap). Falls under
     *  normal gravity from wherever the player currently is, same as when the
     *  flight timer simply runs out. No-op if not currently flying. */
    public void stopFlying() {
        if (!flying) return;
        flying = false;
        velocityY = 0f;
    }

    public float getFlightTimeRemaining() {
        return flightTimeRemaining;
    }

    /** Plays Silver's brief telekinesis-cast pose. Purely visual; doesn't affect physics. */
    public void startTelekinesisCast() {
        if (character != Character.SILVER) return;
        casting = true;
        castTimeRemaining = CAST_DURATION;
        stateTime = 0f;
    }

    public void update(float delta) {
        if (flying) {
            flightTimeRemaining -= delta;
            flightBobTime += delta;
            float hoverY = restingCenterY() - FLIGHT_HOVER_HEIGHT + MathUtils.sin(flightBobTime * FLIGHT_BOB_SPEED) * FLIGHT_BOB_AMOUNT;
            pos.y = MathUtils.lerp(pos.y, hoverY, Math.min(1f, FLIGHT_RISE_SPEED * delta));
            if (flightTimeRemaining <= 0f) {
                flying = false;
                velocityY = 0f;
            }
        } else {
            velocityY += GRAVITY * delta;
            pos.y += velocityY * delta;
            float restY = restingCenterY();
            if (pos.y >= restY) {
                pos.y = restY;
                velocityY = 0f;
                if (!grounded) {
                    jumping = false;
                    stateTime = 0f;
                }
                grounded = true;
            }
        }
        stateTime += delta;

        if (casting) {
            castTimeRemaining -= delta;
            if (castTimeRemaining <= 0f) casting = false;
        }

        if (popupTimer > 0f) {
            popupTimer -= delta;
            if (popupTimer <= 0f) popupText = "";
        }
    }

    public void showPopup(String text, float seconds) {
        popupText = text;
        popupTimer = seconds;
    }

    public Rectangle bounds() {
        return new Rectangle(pos.x - width / 2f, pos.y - height / 2f, width, height);
    }

    public void draw(SpriteBatch batch) {
        TextureRegion frame = casting
            ? telekinesisAnim.getKeyFrame(stateTime)
            : flying
                ? flyAnim.getKeyFrame(stateTime)
                : jumping
                    ? jumpAnim.getKeyFrame(stateTime)
                    : runAnim.getKeyFrame(stateTime);

        batch.draw(frame, pos.x - width / 2f, pos.y - height / 2f, width, height);
    }
}
