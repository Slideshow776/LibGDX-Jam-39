package no.sandramoen.libgdx39.actors;

import com.badlogic.gdx.math.Vector2;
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

public class Ball extends BaseActor {
    public Body body;
    private Vector2 tempPosition;


    public Ball(float x, float y, Stage stage, World world) {
        super(x, y, stage);

        tempPosition = new Vector2(x, y);

        loadImage("particle");
        float diameter = 0.25f;
        setSize(diameter, diameter);
        setOrigin(Align.center);

        body = createBody(world);
    }


    @Override
    public void act(float delta) {
        super.act(delta);

        // Get Box2D body position (center of the circle)
        Vector2 position = body.getPosition();

        // Update actor position (bottom-left corner)
        setPosition(
            position.x - getWidth() / 2,
            position.y - getHeight() / 2
        );
    }


    public void setPosition(Vector2 vector2) {
        tempPosition = vector2;
        body.setTransform(vector2, 0f);
        body.setLinearVelocity(0, 0);
    }


    private Body createBody(World world) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.position.x = (getX() + getWidth() / 2) + bodyOffset.x;
        bodyDef.position.y = (getY() + getHeight() / 2) + bodyOffset.y;

        Body body = world.createBody(bodyDef);
        body.setUserData(this);

        CircleShape circle = new CircleShape();
        circle.setRadius(getWidth() / 2);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = circle;
        fixtureDef.density = 1f;
        fixtureDef.restitution = .175f;
        fixtureDef.friction = .025f;

        fixtureDef.filter.categoryBits = BaseGame.BOX2D_ONE;
        fixtureDef.filter.maskBits = BaseGame.BOX2D_ALL;

        Fixture fixture = body.createFixture(fixtureDef);
        fixture.setUserData("ball");
        circle.dispose();

        return body;
    }

    private final Vector2 bodyOffset = new Vector2(0f, 0f);
}
