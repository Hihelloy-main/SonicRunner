package com.hihelloy.work.sonicrunner.entities;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.hihelloy.work.sonicrunner.Assets;

/** A spinning collectible ring. */
public class Ring {

    private static final float SCALE = 4f;
    private static final float FRAME_TIME = 1f / 30f;

    public final Vector2 pos = new Vector2();
    public final float width;
    public final float height;
    public boolean collected = false;

    private final Animation<TextureRegion> spinAnim;
    private float stateTime = 0f;

    public Ring(Assets assets, float x, float y) {
        TextureRegion sample = assets.ringSpin[0];
        this.width = sample.getRegionWidth() * SCALE;
        this.height = sample.getRegionHeight() * SCALE;
        this.pos.set(x, y);
        this.spinAnim = new Animation<>(FRAME_TIME, assets.ringSpin);
        this.spinAnim.setPlayMode(Animation.PlayMode.LOOP);
    }

    public void update(float delta) {
        stateTime += delta;
    }

    public Rectangle bounds() {
        return new Rectangle(pos.x - width / 2f, pos.y - height / 2f, width, height);
    }

    public void draw(SpriteBatch batch) {
        TextureRegion frame = spinAnim.getKeyFrame(stateTime);
        batch.draw(frame, pos.x - width / 2f, pos.y - height / 2f, width, height);
    }
}
