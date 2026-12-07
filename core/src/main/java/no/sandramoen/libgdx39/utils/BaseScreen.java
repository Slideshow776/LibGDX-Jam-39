package no.sandramoen.libgdx39.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.g2d.CpuSpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Box2DDebugRenderer;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import box2dLight.Light;
import box2dLight.RayHandler;


public abstract class BaseScreen implements Screen, InputProcessor {
    private static final float TIME_STEP = 1f / 60f;
    private float accumulator = 0f;

    protected Stage mainStage;
    protected Stage uiStage;
    protected Table uiTable;
    protected ShapeRenderer shape_renderer;
    private boolean pause;

    protected float dtModifier = 1f;
    public World world;
    protected Box2DDebugRenderer debugRenderer;
    protected RayHandler rayHandler;
    protected boolean isBox2d = true;
    protected boolean isBox2dDebug = true;

    protected CpuSpriteBatch batch;

    public BaseScreen() {
        batch = new CpuSpriteBatch(4000);
        mainStage = new Stage(new ExtendViewport(BaseGame.WORLD_WIDTH - 1f, BaseGame.WORLD_HEIGHT - 1f)
            , batch
        );
        mainStage.getCamera().position.add(0.5f, 0.5f, 0f);

        uiTable = new Table();
        uiTable.setFillParent(true);
        uiStage = new Stage();
        uiStage.setViewport(new ScreenViewport());
        uiStage.addActor(uiTable);

        shape_renderer = new ShapeRenderer();

        World.setVelocityThreshold(1.0f);
        world = new World(new Vector2(0f, -9.81f), true);
        world.setContactListener(new CollisionListener());

        debugRenderer = new Box2DDebugRenderer();

        RayHandler.setGammaCorrection(true);
        rayHandler = new RayHandler(world);
        rayHandler.setCulling(true);

        Light.setGlobalContactFilter(
            BaseGame.BOX2D_ALL,
            BaseGame.BOX2D_ALL,
            BaseGame.BOX2D_ALL
        );
        float amount = 0.05f;
        rayHandler.setAmbientLight(amount, amount, amount, 1f);
        rayHandler.setBlurNum(1);
        rayHandler.setShadows(true);

        initialize();
    }


    public abstract void initialize();


    public abstract void update(float delta);


    @Override
    public void render(float delta) {
        if (!pause) {
            mainStage.act(delta * dtModifier);
            if (isBox2d)
                rayHandler.update();
            update(delta * dtModifier);
        }

        ScreenUtils.clear(0.1f, 0.4f, 0.4f, 1f);

        mainStage.getViewport().apply();
        mainStage.draw();

        if (isBox2d && !pause) {
            if (isBox2dDebug)
                debugRenderer.render(world, mainStage.getCamera().combined);

            accumulator += delta * dtModifier;
            while(accumulator >= TIME_STEP) {
                world.step(TIME_STEP, 6, 2);
                accumulator -= TIME_STEP;
            }

            rayHandler.setCombinedMatrix(mainStage.getCamera().combined, 0f, 0f, mainStage.getCamera().viewportWidth, mainStage.getCamera().viewportHeight);
            rayHandler.render();
        }

        uiStage.act();
        uiStage.getViewport().apply();
        uiStage.draw();

        Gdx.graphics.setTitle(Gdx.graphics.getFramesPerSecond() + " FPS");
    }


    @Override
    public void show() {
        InputMultiplexer im = (InputMultiplexer) Gdx.input.getInputProcessor();
        im.addProcessor(this);
        im.addProcessor(uiStage);
        im.addProcessor(mainStage);
    }

    @Override
    public void hide() {
        InputMultiplexer im = (InputMultiplexer) Gdx.input.getInputProcessor();
        im.removeProcessor(this);
        im.removeProcessor(uiStage);
        im.removeProcessor(mainStage);
    }

    @Override
    public void resize(int width, int height) {
        mainStage.getViewport().update(width, height, true);
        mainStage.getCamera().position.add(0.5f, 0.5f, 0f);
        uiStage.getViewport().update(width, height, true);
    }


    @Override
    public void pause() {
        pause = true;
    }

    @Override
    public void resume() {
        pause = false;
    }


    @Override
    public void dispose() {
        shape_renderer.dispose();
        mainStage.dispose();
        uiStage.dispose();
        world.dispose();
        debugRenderer.dispose();
        rayHandler.dispose();
    }

    public void toggleWorldDebug() {
        toggleDebug(mainStage);
        isBox2dDebug = !isBox2dDebug;
    }

    public void toggleDebug(Stage stage) {
        for (Actor actor : stage.getActors()) {
            actor.setDebug(!actor.getDebug());
        }
    }


    @Override
    public boolean keyDown(int keycode) {
        return false;
    }

    @Override
    public boolean keyUp(int keycode) {
        return false;
    }

    @Override
    public boolean keyTyped(char character) {
        return false;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        return false;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        return false;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        return false;
    }

    @Override
    public boolean mouseMoved(int screenX, int screenY) {
        return false;
    }

    @Override
    public boolean scrolled(float amountX, float amountY) {
        return false;
    }

    @Override
    public boolean touchCancelled(int screenX, int screenY, int pointer, int button) {
        return false;
    }
}
