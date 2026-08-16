package com.hihelloy.work.sonicrunner.entities;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.hihelloy.work.sonicrunner.Assets;

/** A ground enemy that walks toward the player and can be stomped for rings. */
public class Motobug {

    private static final float SCALE = 4f;
    private static final float FRAME_TIME = 1f / 8f;

    /** How long the telekinesis lift-and-obliterate animation takes. */
    private static final float DESTROY_DURATION = 0.5f;
    private static final float DESTROY_LIFT_HEIGHT = 220f;
    private static final float DESTROY_SPINS = 2f;

    public final Vector2 pos = new Vector2();
    public final float width;
    public final float height;
    public boolean dead = false;

    private final Animation<TextureRegion> runAnim;
    private float stateTime = 0f;

    private boolean beingDestroyed = false;
    private float destroyTimer = 0f;

    public Motobug(Assets assets, float x, float y) {
        TextureRegion sample = assets.motobugRun[0];
        this.width = sample.getRegionWidth() * SCALE;
        this.height = sample.getRegionHeight() * SCALE;
        this.pos.set(x, y);
        this.runAnim = new Animation<>(FRAME_TIME, assets.motobugRun);
        this.runAnim.setPlayMode(Animation.PlayMode.LOOP);
    }

    /** Grabbed by Silver's telekinesis: lifts into the air, spins, and fades out. */
    public void startDestruction() {
        if (beingDestroyed) return;
        beingDestroyed = true;
        destroyTimer = 0f;
    }

    public boolean isBeingDestroyed() {
        return beingDestroyed;
    }

    public void update(float delta) {
        if (beingDestroyed) {
            destroyTimer += delta;
            if (destroyTimer >= DESTROY_DURATION) dead = true;
            return;
        }
        stateTime += delta;
    }

    public Rectangle bounds() {
        return new Rectangle(pos.x - width / 2f, pos.y - height / 2f, width, height);
    }

    public void draw(SpriteBatch batch) {
        TextureRegion frame = runAnim.getKeyFrame(stateTime);

        if (!beingDestroyed) {
            batch.draw(frame, pos.x - width / 2f, pos.y - height / 2f, width, height);
            return;
        }

        float t = Math.min(1f, destroyTimer / DESTROY_DURATION);
        float liftY = pos.y - DESTROY_LIFT_HEIGHT * t;
        float rotation = t * 360f * DESTROY_SPINS;
        float scale = 1f - t * 0.5f;

        batch.setColor(1f, 1f, 1f, 1f - t);
        batch.draw(frame,
            pos.x - width / 2f, liftY - height / 2f,
            width / 2f, height / 2f,
            width, height,
            scale, scale,
            rotation);
        batch.setColor(1f, 1f, 1f, 1f);
    }
}
