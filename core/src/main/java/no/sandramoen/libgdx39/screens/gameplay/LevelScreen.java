package no.sandramoen.libgdx39.screens.gameplay;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.math.Vector2;

import no.sandramoen.libgdx39.actors.*;
import no.sandramoen.libgdx39.gui.BaseProgressBar;
import no.sandramoen.libgdx39.utils.AssetLoader;
import no.sandramoen.libgdx39.utils.BaseActor;
import no.sandramoen.libgdx39.utils.BaseGame;
import no.sandramoen.libgdx39.utils.BaseScreen;

public class LevelScreen extends BaseScreen {

    private TiledMapActor tilemap;

    private BaseActor overlay;
    private Ball ball;

    private BaseProgressBar score_bar;


    public LevelScreen() {
    }


    @Override
    public void initialize() {
        tilemap = new TiledMapActor(AssetLoader.level0, mainStage);

        // audio

        // background
        /*overlay = new Background("whitePixel", uiStage);
        overlay.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        overlay.setColor(Color.BLACK);
        overlay.addAction(Actions.sequence(Actions.fadeOut(0.25f)));*/

        // actors
        initializeMapActors("impassable");
        ball = new Ball(4.5f, 5f, mainStage, world);


        // gui
        initialize_gui();
    }


    @Override
    public void update(float delta) {
        ball.setPosition(new Vector2(4.5f, 5f));

        // check ball lost
        if (ball.is_lost) {
            BaseGame.setActiveScreen(new LevelScreen());
        }
    }


    @Override
    public boolean keyDown(int keycode) {
        if (keycode == Keys.ESCAPE || keycode == Keys.Q) {
            Gdx.app.exit();
        } else if (keycode == Keys.R) {
            dispose();
            BaseGame.setActiveScreen(new LevelScreen());
        } else if (keycode == Keys.F1) {
            toggleWorldDebug();
            System.out.println("toggleWorldDebug()");
        } else if (keycode == Keys.F2) {
            toggleDebug(uiStage);
            System.out.println("toggleDebug(uiStage)");
        }

        return super.keyDown(keycode);
    }


    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        Vector2 world_position = mainStage.screenToStageCoordinates(new Vector2(screenX, screenY));

        overlay.setOpacity(0f);

        return super.touchDown(screenX, screenY, pointer, button);
    }


    private void initializeMapActors(String propertyName) {
        String layerName = "actors";

        if (tilemap.getTileList(layerName, propertyName).size() <= 0) {
            System.out.println("Warning: could not find any properties named: " + propertyName);
            return;
        }

        for (MapObject mapObject : tilemap.getTileList(layerName, propertyName)) {
            MapProperties mapProperties = mapObject.getProperties();
            float x = mapProperties.get("x", Float.class) * BaseGame.UNIT_SCALE;
            float y = mapProperties.get("y", Float.class) * BaseGame.UNIT_SCALE;
            float width = mapProperties.get("width", Float.class) * BaseGame.UNIT_SCALE;
            float height = mapProperties.get("height", Float.class) * BaseGame.UNIT_SCALE;
            String actualPropertyName = mapProperties.get("name", String.class);

            if (actualPropertyName.equals("wall")) {
                new Wall(x, y, width, height, mainStage, world);
            }
             else if (actualPropertyName.equals("lose_sensor")) {
                new LoseSensor(x, y, width, height, mainStage, world);
            }/* else if (actualPropertyName.equals("bottom")) {
                ImpassableTerrain impassable = new ImpassableTerrain(x, y, width, height, mainStage, engine, world, "b");
                impassables.add(impassable);
            }*/
        }
    }


    private void initialize_gui() {
        // resources setup

        //score_label = new TextraLabel("test", AssetLoader.getLabelStyle("Play-Bold20white"));

        // ui setup
        uiTable.defaults()
            .padTop(Gdx.graphics.getHeight() * .02f)
        ;

        uiTable.add()
            .padTop(Gdx.graphics.getHeight() * .1f)
            .row()
        ;

        score_bar = new BaseProgressBar(0f, Gdx.graphics.getHeight() * 0.975f, uiStage);
        score_bar.setOpacity(0f);

        //uiTable.add(score_label);
        //uiTable.setDebug(true);
    }
}
