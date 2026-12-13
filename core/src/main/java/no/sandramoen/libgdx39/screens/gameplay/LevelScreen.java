package no.sandramoen.libgdx39.screens.gameplay;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.objects.PolygonMapObject;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.utils.UIUtils;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.github.tommyettinger.textra.TextraLabel;
import com.github.tommyettinger.textra.TypingLabel;
import no.sandramoen.libgdx39.actors.*;
import no.sandramoen.libgdx39.actors.particles.ParticleActor;
import no.sandramoen.libgdx39.actors.pinball.Ball;
import no.sandramoen.libgdx39.actors.pinball.BashToy;
import no.sandramoen.libgdx39.actors.pinball.LoseSensor;
import no.sandramoen.libgdx39.actors.pinball.Plunger;
import no.sandramoen.libgdx39.actors.pinball.bumpers.ActiveBumper;
import no.sandramoen.libgdx39.actors.pinball.DropTarget;
import no.sandramoen.libgdx39.actors.pinball.bumpers.PassiveBumper;
import no.sandramoen.libgdx39.actors.pinball.flippers.LeftFlipper;
import no.sandramoen.libgdx39.actors.pinball.flippers.RightFlipper;
import no.sandramoen.libgdx39.utils.AssetLoader;
import no.sandramoen.libgdx39.utils.BaseActor;
import no.sandramoen.libgdx39.utils.BaseGame;
import no.sandramoen.libgdx39.utils.BaseScreen;
import no.sandramoen.libgdx39.utils.GameUtils;

import java.util.ArrayList;

public class LevelScreen extends BaseScreen {

    private TiledMapActor tilemap;

    private TextraLabel score_label;
    private TypingLabel slap_label;
    private Stack slap_stack;
    private TextraLabel num_balls_left_label;

    private BaseActor overlay;
    private Ball ball;
    private Array<LeftFlipper> left_flippers;
    private Array<RightFlipper> right_flippers;
    private Array<PolygonObstacle> polygon_obstacles;
    private Array<ActiveBumper> active_bumpers;
    private Array<PassiveBumper> passive_bumpers;
    private Array<DropTarget> drop_targets;
    private Array<BashToy> bash_toys;

    private Vector3 _original_camera_position;
    private int score;
    private int slap_level;
    private Plunger plunger;
    private boolean is_flippers_disabled = false;
    private boolean is_tilted = false;
    private boolean is_game_over = false;
    private boolean is_win = false;
    private final int TILT_LEVEL = 5;
    private int num_balls_left = 3;
    private Vector2 ball_starting_position;
    private float game_over_time_delay = 0f;
    private final float GAME_OVER_TIME_TARGET = 2f;

    public LevelScreen() {
    }


    @Override
    public void initialize() {
        Gdx.input.setCatchKey(Keys.SPACE, true);
        Gdx.input.setCatchKey(Keys.DOWN, true);

        tilemap = new TiledMapActor(AssetLoader.level0, mainStage);

        // audio
        GameUtils.playLoopingMusic(AssetLoader.ambient_loop, BaseGame.musicVolume * 0.5f);
        GameUtils.playLoopingMusic(AssetLoader.level_music, BaseGame.musicVolume);
        AssetLoader.teleport_sounds.random().play(BaseGame.soundVolume, MathUtils.random(0.8f, 1.2f), 0f);
        mainStage.addAction(Actions.sequence(Actions.delay(1f), Actions.run(() -> AssetLoader.john_sheppard_atlantis_secrets_sound.play(BaseGame.soundVolume))));

        // background
        overlay = new Background("whitePixel", uiStage);
        overlay.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        overlay.setColor(Color.BLACK);
        overlay.addAction(Actions.sequence(Actions.fadeOut(0.25f)));


        Background background = new Background("whitePixel", mainStage);
        background.setColor(new Color(Color.valueOf("#17082c")));

        // actors
        left_flippers = new Array<LeftFlipper>();
        right_flippers = new Array<RightFlipper>();
        drop_targets = new Array<DropTarget>();
        passive_bumpers = new Array<PassiveBumper>();
        active_bumpers = new Array<ActiveBumper>();
        bash_toys = new Array<BashToy>();
        _initializeMapActors("wall");
        _initializeMapActors("left_flipper");
        _initializeMapActors("right_flipper");
        _initializeMapActors("passive_bumper");
        _initializeMapActors("active_bumper");
        //_initializeMapActors("plunger");
        _initializeMapActors("drop_target");
        _initializeMapActors("bash_toy");
        ball_starting_position = new Vector2(BaseGame.WORLD_WIDTH - 0.7f, 4.25f);
        ball = new Ball(ball_starting_position.x, ball_starting_position.y, mainStage, world);

        polygon_obstacles = new Array<>();
        ArrayList<PolygonMapObject> mapPolyList = tilemap.getPolygonList();
        for (PolygonMapObject pmo: mapPolyList) {
            polygon_obstacles.add(new PolygonObstacle(mainStage, pmo, world));
        }

        Background vignette = new Background("720_circle_inverted", mainStage);
        float size = 11f;
        vignette.setSize(size, size);
        vignette.centerAtPosition(BaseGame.WORLD_WIDTH / 2, BaseGame.WORLD_HEIGHT / 2 + 0.0f);
        vignette.setColor(Color.BLACK);
        vignette.getColor().a = 0.75f;

        // gui
        _initialize_gui();
        _original_camera_position = new Vector3(mainStage.getCamera().position);
    }


    @Override
    public void update(float delta) {
        if (is_game_over)
            game_over_time_delay += delta;

        if (ball.is_lost) {
            if (num_balls_left > 0)
                _reset();
            else
                _game_over();
            return;
        }

        // count score
        for (PassiveBumper bumper : passive_bumpers){
            score += bumper.score;
            bumper.score = 0;
        }
        for (ActiveBumper bumper : active_bumpers){
            score += bumper.score;
            bumper.score = 0;
        }

        int num_targets_dropped = 0;
        for (DropTarget target : drop_targets) {
            score += target.score;
            target.score = 0;
            if (target.is_dropped)
                num_targets_dropped++;
        }
        if (num_targets_dropped >= drop_targets.size)
            _set_win();
        for (BashToy toy : bash_toys){
            score += toy.score;
            toy.score = 0;
        }
        score_label.setText(""+score);

        // slap label
        if (slap_level == 0 && !is_win && !is_game_over &&  !is_flippers_disabled) {
            slap_stack.addAction(Actions.alpha(0f, 0.25f));
        } else if (slap_level > TILT_LEVEL && !is_tilted) {
            slap_label.setText("{CROWD=25;3}[#833c27]TILT!!!{ENDCROWD}");
            slap_label.skipToTheEnd();
            slap_stack.addAction(Actions.alpha(1f, 0.75f));
            is_flippers_disabled = true;
            is_tilted = true;
            AssetLoader.self_destruct_sound.play(BaseGame.soundVolume, MathUtils.random(0.9f, 1.1f), 0f);
            AssetLoader.level_music.pause();
        } else if (slap_level > 1 && !is_flippers_disabled){
            if (!AssetLoader.off_world_alarm.isPlaying()) {
                AssetLoader.off_world_alarm.setVolume(BaseGame.soundVolume);
                AssetLoader.off_world_alarm.play();
            }
            slap_label.setText("{SHAKE=1;3}[#e0aa07]DANGER!{ENDSHAKE}");
            slap_label.skipToTheEnd();
            slap_stack.getColor().a = 0;
            slap_stack.addAction(Actions.alpha(1f, 0.75f));
        }
    }


    @Override
    public boolean keyDown(int keycode) {
        if (keycode == Keys.ESCAPE || (UIUtils.shift() && keycode == Keys.Q)) {
            Gdx.app.exit();
        } else if(is_game_over && game_over_time_delay >= GAME_OVER_TIME_TARGET){
            tilemap.changeMap(0);
            overlay.addAction(Actions.sequence(
                Actions.fadeIn(0.25f),
                Actions.run(() -> {
                    BaseGame.setActiveScreen(new LevelScreen());
                })
            ));
        } else if (UIUtils.shift() && keycode == Keys.R) {
            overlay.addAction(Actions.sequence(
                Actions.fadeIn(0.25f),
                Actions.run(() -> {
                    BaseGame.setActiveScreen(new LevelScreen());
                })
            ));
        } else if (keycode == Keys.F1) {
            toggleWorldDebug();
            System.out.println("toggleWorldDebug()");
        } else if (keycode == Keys.F2) {
            toggleDebug(uiStage);
            System.out.println("toggleDebug(uiStage)");
        }

        if (keycode == Keys.CONTROL_LEFT || keycode == Keys.LEFT || keycode == Keys.A) {
            if (!is_flippers_disabled)
                for (LeftFlipper flipper : left_flippers) {
                    flipper.activate();
                    AssetLoader.door_sound.play(BaseGame.soundVolume, MathUtils.random(0.8f, 1f), 0f);
                }
        }
        if (keycode == Keys.CONTROL_RIGHT || keycode == Keys.RIGHT || keycode == Keys.D) {
            if (!is_flippers_disabled)
                for (RightFlipper flipper : right_flippers) {
                    flipper.activate();
                    AssetLoader.door_sound.play(BaseGame.soundVolume, MathUtils.random(1f, 1.2f), 0f);
                }
        }
        if (keycode == Keys.SPACE || keycode == Keys.DOWN || keycode == Keys.S) {
            plunger.press();
            AssetLoader.dexgun_charge_sound.play(BaseGame.soundVolume, MathUtils.random(0.8f, 1.2f), 0f);
        }
        if (keycode == Keys.ENTER || keycode == Keys.UP || keycode == Keys.W) { // slap save
            slap_level++;
            ball.body.applyLinearImpulse(
                MathUtils.random(-0.2f, 0.2f),
                0f,
                ball.body.getWorldCenter().x,
                ball.body.getWorldCenter().y,
                true
            );

            ball.isShakyCam = true;
            ball.addAction(Actions.sequence(
                Actions.delay(0.5f),
                Actions.run(() -> {
                    ball.isShakyCam = false;
                    _reset_camera_position();
                }),
                Actions.delay(0.5f),
                Actions.run(() -> slap_level--),
                Actions.delay(2f),
                Actions.run(() -> slap_level = 0)
            ));
        }

        return super.keyDown(keycode);
    }


    @Override
    public boolean keyUp(int keycode) {
        if (keycode == Keys.CONTROL_LEFT || keycode == Keys.LEFT || keycode == Keys.A) {
            for (LeftFlipper flipper : left_flippers)
                flipper.deactivate();
        }
        if (keycode == Keys.CONTROL_RIGHT || keycode == Keys.RIGHT || keycode == Keys.D) {
            for (RightFlipper flipper : right_flippers)
                flipper.deactivate();
        }
        if (keycode == Keys.SPACE || keycode == Keys.DOWN || keycode == Keys.S) {
            plunger.release();
            AssetLoader.dexgun_charge_sound.stop();
            AssetLoader.dex_gun_sounds.random().play(BaseGame.soundVolume, MathUtils.random(0.8f, 1.2f), 0f);
            ball.isShakyCam = true;
            ball.addAction(Actions.sequence(
                Actions.delay(0.5f),
                Actions.run(() -> {
                    ball.isShakyCam = false;
                    _reset_camera_position();
            })));
        }
        return super.keyUp(keycode);
    }


    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        Vector2 world_position = mainStage.screenToStageCoordinates(new Vector2(screenX, screenY));

        //overlay.setOpacity(0f);

        return super.touchDown(screenX, screenY, pointer, button);
    }


    private void _reset_camera_position() {
        mainStage.getCamera().position.x = _original_camera_position.x;
        mainStage.getCamera().position.y = _original_camera_position.y;
    }


    private void _initializeMapActors(String propertyName) {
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
            float rotation = 0f;
            if (mapProperties.get("rotation", Float.class) != null)
                rotation = mapProperties.get("rotation", Float.class);
            String actualPropertyName = mapProperties.get("name", String.class);

            if (actualPropertyName.equals("wall")) {
                new Wall(x, y, width, height, rotation, mainStage, world);
            } else if (actualPropertyName.equals("lose_sensor")) {
                new LoseSensor(x, y, width, height, mainStage, world);
            } else if (actualPropertyName.equals("left_flipper")) {
                left_flippers.add(new LeftFlipper(x, y, width, height, rotation, mainStage, world));
            } else if (actualPropertyName.equals("right_flipper")) {
                right_flippers.add(new RightFlipper(x, y, width, height, rotation, mainStage, world));
            } else if (actualPropertyName.equals("passive_bumper")) {
                passive_bumpers.add(new PassiveBumper(x, y, width, mainStage, world));
            } else if (actualPropertyName.equals("active_bumper")) {
                active_bumpers.add(new ActiveBumper(x, y, width, mainStage, world));
            } else if (actualPropertyName.equals("plunger")) {
                plunger = new Plunger(x, y, width, height, mainStage, world);
            } else if (actualPropertyName.equals("drop_target")) {
                drop_targets.add(new DropTarget(x, y, width, height, rotation, mainStage, world));
            } else if (actualPropertyName.equals("bash_toy")) {
                bash_toys.add(new BashToy(x, y, width, height, rotation, mainStage, world));
            }
        }
    }


    private void _reset() {
        slap_level = 0;
        num_balls_left--;
        ball.is_lost = false;
        is_flippers_disabled = false;
        is_tilted = false;
        is_game_over = false;
        is_win = false;
        AssetLoader.iris_hit_sound.play(BaseGame.soundVolume, MathUtils.random(0.8f, 1.2f), 0f);
        slap_stack.getColor().a = 0;
        slap_stack.clearActions();
        mainStage.addAction(Actions.sequence(
            Actions.delay(0.5f),
            Actions.run(() -> AssetLoader.teleport_sounds.random().play(BaseGame.soundVolume, MathUtils.random(0.8f, 1.2f), 0f))
        ));

        AssetLoader.level_music.play();

        for (DropTarget drop_target : drop_targets)
            drop_target.reset();

        for (BashToy bash_toy : bash_toys)
            bash_toy.reset();

        ParticleActor effect = new ParticleActor("effects/effect_burst.p");
        effect.setPosition(ball.diameter / 2, ball.diameter / 2);
        effect.setScale(0.0015f);
        mainStage.addActor(effect);
        //effect.setZIndex(0);
        effect.start();

        num_balls_left_label.setText(num_balls_left + "x  ");
        num_balls_left_label.setOrigin(Align.center);
        num_balls_left_label.addAction(Actions.sequence(
            Actions.delay(0.25f),
            Actions.scaleTo(1.8f, 1.8f, 0.125f),
            Actions.scaleTo(1.0f, 1.0f, 0.125f),
            Actions.run(() -> ball.setPosition(new Vector2(ball_starting_position.x, ball_starting_position.y)))
        ));
    }


    private void _game_over() {
        if (is_win || is_game_over)
            return;
        is_game_over = true;
        game_over_time_delay = 0f;

        AssetLoader.iris_hit_sound.play(BaseGame.soundVolume, MathUtils.random(0.8f, 1.2f), 0f);
        AssetLoader.dial_fail_sound.play(BaseGame.soundVolume, MathUtils.random(0.8f, 1.2f), 0f);
        slap_stack.getColor().a = 0;
        slap_stack.addAction(Actions.alpha(1f, 2f));

        slap_label.restart("{SICK}[#766047]GAME OVER![]{ENDSICK}");
    }


    private void _set_win() {
        if (is_win)
            return;

        is_win = true;
        //num_balls_left = 3;
        slap_stack.clearActions();
        slap_label.setText("{FAST}{THROB}[#e0aa07]Stargoat[#f5f9ff] Active!{ENDTHROB}");
        //slap_label.setText("{FAST}{THROB}[#5a7598]Stargate[#f5f9ff] " + (tilemap.currentLevel + 1) + " Active!{ENDTHROB}");
        slap_stack.addAction(Actions.sequence(Actions.alpha(1f, 0.3f), Actions.delay(3f), Actions.run(() -> {
            tilemap.currentLevel++;
            overlay.addAction(Actions.sequence(
                Actions.fadeIn(0.25f),
                Actions.run(() -> tilemap.changeMap(tilemap.currentLevel)),
                Actions.fadeOut(0.25f)
            ));

            for (DropTarget drop_target : drop_targets)
                drop_target.reset();
            for (BashToy bash_toy : bash_toys)
                bash_toy.reset();
            is_win = false;
        }), Actions.alpha(0f, 0.3f)));
        AssetLoader.gate_open_sound.play(BaseGame.soundVolume, MathUtils.random(0.8f, 1.2f), 0f);
    }


    private void _initialize_gui() {
        score_label = new TextraLabel("", AssetLoader.getLabelStyle("Play-Bold59white"));
        score_label.setColor(new Color(Color.valueOf("#5a7598")));

        slap_label = new TypingLabel("!!!", AssetLoader.getLabelStyle("Play-Bold59white"));
        slap_label.setColor(new Color(Color.valueOf("#f5f9ff")));
        slap_label.setFillParent(true);
        slap_label.setAlignment(Align.bottomLeft);
        Image bg = new Image(AssetLoader.textureAtlas.findRegion("whitePixel"));
        bg.setColor(new Color(Color.valueOf("#120524c0")));
        bg.setFillParent(true);
        slap_stack = new Stack(bg, new Container<>(slap_label).padBottom(10));
        slap_stack.getColor().a = 0;

        num_balls_left_label = new TextraLabel("3x  ", AssetLoader.getLabelStyle("Play-Bold20white"));
        num_balls_left_label.setColor(new Color(Color.valueOf("#5a7598")));
        //num_balls_left_label.setScale(0.5f);

        // ui setup
        uiTable.defaults()
            //.padTop(Gdx.graphics.getHeight() * .0f)
            .expand()
        ;

        uiTable.add(score_label)
            .top()
            .row();
        ;
        uiTable.add(slap_stack).fillX().height(slap_label.layout.getHeight() + 40)
            .top()
            .row();
        ;
        uiTable.add(num_balls_left_label)
            .right()
            .bottom()
        ;
        //uiTable.setDebug(true);
    }
}
