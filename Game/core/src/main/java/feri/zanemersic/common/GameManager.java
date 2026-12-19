package feri.zanemersic.common;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;

import java.util.Comparator;

import feri.zanemersic.config.GameConfig;

public class GameManager {
    public static final GameManager INSTANCE = new GameManager();
    private static final String PREFS_NAME = "Monopoly";
    private static final String MUSIC_ON_KEY = "musicOn";
    private static final String SOUND_ON_KEY = "soundOn";
    private static final String PLAYER_COUNT_KEY = "playerCount";
    private static final String BACKGROUND_KEY = "background";
    private static final String RESULTS_FILE = "scores.json";
    private static final String DEFAULT_RESULTS_FILE = "data/default-scores.json";

    private final Preferences prefs;
    private final Json json;

    private boolean musicOn;
    private boolean soundOn;
    private int playerCount;
    private int backgroundIndex;

    private Array<GameResult> results;

    private GameManager() {
        prefs = Gdx.app.getPreferences(PREFS_NAME);

        musicOn = prefs.getBoolean(MUSIC_ON_KEY, true);
        soundOn = prefs.getBoolean(SOUND_ON_KEY, true);
        playerCount = MathUtils.clamp(prefs.getInteger(PLAYER_COUNT_KEY, GameConfig.MIN_PLAYERS),
            GameConfig.MIN_PLAYERS, GameConfig.MAX_PLAYERS);
        backgroundIndex = MathUtils.clamp(prefs.getInteger(BACKGROUND_KEY, 0),
            0, GameConfig.BACKGROUNDS.length - 1);

        json = new Json();
        json.setOutputType(JsonWriter.OutputType.json);
        loadResults();
    }

    public boolean isMusicOn() {
        return musicOn;
    }

    public void setMusicOn(boolean musicOn) {
        this.musicOn = musicOn;
        prefs.putBoolean(MUSIC_ON_KEY, musicOn);
        prefs.flush();
    }

    public boolean isSoundOn() {
        return soundOn;
    }

    public void setSoundOn(boolean soundOn) {
        this.soundOn = soundOn;
        prefs.putBoolean(SOUND_ON_KEY, soundOn);
        prefs.flush();
    }

    public int getPlayerCount() {
        return playerCount;
    }

    public void setPlayerCount(int playerCount) {
        this.playerCount = playerCount;
        prefs.putInteger(PLAYER_COUNT_KEY, playerCount);
        prefs.flush();
    }

    public int getBackgroundIndex() {
        return backgroundIndex;
    }

    public void setBackgroundIndex(int backgroundIndex) {
        this.backgroundIndex = backgroundIndex;
        prefs.putInteger(BACKGROUND_KEY, backgroundIndex);
        prefs.flush();
    }

    public String getBackgroundRegion() {
        return GameConfig.BACKGROUNDS[backgroundIndex];
    }


    public Array<GameResult> getResults() {
        return results;
    }

    public void addResult(GameResult result) {
        results.add(result);
        sortResults();
        saveResults();
    }

    @SuppressWarnings("unchecked")
    private void loadResults() {
        FileHandle file = Gdx.files.local(RESULTS_FILE);
        boolean firstRun = !file.exists();

        if (firstRun) {
            file = Gdx.files.internal(DEFAULT_RESULTS_FILE);
        }

        results = json.fromJson(Array.class, GameResult.class, file);
        sortResults();

        if (firstRun) {
            saveResults();
        }
    }

    private void saveResults() {
        FileHandle file = Gdx.files.local(RESULTS_FILE);
        String text = json.toJson(results, Array.class, GameResult.class);
        file.writeString(json.prettyPrint(text), false);
    }

    private void sortResults() {
        results.sort(new Comparator<GameResult>() {
            @Override
            public int compare(GameResult a, GameResult b) {
                return Integer.compare(b.money, a.money);
            }
        });
    }
}
