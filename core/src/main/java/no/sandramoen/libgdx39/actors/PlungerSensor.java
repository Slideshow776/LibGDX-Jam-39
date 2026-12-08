package no.sandramoen.libgdx39.actors;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.scenes.scene2d.Stage;

import no.sandramoen.libgdx39.utils.BaseActor;
import no.sandramoen.libgdx39.utils.BaseGame;

public class PlungerSensor extends BaseActor {


    private final Vector2 bodyOffset = new Vector2(0f, 0f);


    public PlungerSensor(float x, float y, float width, float height, Stage stage, World world) {
        super(x, y, stage);

        loadImage("whitePixel");
        setColor(Color.GOLDENROD);
        getColor().a = 0f;
        setSize(width, height);

        createBody(world);
    }


    private Body createBody(World world) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.StaticBody;
        bodyDef.position.x = (getX() + getWidth() / 2) + bodyOffset.x;
        bodyDef.position.y = (getY() + getHeight() / 2) + bodyOffset.y;

        Body body = world.createBody(bodyDef);
        body.setFixedRotation(true);
        body.setUserData(this);

        PolygonShape rectangle = new PolygonShape();
        rectangle.setAsBox(getWidth() / 2, getHeight() / 2);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = rectangle;
        fixtureDef.isSensor = true;

        fixtureDef.filter.categoryBits = BaseGame.BOX2D_ALL;
        fixtureDef.filter.maskBits = BaseGame.BOX2D_ALL;

        Fixture fixture = body.createFixture(fixtureDef);
        fixture.setUserData("plunger_sensor");
        rectangle.dispose();

        return body;
    }
}
