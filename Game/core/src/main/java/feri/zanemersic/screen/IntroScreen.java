package feri.zanemersic.screen;

import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import feri.zanemersic.Main;
import feri.zanemersic.assets.AssetDescriptors;
import feri.zanemersic.common.GameManager;
import feri.zanemersic.config.GameConfig;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import feri.zanemersic.assets.RegionNames;
import com.badlogic.gdx.Gdx;

public class IntroScreen extends ScreenAdapter {
    private final Main game;
    private final AssetManager assetManager;
    private Viewport viewport;
    private Stage stage;
    private TextureAtlas tileAtlas;
    private Skin skin;
    private TextureAtlas backgroundAtlas;
    private float elapsed = 0f;
    private static final float TILE_SIZE = 128f;
    private static final int TILES_PER_SIDE = 8;
    private static final float BOARD_SIZE = TILE_SIZE * TILES_PER_SIDE;
    private static final float BOARD_X = (GameConfig.WORLD_WIDTH - BOARD_SIZE) / 2f;
    private static final float BOARD_Y = (GameConfig.WORLD_HEIGHT - BOARD_SIZE) / 2f;
    private static final float BACKGROUND_ZOOM = 2.5f;
    private static final float BOARD_START = 2.8f;
    private static final float INTRO_DURATION = 7.5f;

    public IntroScreen(Main game) {
        this.game = game;
        this.assetManager = game.getAssetManager();
    }

    @Override
    public void show() {
        game.playMusic(AssetDescriptors.MENU_MUSIC);
        viewport = new FitViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        stage = new Stage(viewport, game.getBatch());

        backgroundAtlas = assetManager.get(AssetDescriptors.BACKGROUND_ATLAS);
        createBackground();

        tileAtlas = assetManager.get(AssetDescriptors.TILE_ATLAS);
        createBoard();

        skin = assetManager.get(AssetDescriptors.UI_SKIN);
        createTitle();

        stage.getRoot().addAction(Actions.sequence(
            Actions.delay(INTRO_DURATION - 0.5f),
            Actions.fadeOut(0.5f)
        ));

        Gdx.input.setInputProcessor(stage);

        stage.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MenuScreen(game));
            }
        });
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0f, 0f, 0f, 0f);

        elapsed += delta;
        if (elapsed > INTRO_DURATION) {
            game.setScreen(new MenuScreen(game));
            return;
        }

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

    private void createBoard() {
        for (int i = 0; i < GameConfig.BOARD_LAYOUT.length; i++) {

            int col;
            int row;
            if (i <= 7) {
                col = i;
                row = 0;
            } else if (i <= 14) {
                col = 7;
                row = i - 7;
            } else if (i <= 21) {
                col = 21 - i;
                row = 7;
            } else {
                col = 0;
                row = 28 - i;
            }

            float x = BOARD_X + col * TILE_SIZE;
            float y = BOARD_Y + row * TILE_SIZE;

            Image tile = new Image(tileAtlas.findRegion(GameConfig.BOARD_LAYOUT[i]));
            tile.setSize(TILE_SIZE, TILE_SIZE);

            tile.setPosition(x, GameConfig.WORLD_HEIGHT);

            tile.addAction(Actions.sequence(
                Actions.delay((27 - i) * 0.08f + BOARD_START),
                Actions.moveTo(x, y, 0.4f, Interpolation.bounceOut)
            ));

            stage.addActor(tile);
        }
    }

    private void createTitle() {
        Label title = new Label("MONOPOLY", skin, "white");
        title.setFontScale(2.5f);
        title.setColor(Color.GOLD);

        Container<Label> titleContainer = new Container<>(title);
        titleContainer.setTransform(true);
        titleContainer.pack();
        titleContainer.setOrigin(Align.center);

        titleContainer.setPosition(
            (GameConfig.WORLD_WIDTH - titleContainer.getWidth()) / 2f,
            (GameConfig.WORLD_HEIGHT - titleContainer.getHeight()) / 2f
        );

        titleContainer.setScale(0.5f);
        titleContainer.getColor().a = 0f;

        titleContainer.addAction(Actions.sequence(
            Actions.delay(BOARD_START + 2.6f),
            Actions.fadeIn(0.6f),
            Actions.scaleTo(1f, 1f, 0.6f, Interpolation.swingOut)
        ));

        stage.addActor(titleContainer);
    }

    private void createBackground() {
        Image background = new Image(backgroundAtlas.findRegion(GameManager.INSTANCE.getBackgroundRegion()));
        background.setSize(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);

        background.setScale(BACKGROUND_ZOOM);
        background.setPosition(0f, GameConfig.WORLD_HEIGHT * (1f - BACKGROUND_ZOOM));
        background.getColor().a = 0f;

        background.addAction(Actions.sequence(
            Actions.fadeIn(0.5f),
            Actions.moveTo(0f, 0f, 1.5f, Interpolation.sine),
            Actions.scaleTo(1f, 1f, 0.8f, Interpolation.pow2Out)
        ));

        stage.addActor(background);
    }
}
