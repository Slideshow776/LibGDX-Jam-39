package no.sandramoen.libgdx39.actors.pinball;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.utils.Align;

import no.sandramoen.libgdx39.utils.BaseActor;
import no.sandramoen.libgdx39.utils.BaseGame;

public class Ball extends BaseActor {
    public boolean is_lost;
    public boolean is_collidable;
    public boolean is_in_plunger = true;
    public Body body;
    public float diameter = 0.2f;


    public Ball(float x, float y, Stage stage, World world) {
        super(x, y, stage);

        loadImage("32_circle");
        setSize(diameter, diameter);
        setOrigin(Align.center);
        setColor(new Color(Color.valueOf("#f5f9ff")));

        body = createBody(world);
        body.setBullet(true);
        //body.setBullet(true);
        addAction(Actions.sequence(
            Actions.delay(1f),
            Actions.run(() -> is_collidable = true)
        ));

        setWorldBounds(BaseGame.WORLD_WIDTH, BaseGame.WORLD_HEIGHT);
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
        body.setTransform(vector2, 0f);
        body.setLinearVelocity(0, 0);
    }


    public void plunge() {
        if (!is_in_plunger)
            return;

        body.setLinearVelocity(0, MathUtils.random(15f, 30f));
        is_in_plunger = false;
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
        fixtureDef.restitution = 0.6f;
        fixtureDef.friction = 0.0f;

        fixtureDef.filter.categoryBits = BaseGame.BOX2D_BALL;
        fixtureDef.filter.maskBits = BaseGame.BOX2D_ALL;

        Fixture fixture = body.createFixture(fixtureDef);
        fixture.setUserData("ball");
        circle.dispose();

        return body;
    }


    private final Vector2 bodyOffset = new Vector2(0f, 0f);
}
