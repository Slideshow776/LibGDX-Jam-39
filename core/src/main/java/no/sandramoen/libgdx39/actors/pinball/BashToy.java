package no.sandramoen.libgdx39.actors.pinball;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.utils.Align;

import no.sandramoen.libgdx39.utils.AssetLoader;
import no.sandramoen.libgdx39.utils.BaseActor;
import no.sandramoen.libgdx39.utils.BaseGame;

public class BashToy extends BaseActor {
    public int score = 0;
    public final int SCORE = 50;


    private Body body;


    public BashToy(float x, float y, float width, float height, float rotation, Stage stage, World world) {
        super(x, y, stage);

        loadImage("whitePixel");
        setSize(width, height);
        setOrigin(Align.center);
        setRotation(rotation);
        setColor(new Color(Color.valueOf("#833c27")));

        body = createBody(world);
    }


    public void triggered() {
        score = SCORE;
        float amount = 0.8f;
        float duration = .1f;
        addAction(Actions.sequence(
            Actions.scaleTo(1f - amount, 1f - amount, duration),
            Actions.scaleTo(1f + amount, 1f + amount, duration),
            Actions.scaleTo(1.0f, 1.0f, duration)
        ));
        AssetLoader.rodney_sounds.random().play(BaseGame.soundVolume);
    }


    public void reset() {

    }


    private Body createBody(World world) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.StaticBody;
        bodyDef.position.x = (getX() + getWidth() / 2);
        bodyDef.position.y = (getY() + getHeight() / 2);
        bodyDef.angle = getRotation() * MathUtils.degreesToRadians;

        Body body = world.createBody(bodyDef);
        body.setUserData(this);
        body.setFixedRotation(false);

        PolygonShape rectangle = new PolygonShape();
        rectangle.setAsBox(getWidth() / 2, getHeight() / 2);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = rectangle;
        fixtureDef.density = 1f;
        fixtureDef.restitution = 0f;
        fixtureDef.friction = 0.0f;

        fixtureDef.filter.categoryBits = BaseGame.BOX2D_ALL;
        fixtureDef.filter.maskBits = BaseGame.BOX2D_BALL;

        Fixture fixture = body.createFixture(fixtureDef);
        fixture.setUserData("bash_toy");
        rectangle.dispose();

        return body;
    }
}
