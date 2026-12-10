package no.sandramoen.libgdx39.actors.pinball.bumpers;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.Align;

import no.sandramoen.libgdx39.utils.BaseActor;
import no.sandramoen.libgdx39.utils.BaseGame;

public class ActiveBumper extends BaseActor {
    public int score = 0;
    public final int SCORE = 100;


    public ActiveBumper(float x, float y, float diameter, Stage stage, World world) {
        super(x, y, stage);

        loadImage("256_circle");
        setSize(diameter, diameter);
        setOrigin(Align.center);
        setColor(new Color(Color.valueOf("#aa8f72")));

        createBody(world);
    }

    private Body createBody(World world) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.StaticBody;
        bodyDef.position.x = (getX() + getWidth() / 2);
        bodyDef.position.y = (getY() + getHeight() / 2);

        Body body = world.createBody(bodyDef);
        body.setUserData(this);

        CircleShape circle = new CircleShape();
        circle.setRadius(getWidth() / 2);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = circle;
        fixtureDef.density = 1f;
        fixtureDef.restitution = 2f;
        fixtureDef.friction = 0.0f;

        fixtureDef.filter.categoryBits = BaseGame.BOX2D_BALL;
        fixtureDef.filter.maskBits = BaseGame.BOX2D_ALL;

        Fixture fixture = body.createFixture(fixtureDef);
        fixture.setUserData("active_bumper");
        circle.dispose();

        return body;
    }
}
