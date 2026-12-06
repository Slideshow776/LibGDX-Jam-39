package no.sandramoen.libgdx39.screens.gameplay;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import no.sandramoen.libgdx39.actors.*;
import no.sandramoen.libgdx39.gui.BaseProgressBar;
import no.sandramoen.libgdx39.utils.BaseActor;
import no.sandramoen.libgdx39.utils.BaseScreen;

public class LevelScreen extends BaseScreen {

    private BaseActor overlay;
    private Ball ball;

    private BaseProgressBar score_bar;


    public LevelScreen() {}


    @Override
    public void initialize() {
        // audio

        // actors
        /*overlay = new Background("whitePixel", uiStage);
        overlay.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        overlay.setColor(Color.BLACK);
        overlay.addAction(Actions.sequence(Actions.fadeOut(0.25f)));*/

        ball = new Ball(4.5f, 5f, mainStage, world);

        // gui
        initialize_gui();
    }


    @Override
    public void update(float delta) {
        //ball.setPosition(new Vector2(4.5f, 5f));
    }


    @Override
    public boolean keyDown(int keycode) {
        if (keycode == Keys.ESCAPE || keycode == Keys.Q) {
            Gdx.app.exit();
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
