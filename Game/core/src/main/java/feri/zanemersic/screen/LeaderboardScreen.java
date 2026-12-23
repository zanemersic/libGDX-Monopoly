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
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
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

public class LeaderboardScreen extends ScreenAdapter {

    private static final float TEXT_SCALE = 2f;
    private static final float ICON_SIZE = 64f;
    private static final float RANK_WIDTH = 200f;    // "20." = 3 znaki po 64
    private static final float NAME_WIDTH = 520f;    // 8 znakov po 64
    private static final float MONEY_WIDTH = 400f;
    private static final float ROW_HEIGHT = ICON_SIZE + 12f;     // ikona + pad zgoraj in spodaj
    private static final float LIST_HEIGHT = 7.5f * ROW_HEIGHT;
    private static final Color BRONZE = new Color(0.80f, 0.50f, 0.20f, 1f);

    private final Main game;
    private final AssetManager assetManager;
    private Viewport viewport;
    private Stage stage;
    private Skin skin;
    private TextureAtlas backgroundAtlas;
    private TextureAtlas figureAtlas;
    private TextureAtlas particleAtlas;
    private ScrollPane scrollPane;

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

        stage.setScrollFocus(scrollPane);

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
        root.add(createScorePanel()).padBottom(30f).row();
        root.add(backButton).width(400f).height(120f);

        return root;
    }
    private Table createScorePanel() {
        Table header = createHeader();
        Table rows = createRows();

        scrollPane = new ScrollPane(rows, skin);
        scrollPane.setScrollingDisabled(true, false);
        scrollPane.setFadeScrollBars(false);
        scrollPane.setScrollbarsOnTop(true);

        Table panel = new Table();
        panel.setBackground(skin.newDrawable("base", new Color(0f, 0f, 0f, 0.6f)));
        panel.pad(20f, 50f, 20f, 50f);
        panel.add(header).row();
        panel.add(scrollPane).width(rows.getPrefWidth()).height(LIST_HEIGHT);

        return panel;
    }

    private Table createHeader() {
        Table header = new Table();
        header.defaults().pad(6f, 20f, 6f, 20f);

        header.add(createLabel("#", Color.SKY, Align.right, TEXT_SCALE)).width(RANK_WIDTH);
        header.add().width(ICON_SIZE);
        header.add(createLabel("PLAYER", Color.SKY, Align.left, TEXT_SCALE)).width(NAME_WIDTH);
        header.add(createLabel("MONEY", Color.SKY, Align.right, TEXT_SCALE)).width(MONEY_WIDTH);
        header.add().width(ICON_SIZE);

        return header;
    }

    private Table createRows() {
        Table rows = new Table();
        rows.defaults().pad(6f, 20f, 6f, 20f);

        Array<GameResult> results = GameManager.INSTANCE.getResults();
        for (int i = 0; i < 5 && i < results.size; i++) {
            GameResult result = results.get(i);
            Color color = rankColor(i);
            float size = textSize(i);

            rows.add(createLabel((i + 1) + ".", color, Align.right, TEXT_SCALE)).width(RANK_WIDTH);
            rows.add(new Image(figureAtlas.findRegion(result.figure))).size(ICON_SIZE);
            rows.add(createLabel(result.name, color, Align.left, size)).width(NAME_WIDTH);
            rows.add(createLabel(String.valueOf(result.money), color, Align.right, TEXT_SCALE)).width(MONEY_WIDTH);
            rows.add(new Image(particleAtlas.findRegion(RegionNames.VFX_COIN_FACE))).size(ICON_SIZE);
            rows.row();
        }

        return rows;
    }

    private Label createLabel(String text, Color color, int align, float size) {
        Label label = new Label(text, skin, "white");
        label.setColor(color);
        label.setAlignment(align);
        label.setFontScale(size);
        return label;
    }

    private Color rankColor(int index) {
        if (index == 0) return Color.GOLD;
        if (index == 1) return Color.LIGHT_GRAY;
        if (index == 2) return BRONZE;
        return Color.WHITE;
    }

    private float textSize(int index) {
        if (index == 0) return TEXT_SCALE + 2f;
        return TEXT_SCALE;
    }
}
