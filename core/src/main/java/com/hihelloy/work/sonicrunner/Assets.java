package com.hihelloy.work.sonicrunner;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;

public class Assets implements Disposable {

    public Texture chemicalBg;
    public Texture platforms;
    public Texture sonicSheet;
    public Texture tailsSheet;
    public Texture knucklesSheet;
    public Texture silverSheet;
    public Texture ringSheet;
    public Texture motobugSheet;

    public TextureRegion[] sonicRun;
    public TextureRegion[] sonicJump;
    public TextureRegion[] tailsRun;
    public TextureRegion[] tailsJump;
    public TextureRegion[] knucklesRun;
    public TextureRegion[] knucklesJump;
    public TextureRegion[] silverRun;
    public TextureRegion[] silverJump;
    public TextureRegion[] silverFly;
    public TextureRegion[] silverTelekinesis;
    public TextureRegion[] ringSpin;
    public TextureRegion[] motobugRun;

    public Sound destroySfx;
    public Sound hurtSfx;
    public Sound hyperRingSfx;
    public Sound jumpSfx;
    public Sound ringSfx;
    public Music citySong;

    private BitmapFont maniaFont;
    private static final float FONT_BASE_SIZE = 100f;

    public void load() {
        chemicalBg = new Texture(Gdx.files.internal("graphics/chemical-bg.png"));
        chemicalBg.setFilter(TextureFilter.Linear, TextureFilter.Linear);

        platforms = new Texture(Gdx.files.internal("graphics/platforms.png"));
        platforms.setFilter(TextureFilter.Linear, TextureFilter.Linear);

        sonicSheet = new Texture(Gdx.files.internal("graphics/sonic.png"));
        sonicSheet.setFilter(TextureFilter.Nearest, TextureFilter.Nearest);

        tailsSheet = new Texture(Gdx.files.internal("graphics/tails.png"));
        tailsSheet.setFilter(TextureFilter.Nearest, TextureFilter.Nearest);

        knucklesSheet = new Texture(Gdx.files.internal("graphics/knuckles.png"));
        knucklesSheet.setFilter(TextureFilter.Nearest, TextureFilter.Nearest);

        silverSheet = new Texture(Gdx.files.internal("graphics/silver.png"));
        silverSheet.setFilter(TextureFilter.Nearest, TextureFilter.Nearest);

        ringSheet = new Texture(Gdx.files.internal("graphics/ring.png"));
        ringSheet.setFilter(TextureFilter.Nearest, TextureFilter.Nearest);

        motobugSheet = new Texture(Gdx.files.internal("graphics/motobug.png"));
        motobugSheet.setFilter(TextureFilter.Nearest, TextureFilter.Nearest);

        TextureRegion[][] sonicGrid = TextureRegion.split(sonicSheet,
            sonicSheet.getWidth() / 8, sonicSheet.getHeight() / 2);
        sonicRun = sonicGrid[0];
        sonicJump = sonicGrid[1];
        for (TextureRegion r : sonicRun) r.flip(false, true);
        for (TextureRegion r : sonicJump) r.flip(false, true);

        TextureRegion[][] tailsGrid = TextureRegion.split(tailsSheet,
            tailsSheet.getWidth() / 8, tailsSheet.getHeight() / 2);
        tailsRun = tailsGrid[0];
        tailsJump = tailsGrid[1];
        for (TextureRegion r : tailsRun) r.flip(false, true);
        for (TextureRegion r : tailsJump) r.flip(false, true);

        TextureRegion[][] knucklesGrid = TextureRegion.split(knucklesSheet,
            knucklesSheet.getWidth() / 4, knucklesSheet.getHeight() / 2);
        knucklesRun = knucklesGrid[0];
        knucklesJump = knucklesGrid[1];
        for (TextureRegion r : knucklesRun) r.flip(false, true);
        for (TextureRegion r : knucklesJump) r.flip(false, true);

        TextureRegion[][] silverGrid = TextureRegion.split(silverSheet,
            silverSheet.getWidth() / 4, silverSheet.getHeight() / 4);
        silverRun = silverGrid[0];
        silverJump = silverGrid[1];
        silverFly = silverGrid[2];
        silverTelekinesis = silverGrid[3];
        for (TextureRegion r : silverRun) r.flip(false, true);
        for (TextureRegion r : silverJump) r.flip(false, true);
        for (TextureRegion r : silverFly) r.flip(false, true);
        for (TextureRegion r : silverTelekinesis) r.flip(false, true);

        ringSpin = sliceRow(ringSheet, 16);
        motobugRun = sliceRow(motobugSheet, 5);

        destroySfx = Gdx.audio.newSound(Gdx.files.internal("sounds/Destroy.wav"));
        hurtSfx = Gdx.audio.newSound(Gdx.files.internal("sounds/Hurt.wav"));
        hyperRingSfx = Gdx.audio.newSound(Gdx.files.internal("sounds/HyperRing.wav"));
        jumpSfx = Gdx.audio.newSound(Gdx.files.internal("sounds/Jump.wav"));
        ringSfx = Gdx.audio.newSound(Gdx.files.internal("sounds/Ring.wav"));
        citySong = Gdx.audio.newMusic(Gdx.files.internal("sounds/city.mp3"));
        citySong.setLooping(true);
        citySong.setVolume(0.2f);

        maniaFont = new BitmapFont(Gdx.files.internal("fonts/mania.fnt"),
            Gdx.files.internal("fonts/mania.png"), true);
        maniaFont.getRegion().getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear);
    }

    private static TextureRegion[] sliceRow(Texture sheet, int frameCount) {
        TextureRegion[] frames = new TextureRegion[frameCount];
        int height = sheet.getHeight();
        int width = sheet.getWidth();
        int prevX = 0;
        for (int i = 0; i < frameCount; i++) {
            int nextX = Math.round((float) width * (i + 1) / frameCount);
            TextureRegion region = new TextureRegion(sheet, prevX, 0, nextX - prevX, height);
            region.flip(false, true);
            frames[i] = region;
            prevX = nextX;
        }
        return frames;
    }

    public BitmapFont font(float size) {
        maniaFont.getData().setScale(size / FONT_BASE_SIZE);
        return maniaFont;
    }

    public TextureRegion[] runFrames(Character character) {
        switch (character) {
            case TAILS: return tailsRun;
            case KNUCKLES: return knucklesRun;
            case SILVER: return silverRun;
            default: return sonicRun;
        }
    }

    public TextureRegion[] jumpFrames(Character character) {
        switch (character) {
            case TAILS: return tailsJump;
            case KNUCKLES: return knucklesJump;
            case SILVER: return silverJump;
            default: return sonicJump;
        }
    }

    public TextureRegion[] flyFrames(Character character) {
        return character == Character.SILVER ? silverFly : jumpFrames(character);
    }

    public TextureRegion[] telekinesisFrames(Character character) {
        return character == Character.SILVER ? silverTelekinesis : jumpFrames(character);
    }

    public float scaleFor(Character character) {
        switch (character) {
            case TAILS: return 5.25f;
            case KNUCKLES: return 2.2f;
            case SILVER: return 0.8f;
            default: return 4f;
        }
    }

    public float runFrameDuration(Character character) {
        switch (character) {
            case TAILS: return 1f / 15f;
            case KNUCKLES: return 1f / 10f;
            case SILVER: return 1f / 8f;
            default: return 1f / 30f;
        }
    }

    public float jumpFrameDuration(Character character) {
        switch (character) {
            case TAILS: return 1f / 12f;
            case KNUCKLES: return 1f / 6f;
            case SILVER: return 1f / 8f;
            default: return 1f / 100f;
        }
    }

    @Override
    public void dispose() {
        chemicalBg.dispose();
        platforms.dispose();
        sonicSheet.dispose();
        tailsSheet.dispose();
        knucklesSheet.dispose();
        silverSheet.dispose();
        ringSheet.dispose();
        motobugSheet.dispose();
        destroySfx.dispose();
        hurtSfx.dispose();
        hyperRingSfx.dispose();
        jumpSfx.dispose();
        ringSfx.dispose();
        citySong.dispose();
        maniaFont.dispose();
    }
}
