package no.sandramoen.libgdx39.utils;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.assets.AssetErrorListener;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Cursor;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.CpuSpriteBatch;
import space.earlygrey.shapedrawer.ShapeDrawer;


public abstract class BaseGame extends Game implements AssetErrorListener {

    private static BaseGame game;
    public static AssetManager assetManager;

    // game assets
    public static ShapeDrawer shape_drawer;
    public static Batch batch;

    // game state
    public static Preferences preferences;
    public static boolean loadPersonalParameters;
    public static boolean isCustomShadersEnabled = true;
    public static boolean isCameraShakeEnabled = true;
    public static boolean isScoreBarEnabled = false;
    public static boolean isGameOverShowEnabled = true;
    public static boolean isHideUI = false;
    public static float voiceVolume = 1f;
    public static float soundVolume = 1.0f;
    public static float musicVolume = 0.75f;
    public static float vibrationStrength = 1f;
    public static final float UNIT_SCALE = 1 / 16f;
    public static final float WORLD_WIDTH = 9f;
    public static final float WORLD_HEIGHT = 10f;
    public static final float MOVEMENT_THRESHOLD = 0.4f;
    public static final boolean DISABLE_RANDOM = false; // Should be true only when testing the fully-fixed state.
    public static float unitScale = 1f;

    // palette
    public static final Color red = new Color(Color.valueOf("#833c27"));
    public static final Color yellow = new Color(Color.valueOf("#e0aa07"));
    public static final Color light_brown = new Color(Color.valueOf("#aa8f72"));
    public static final Color brown = new Color(Color.valueOf("#766047"));
    public static final Color dark_brown = new Color(Color.valueOf("#59422f"));
    public static final Color black = new Color(Color.valueOf("#17082c"));
    public static final Color dark_blue = new Color(Color.valueOf("#3e3785"));
    public static final Color light_blue = new Color(Color.valueOf("#5a7598"));
    public static final Color white = new Color(Color.valueOf("#f5f9ff"));

    /**
     * Single point of configuration to enable all debug drawing.
     */
    public static final boolean DEBUG = false;

    // Box2D
    public static final short BOX2D_ALL = -1;
    public static final short BOX2D_NONE = 0;
    public static final short BOX2D_BALL = 2;


    public BaseGame() {
        game = this;
    }

    public void create() {
        Gdx.input.setInputProcessor(new InputMultiplexer());
        loadGameState();
        new no.sandramoen.libgdx39.utils.AssetLoader();
        batch = new CpuSpriteBatch(4000);
        if(shape_drawer == null)
            shape_drawer = new ShapeDrawer(batch, AssetLoader.textureAtlas.findRegion("whitePixel"));
    }

    public static void setActiveScreen(no.sandramoen.libgdx39.utils.BaseScreen screen) {
        game.setScreen(screen);
    }

    @Override
    public void dispose() {
        super.dispose();
        try {
            assetManager.dispose();
        } catch (Error error) {
            Gdx.app.error(this.getClass().getSimpleName(), error.toString());
        }
    }

    public void error(AssetDescriptor asset, Throwable throwable) {
        Gdx.app.error(this.getClass().getSimpleName(), "Could not load asset: " + asset.fileName, throwable);
    }

    private void loadGameState() {
        no.sandramoen.libgdx39.utils.GameUtils.loadGameState();
        if (!loadPersonalParameters) {
            soundVolume = .75f;
            musicVolume = .5f;
            voiceVolume = 1f;
        }
    }

    public static void create_select_cursor() {
        Pixmap pixmap = new Pixmap(Gdx.files.internal("images/excluded/cursor tool.png"));
        //pixmap.setFilter(Pixmap.Filter.BiLinear);
        int xHotspot = 10, yHotspot = 1;
        Cursor cursor = Gdx.graphics.newCursor(pixmap, xHotspot, yHotspot);
        pixmap.dispose();
        Gdx.graphics.setCursor(cursor);
    }
}
