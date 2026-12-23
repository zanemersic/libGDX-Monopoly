package feri.zanemersic.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import feri.zanemersic.Main;
import feri.zanemersic.assets.AssetDescriptors;
import feri.zanemersic.assets.RegionNames;
import feri.zanemersic.common.GameManager;
import feri.zanemersic.common.GameResult;
import feri.zanemersic.config.GameConfig;

public class CreditsScreen extends ScreenAdapter {

    private static final float TEXT_SCALE = 2f;
    private final Main game;
    private final AssetManager assetManager;
    private Viewport viewport;
    private Stage stage;
    private Skin skin;
    private TextureAtlas backgroundAtlas;
    private TextureAtlas figureAtlas;
    private int CurrentFigure = 0;
    private static final String[] PLAYER_FIGURES = {
        RegionNames.RED_FIGURE, RegionNames.BLUE_FIGURE, RegionNames.GREEN_FIGURE, RegionNames.YELLOW_FIGURE
    };

    public CreditsScreen(Main game) {
        this.game = game;
        this.assetManager = game.getAssetManager();
    }

    @Override
    public void show() {
        viewport = new FitViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        stage = new Stage(viewport, game.getBatch());

        skin = assetManager.get(AssetDescriptors.UI_SKIN);
        backgroundAtlas = assetManager.get(AssetDescriptors.BACKGROUND_ATLAS);
        figureAtlas = assetManager.get(AssetDescriptors.FIGURE_ATLAS);

        stage.addActor(createBackground());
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

    private Actor createBackground() {
        Image background = new Image(backgroundAtlas.findRegion(GameManager.INSTANCE.getBackgroundRegion()));
        background.setSize(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        return background;
    }

    private Actor createUi() {
        Label title = new Label("CREDITS", skin, "white");
        Label author = new Label("Developed by Zan Emersic", skin, "white");
        title.setFontScale(3f);
        title.setColor(Color.GOLD);

        TextButton backButton = new TextButton("BACK", skin);
        backButton.getLabel().setFontScale(TEXT_SCALE);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MenuScreen(game));
            }
        });

        Table root = new Table();
        root.setFillParent(true);
        root.add(title).padBottom(30f).row();
        root.add(author).padBottom(30f).row();
        root.add(createFigures()).row();
        root.add(backButton).width(400f).height(120f);

        return root;
    }

    private Actor createFigures() {
        Table figureTable = new Table();
        figureTable.defaults().width(128f).height(128f).padBottom(30f);

        for (int i = 0; i < 4; i++) {
            Image figure = new Image(figureAtlas.findRegion(PLAYER_FIGURES[i]));
            figure.setSize(128f, 128f);
            figure.setOrigin(Align.center);

            figure.addListener(new ClickListener() {

                @Override
                public void clicked(InputEvent event, float x, float y) {
                    figure.addAction(Actions.sequence(
                        Actions.rotateBy(360, 1f)
                        )
                    );
                }
            });

            figureTable.add(figure);
        }
        return figureTable;
    }
}
