package feri.zanemersic.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.SequenceAction;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import feri.zanemersic.Main;
import feri.zanemersic.assets.AssetDescriptors;
import feri.zanemersic.assets.RegionNames;
import feri.zanemersic.common.GameManager;
import feri.zanemersic.config.GameConfig;

public class GameScreen extends ScreenAdapter {
    private static final float TILE_SIZE = 128f;
    private static final int TILES_PER_SIDE = 8;
    private static final float BOARD_SIZE = TILE_SIZE * TILES_PER_SIDE;
    private static final float BOARD_X = (GameConfig.WORLD_WIDTH - BOARD_SIZE) / 2f;
    private static final float BOARD_Y = (GameConfig.WORLD_HEIGHT - BOARD_SIZE) / 2f;

    private static final float FIGURE_SIZE = 88f;
    private static final float STEP_DURATION = 0.125f;

    // igralci: 0 = rdec, 1 = moder, 2 = zelen, 3 = rumen
    private static final String[] PLAYER_FIGURES = {
        RegionNames.RED_FIGURE, RegionNames.BLUE_FIGURE, RegionNames.GREEN_FIGURE, RegionNames.YELLOW_FIGURE
    };
    private static final String[] PLAYER_NAMES = { "RED", "BLUE", "GREEN", "YELLOW" };
    private static final Color[] PLAYER_COLORS = {
        new Color(1f, 0.35f, 0.35f, 1f), Color.SKY, Color.LIME, Color.GOLD
    };

    private static final float[][] FIGURE_OFFSETS = {
        { -4f, 40f },   // igralec 0: zgoraj levo
        { 44f, 40f },   // igralec 1: zgoraj desno
        { -4f, -2f },   // igralec 2: spodaj levo
        { 44f, -2f }    // igralec 3: spodaj desno
    };

    private final Main game;
    private final AssetManager assetManager;
    private Viewport viewport;
    private Stage stage;
    private Skin skin;
    private TextureAtlas backgroundAtlas;
    private TextureAtlas tileAtlas;
    private TextureAtlas figureAtlas;

    private int playerCount;
    private Image[] figures;
    private int[] positions;
    private int currentPlayer = 0;
    private boolean moving = false;

    private Label turnLabel;
    private Label diceLabel;
    private TextButton rollButton;

    public GameScreen(Main game) {
        this.game = game;
        this.assetManager = game.getAssetManager();
    }

    @Override
    public void show() {
        game.playMusic(AssetDescriptors.GAME_MUSIC);

        viewport = new FitViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        stage = new Stage(viewport, game.getBatch());

        skin = assetManager.get(AssetDescriptors.UI_SKIN);
        backgroundAtlas = assetManager.get(AssetDescriptors.BACKGROUND_ATLAS);
        tileAtlas = assetManager.get(AssetDescriptors.TILE_ATLAS);
        figureAtlas = assetManager.get(AssetDescriptors.FIGURE_ATLAS);

        playerCount = GameManager.INSTANCE.getPlayerCount();

        createBackground();
        createBoard();
        createFigures();
        createHud();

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


    private void createBackground() {
        Image background = new Image(backgroundAtlas.findRegion(GameManager.INSTANCE.getBackgroundRegion()));
        background.setSize(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        stage.addActor(background);
    }

    private void createBoard() {
        for (int i = 0; i < GameConfig.BOARD_LAYOUT.length; i++) {
            Vector2 position = tilePosition(i);
            Image tile = new Image(tileAtlas.findRegion(GameConfig.BOARD_LAYOUT[i]));
            tile.setSize(TILE_SIZE, TILE_SIZE);
            tile.setPosition(position.x, position.y);
            stage.addActor(tile);
        }
    }

    private void createFigures() {
        figures = new Image[playerCount];
        positions = new int[playerCount];

        for (int player = 0; player < playerCount; player++) {
            Image figure = new Image(figureAtlas.findRegion(PLAYER_FIGURES[player]));
            figure.setSize(FIGURE_SIZE, FIGURE_SIZE);
            Vector2 position = figurePosition(7, player);
            figure.setPosition(position.x, position.y);
            figures[player] = figure;
            stage.addActor(figure);
        }
    }

    private void createHud() {
        turnLabel = new Label("", skin, "white");
        turnLabel.setFontScale(1.5f);

        diceLabel = new Label("?", skin, "white");
        diceLabel.setFontScale(6f);

        rollButton = new TextButton("ROLL", skin);
        rollButton.getLabel().setFontScale(2f);
        rollButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                rollDice();
            }
        });

        Table center = new Table();
        center.setFillParent(true);
        center.add(turnLabel).padBottom(40f).row();
        center.add(diceLabel).padBottom(40f).row();
        center.add(rollButton).width(400f).height(120f);
        stage.addActor(center);

        TextButton menuButton = new TextButton("MENU", skin);
        menuButton.getLabel().setFontScale(2f);
        menuButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MenuScreen(game));
            }
        });

        Table corner = new Table();
        corner.setFillParent(true);
        corner.top().left().pad(40f);
        corner.add(menuButton).width(300f).height(100f);
        stage.addActor(corner);

        updateTurnLabel();
    }


    private void rollDice() {
        if (moving) return;
        moving = true;
        rollButton.setDisabled(true);

        game.playSound(AssetDescriptors.SOUND_DICE_HIT);

        final int roll = MathUtils.random(1, 12);

        SequenceAction spin = Actions.sequence();
        for (int i = 0; i < 8; i++) {
            spin.addAction(Actions.run(() -> diceLabel.setText(String.valueOf(MathUtils.random(1, 12)))));
            spin.addAction(Actions.delay(0.06f));
        }
        spin.addAction(Actions.run(() -> {
            diceLabel.setText(String.valueOf(roll));
            moveFigure(roll);
        }));
        diceLabel.addAction(spin);
    }

    private void moveFigure(int steps) {
        final int player = currentPlayer;
        int start = positions[player];
        SequenceAction walk = Actions.sequence();

        for (int step = 1; step <= steps; step++) {
            int tile = (start + step) % GameConfig.BOARD_LAYOUT.length;
            Vector2 target = figurePosition(tile, player);
            walk.addAction(Actions.moveTo(target.x, target.y, STEP_DURATION, Interpolation.pow2Out));
            walk.addAction(Actions.run(() -> game.playSound(AssetDescriptors.SOUND_FIGURE_MOVE)));
            walk.addAction(Actions.delay(0.025f));
        }

        positions[player] = (start + steps) % GameConfig.BOARD_LAYOUT.length;
        walk.addAction(Actions.run(() -> nextTurn()));
        figures[player].addAction(walk);
    }

    private void nextTurn() {
        currentPlayer = (currentPlayer + 1) % playerCount;
        updateTurnLabel();
        moving = false;
        rollButton.setDisabled(false);
    }

    private void updateTurnLabel() {
        turnLabel.setText(PLAYER_NAMES[currentPlayer] + "'S TURN");
        turnLabel.setColor(PLAYER_COLORS[currentPlayer]);
    }

    private Vector2 tilePosition(int index) {
        int col;
        int row;
        if (index <= 7) {
            col = index;
            row = 0;
        } else if (index <= 14) {
            col = 7;
            row = index - 7;
        } else if (index <= 21) {
            col = 21 - index;
            row = 7;
        } else {
            col = 0;
            row = 28 - index;
        }
        return new Vector2(BOARD_X + col * TILE_SIZE, BOARD_Y + row * TILE_SIZE);
    }

    private Vector2 figurePosition(int tileIndex, int player) {
        Vector2 tile = tilePosition(tileIndex);
        return tile.add(FIGURE_OFFSETS[player][0], FIGURE_OFFSETS[player][1]);
    }
}
