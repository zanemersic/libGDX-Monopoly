package feri.zanemersic;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import feri.zanemersic.assets.AssetDescriptors;
import feri.zanemersic.common.GameManager;
import feri.zanemersic.screen.IntroScreen;
import com.badlogic.gdx.audio.Sound;

public class Main extends Game {
    private AssetManager assetManager;
    private SpriteBatch batch;
    private Music currentMusic;

    @Override
    public void create() {
        assetManager = new AssetManager();

        assetManager.load(AssetDescriptors.BACKGROUND_ATLAS);
        assetManager.load(AssetDescriptors.FIGURE_ATLAS);
        assetManager.load(AssetDescriptors.PARTICLE_ATLAS);
        assetManager.load(AssetDescriptors.TILE_ATLAS);

        assetManager.load(AssetDescriptors.FONT);

        assetManager.load(AssetDescriptors.EXPLOSION_EFFECT);
        assetManager.load(AssetDescriptors.MONEY_GAIN_EFFECT);
        assetManager.load(AssetDescriptors.MONEY_LOST_EFFECT);
        assetManager.load(AssetDescriptors.SKIP_EFFECT);

        assetManager.load(AssetDescriptors.SOUND_DICE_HIT);
        assetManager.load(AssetDescriptors.SOUND_FIGURE_MOVE);
        assetManager.load(AssetDescriptors.SOUND_GAME_START);
        assetManager.load(AssetDescriptors.SOUND_LOST);
        assetManager.load(AssetDescriptors.SOUND_MONEY_LOST);
        assetManager.load(AssetDescriptors.SOUND_MONEY_RECEIVED);
        assetManager.load(AssetDescriptors.SOUND_PROPERTY_PURCHASED);
        assetManager.load(AssetDescriptors.SOUND_UPGRADE);

        assetManager.load(AssetDescriptors.MENU_MUSIC);
        assetManager.load(AssetDescriptors.GAME_MUSIC);

        assetManager.load(AssetDescriptors.SOUND_TILE_BLANK);
        assetManager.load(AssetDescriptors.SOUND_TILE_BANK);
        assetManager.load(AssetDescriptors.SOUND_TILE_DESTROY);
        assetManager.load(AssetDescriptors.SOUND_TILE_FEE);
        assetManager.load(AssetDescriptors.SOUND_TILE_JAIL);
        assetManager.load(AssetDescriptors.SOUND_TILE_MONEY);
        assetManager.load(AssetDescriptors.SOUND_TILE_PROPERTY);
        assetManager.load(AssetDescriptors.SOUND_TILE_ROBBERY);
        assetManager.load(AssetDescriptors.SOUND_TILE_SHIELD);
        assetManager.load(AssetDescriptors.SOUND_TILE_SKIP);
        assetManager.load(AssetDescriptors.SOUND_TILE_START);
        assetManager.load(AssetDescriptors.SOUND_TILE_SWITCH);
        assetManager.load(AssetDescriptors.SOUND_TILE_TREASURE);
        assetManager.load(AssetDescriptors.SOUND_TILE_TROPHY);

        assetManager.load(AssetDescriptors.SOUND_UI_BUTTON_CLICK);
        assetManager.load(AssetDescriptors.SOUND_UI_MENU_CLOSE);
        assetManager.load(AssetDescriptors.SOUND_UI_MENU_OPEN);

        assetManager.load(AssetDescriptors.UI_SKIN);

        assetManager.finishLoading();

        batch = new SpriteBatch();

        setScreen(new IntroScreen(this));
    }

    public AssetManager getAssetManager() {
        return assetManager;
    }

    public SpriteBatch getBatch() {
        return batch;
    }

    public void playMusic(AssetDescriptor<Music> descriptor) {
        Music music = assetManager.get(descriptor);

        if (music != currentMusic) {
            if (currentMusic != null) {
                currentMusic.stop();
            }
            currentMusic = music;
            currentMusic.setLooping(true);
            currentMusic.setVolume(0.5f);
        }

        updateMusic();
    }

    public void updateMusic() {
        if (currentMusic == null) return;

        if (GameManager.INSTANCE.isMusicOn()) {
            if (!currentMusic.isPlaying()) {
                currentMusic.play();
            }
        } else {
            currentMusic.pause();
        }
    }

    public void playSound(AssetDescriptor<Sound> descriptor) {
        if (GameManager.INSTANCE.isSoundOn()) {
            assetManager.get(descriptor).play();
        }
    }

    @Override
    public void dispose() {
        super.dispose();

        if (assetManager != null) {
            assetManager.dispose();
        }

        batch.dispose();
    }
}
