package feri.zanemersic.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import feri.zanemersic.Main;
import feri.zanemersic.common.GameManager;
import feri.zanemersic.config.GameConfig;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import feri.zanemersic.assets.AssetDescriptors;
import feri.zanemersic.assets.RegionNames;

public class MenuScreen extends ScreenAdapter {
    private final Main game;
    private final AssetManager assetManager;
    private Viewport viewport;
    private Stage stage;
    private Skin skin;
    private TextureAtlas backgroundAtlas;
    private TextureAtlas figureAtlas;
    private int currentFigure = 0;
    private static final String[] PLAYER_FIGURES = {
        RegionNames.RED_FIGURE, RegionNames.BLUE_FIGURE, RegionNames.GREEN_FIGURE, RegionNames.YELLOW_FIGURE
    };

    public MenuScreen(Main game) {
        this.game = game;
        this.assetManager = game.getAssetManager();
    }

    @Override
    public void show() {
        game.playMusic(AssetDescriptors.MENU_MUSIC);
        viewport = new FitViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        stage = new Stage(viewport, game.getBatch());

        skin = assetManager.get(AssetDescriptors.UI_SKIN);
        backgroundAtlas = assetManager.get(AssetDescriptors.BACKGROUND_ATLAS);
        figureAtlas = assetManager.get(AssetDescriptors.FIGURE_ATLAS);

        stage.addActor(createBackground());
        stage.addActor(createUi());

        stage.getRoot().getColor().a = 0f;
        stage.getRoot().addAction(Actions.fadeIn(0.5f));

        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0f,0f,0f, 0f);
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

    private Actor createBackground() {
        Image background = new Image(backgroundAtlas.findRegion(GameManager.INSTANCE.getBackgroundRegion()));
        background.setSize(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        return background;
    }

    private Actor createFigure() {
        Image figure = new Image(figureAtlas.findRegion(PLAYER_FIGURES[currentFigure]));

        figure.addAction(Actions.forever(Actions.sequence(
            Actions.scaleTo(1.5f, 1.5f, 1f, Interpolation.swingOut),
            Actions.scaleTo(1f, 1f, 1f, Interpolation.swingIn)))
        );

        figure.addListener(new ClickListener() {

            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (currentFigure > 2) {
                    currentFigure = 0;
                } else {
                    currentFigure++;
                }
                figure.setDrawable(new TextureRegionDrawable(figureAtlas.findRegion(PLAYER_FIGURES[currentFigure])));
            }
        });

        return figure;
    }

    private Actor createUi() {
        Label title = new Label("MONOPOLY", skin, "white");
        title.setFontScale(4f);
        title.setColor(Color.GOLD);

        TextButton playButton = createButton("PLAY");
        playButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new GameScreen(game));
            }
        });

        TextButton leaderboardButton = createButton("LEADERBOARD");
        leaderboardButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                stage.getRoot().addAction(Actions.sequence(
                    Actions.fadeOut(0.5f),
                    Actions.run(() -> game.setScreen(new LeaderboardScreen(game)))
                ));
            }
        });

        TextButton settingsButton = createButton("SETTINGS");
        settingsButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new SettingsScreen(game));
            }
        });

        TextButton introButton = createButton("INTRO");
        introButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new IntroScreen(game));
            }
        });

        TextButton creditsButton = createButton("CREDITS");
        creditsButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new CreditsScreen(game));
            }
        });

        TextButton quitButton = createButton("QUIT");
        quitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        Table buttonTable = new Table();
        buttonTable.defaults().width(800f).height(120f).padBottom(30f);
        buttonTable.add(playButton).row();
        buttonTable.add(leaderboardButton).row();
        buttonTable.add(settingsButton).row();
        buttonTable.add(introButton).row();
        buttonTable.add(creditsButton).row();
        buttonTable.add(quitButton);


        Table root = new Table();
        root.setFillParent(true);
        root.add(createFigure()).width(128f).height(128f).row();
        root.add(title).padBottom(80f).row();
        root.add(buttonTable);

        return root;
    }

    private TextButton createButton(String text) {
        TextButton button = new TextButton(text, skin);
        button.getLabel().setFontScale(2f);
        return button;
    }
}
