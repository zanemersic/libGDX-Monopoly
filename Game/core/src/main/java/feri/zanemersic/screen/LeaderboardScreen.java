package feri.zanemersic.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import feri.zanemersic.Main;
import feri.zanemersic.assets.AssetDescriptors;
import feri.zanemersic.assets.RegionNames;
import feri.zanemersic.config.GameConfig;

public class LeaderboardScreen extends ScreenAdapter {

    private static final float TEXT_SCALE = 2f;
    private static final float ICON_SIZE = 64f;
    private static final float RANK_WIDTH = 140f;
    private static final float NAME_WIDTH = 560f;
    private static final float MONEY_WIDTH = 400f;
    private static final Color BRONZE = new Color(0.80f, 0.50f, 0.20f, 1f);
    private static final Result[] RESULTS = {
        new Result("MAJA", RegionNames.RED_FIGURE, 12450),
        new Result("LUKA", RegionNames.BLUE_FIGURE, 9800),
        new Result("NIKA", RegionNames.GREEN_FIGURE, 8320),
        new Result("TIM", RegionNames.YELLOW_FIGURE, 7150),
        new Result("EVA", RegionNames.BLUE_FIGURE, 6400),
        new Result("JAKA", RegionNames.RED_FIGURE, 5275),
        new Result("SARA", RegionNames.YELLOW_FIGURE, 3900),
        new Result("ANZE", RegionNames.GREEN_FIGURE, 2150)
    };

    private final Main game;
    private final AssetManager assetManager;
    private Viewport viewport;
    private Stage stage;
    private Skin skin;
    private TextureAtlas backgroundAtlas;
    private TextureAtlas figureAtlas;
    private TextureAtlas particleAtlas;

    public LeaderboardScreen(Main game) {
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
        particleAtlas = assetManager.get(AssetDescriptors.PARTICLE_ATLAS);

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
        Image background = new Image(backgroundAtlas.findRegion(RegionNames.BACKGROUND_3));
        background.setSize(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        return background;
    }

    private Actor createUi() {
        Label title = new Label("LEADERBOARD", skin, "white");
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
        root.add(createScoreTable()).padBottom(30f).row();
        root.add(backButton).width(400f).height(120f);

        return root;
    }

    private Table createScoreTable() {
        Table table = new Table();
        table.setBackground(skin.newDrawable("base", new Color(0f, 0f, 0f, 0.6f)));
        table.pad(20f, 50f, 20f, 50f);
        table.defaults().pad(6f, 20f, 6f, 20f);

        table.add(createLabel("#", Color.SKY, Align.right)).width(RANK_WIDTH);
        table.add();
        table.add(createLabel("PLAYER", Color.SKY, Align.left)).width(NAME_WIDTH);
        table.add(createLabel("MONEY", Color.SKY, Align.right)).width(MONEY_WIDTH);
        table.add();
        table.row();

        for (int i = 0; i < RESULTS.length; i++) {
            Result result = RESULTS[i];
            Color color = rankColor(i);

            table.add(createLabel((i + 1) + ".", color, Align.right)).width(RANK_WIDTH);
            table.add(new Image(figureAtlas.findRegion(result.figure))).size(ICON_SIZE);
            table.add(createLabel(result.name, color, Align.left)).width(NAME_WIDTH);
            table.add(createLabel(String.valueOf(result.money), color, Align.right)).width(MONEY_WIDTH);
            table.add(new Image(particleAtlas.findRegion(RegionNames.VFX_COIN_FACE))).size(ICON_SIZE);
            table.row();
        }

        return table;
    }

    private Label createLabel(String text, Color color, int align) {
        Label label = new Label(text, skin, "white");
        label.setFontScale(TEXT_SCALE);
        label.setColor(color);
        label.setAlignment(align);
        return label;
    }

    private Color rankColor(int index) {
        if (index == 0) return Color.GOLD;
        if (index == 1) return Color.LIGHT_GRAY;
        if (index == 2) return BRONZE;
        return Color.WHITE;
    }

    private static class Result {
        final String name;
        final String figure;
        final int money;

        Result(String name, String figure, int money) {
            this.name = name;
            this.figure = figure;
            this.money = money;
        }
    }
}
