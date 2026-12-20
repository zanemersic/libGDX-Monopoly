package feri.zanemersic.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.ButtonGroup;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import feri.zanemersic.Main;
import feri.zanemersic.assets.AssetDescriptors;
import feri.zanemersic.common.GameManager;
import feri.zanemersic.config.GameConfig;

public class SettingsScreen extends ScreenAdapter {

    private static final float TEXT_SCALE = 2f;
    private static final float BUTTON_HEIGHT = 100f;

    private final Main game;
    private final AssetManager assetManager;
    private Viewport viewport;
    private Stage stage;
    private Skin skin;
    private TextureAtlas backgroundAtlas;
    private TextButton.TextButtonStyle toggleStyle;

    private Image background;
    private Label backgroundName;

    public SettingsScreen(Main game) {
        this.game = game;
        this.assetManager = game.getAssetManager();
    }

    @Override
    public void show() {
        viewport = new FitViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        stage = new Stage(viewport, game.getBatch());

        skin = assetManager.get(AssetDescriptors.UI_SKIN);
        backgroundAtlas = assetManager.get(AssetDescriptors.BACKGROUND_ATLAS);

        toggleStyle = new TextButton.TextButtonStyle(skin.get("toggle", TextButton.TextButtonStyle.class));
        toggleStyle.checkedFontColor = Color.WHITE;
        toggleStyle.checkedOverFontColor = Color.WHITE;

        background = createBackground();
        stage.addActor(background);
        stage.addActor(createUi());

        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0f, 0f, 0f, 0f);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void hide() {
        dispose();
    }

    @Override
    public void dispose() {
        stage.dispose();
    }

    private Image createBackground() {
        Image image = new Image(backgroundAtlas.findRegion(GameManager.INSTANCE.getBackgroundRegion()));
        image.setSize(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        return image;
    }

    private Actor createUi() {
        Label title = createLabel("SETTINGS", Color.GOLD);
        title.setFontScale(3f);

        TextButton backButton = createButton("BACK");
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MenuScreen(game));
            }
        });

        Table panel = new Table();
        panel.setBackground(skin.newDrawable("base", new Color(0f, 0f, 0f, 0.6f)));
        panel.pad(30f, 60f, 30f, 60f);
        panel.defaults().pad(15f).left();

        panel.add(createLabel("PLAYERS", Color.SKY));
        panel.add(createPlayersControl()).row();

        panel.add(createLabel("BOARD", Color.SKY));
        panel.add(createBackgroundControl()).row();

        panel.add(createLabel("MUSIC", Color.SKY));
        panel.add(createMusicControl()).width(200f).height(BUTTON_HEIGHT).row();

        panel.add(createLabel("SOUND", Color.SKY));
        panel.add(createSoundControl()).width(200f).height(BUTTON_HEIGHT);

        Table root = new Table();
        root.setFillParent(true);
        root.add(title).padBottom(30f).row();
        root.add(panel).padBottom(30f).row();
        root.add(backButton).width(400f).height(120f);

        return root;
    }

    private Table createPlayersControl() {
        final ButtonGroup<TextButton> group = new ButtonGroup<>();
        Table table = new Table();

        for (int count = GameConfig.MIN_PLAYERS; count <= GameConfig.MAX_PLAYERS; count++) {
            TextButton button = createToggleButton(String.valueOf(count));
            group.add(button);
            table.add(button).width(120f).height(BUTTON_HEIGHT).padRight(20f);
        }

        group.setChecked(String.valueOf(GameManager.INSTANCE.getPlayerCount()));

        ChangeListener listener = new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                TextButton checked = group.getChecked();
                if (checked == null) return;
                GameManager.INSTANCE.setPlayerCount(Integer.parseInt(checked.getText().toString()));
            }
        };
        for (TextButton button : group.getButtons()) {
            button.addListener(listener);
        }

        return table;
    }

    private Table createBackgroundControl() {
        TextButton previousButton = createButton("<");
        previousButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                changeBackground(-1);
            }
        });

        TextButton nextButton = createButton(">");
        nextButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                changeBackground(1);
            }
        });

        backgroundName = createLabel(GameConfig.BACKGROUND_NAMES[GameManager.INSTANCE.getBackgroundIndex()], Color.WHITE);
        backgroundName.setAlignment(Align.center);

        Table table = new Table();
        table.add(previousButton).width(100f).height(BUTTON_HEIGHT);
        table.add(backgroundName).width(500f);
        table.add(nextButton).width(100f).height(BUTTON_HEIGHT);
        return table;
    }

    private void changeBackground(int direction) {
        int count = GameConfig.BACKGROUNDS.length;
        int index = (GameManager.INSTANCE.getBackgroundIndex() + direction + count) % count;
        GameManager.INSTANCE.setBackgroundIndex(index);

        backgroundName.setText(GameConfig.BACKGROUND_NAMES[index]);
        background.setDrawable(new TextureRegionDrawable(backgroundAtlas.findRegion(GameConfig.BACKGROUNDS[index])));
    }

    private TextButton createMusicControl() {
        boolean on = GameManager.INSTANCE.isMusicOn();
        final TextButton button = createToggleButton(on ? "ON" : "OFF");
        button.setChecked(on);

        button.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                boolean musicOn = button.isChecked();
                GameManager.INSTANCE.setMusicOn(musicOn);
                game.updateMusic();
                button.setText(musicOn ? "ON" : "OFF");
            }
        });
        return button;
    }

    private TextButton createSoundControl() {
        boolean on = GameManager.INSTANCE.isSoundOn();
        final TextButton button = createToggleButton(on ? "ON" : "OFF");
        button.setChecked(on);

        button.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                boolean soundOn = button.isChecked();
                GameManager.INSTANCE.setSoundOn(soundOn);
                button.setText(soundOn ? "ON" : "OFF");
            }
        });
        return button;
    }

    private Label createLabel(String text, Color color) {
        Label label = new Label(text, skin, "white");
        label.setFontScale(TEXT_SCALE);
        label.setColor(color);
        return label;
    }

    private TextButton createButton(String text) {
        TextButton button = new TextButton(text, skin);
        button.getLabel().setFontScale(TEXT_SCALE);
        return button;
    }

    private TextButton createToggleButton(String text) {
        TextButton button = new TextButton(text, toggleStyle);
        button.getLabel().setFontScale(TEXT_SCALE);
        return button;
    }
}
