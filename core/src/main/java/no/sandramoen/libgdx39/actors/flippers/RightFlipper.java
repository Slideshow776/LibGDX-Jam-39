package no.sandramoen.libgdx39.actors.flippers;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.physics.box2d.joints.RevoluteJoint;
import com.badlogic.gdx.physics.box2d.joints.RevoluteJointDef;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.Align;

import no.sandramoen.libgdx39.utils.BaseActor;
import no.sandramoen.libgdx39.utils.BaseGame;

public class RightFlipper extends BaseActor {
    public Body body;

    private RevoluteJoint joint;
    private float restingAngle;
    private float activatedAngle;
    private float speed = 20f;
    private float torque = 100_000f;


    public RightFlipper(float x, float y, float width, float height, float rotation, Stage stage, World world) {
        super(x, y, stage);

        // actor
        loadImage("whitePixel");
        setSize(width, height);
        setOrigin(Align.right);
        setRotation(-rotation);
        setColor(Color.PINK);

        // rotation
        restingAngle = rotation * MathUtils.degreesToRadians;
        activatedAngle = restingAngle + 45 * MathUtils.degreesToRadians;

        // bodies
        body = createBody(world);
        body.setTransform(body.getPosition(), restingAngle);
        create_joint(world);

        deactivate();
    }


    @Override
    public void act(float delta) {
        super.act(delta);

        setPosition(
            body.getPosition().x - getWidth(),
            body.getPosition().y - getHeight() / 2
        );

        setRotation(body.getAngle() * MathUtils.radiansToDegrees);
    }


    public void activate() { // flips the flipper
        joint.setMotorSpeed(-speed);
    }


    public void deactivate() { // return flipper to resting position
        joint.setMotorSpeed(speed);
    }


    public void setPosition(Vector2 position) {
        body.setTransform(position, restingAngle);
        body.setLinearVelocity(0, 0);
        body.setAngularVelocity(0);
    }


    private Body createBody(World world) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.position.x = (getX() + getWidth());
        bodyDef.position.y = (getY() + getHeight() / 2);
        bodyDef.gravityScale = 0.0f;

        Body body = world.createBody(bodyDef);
        body.setUserData(this);
        body.setFixedRotation(false);

        PolygonShape rectangle = new PolygonShape();
        rectangle.setAsBox(
            getWidth() / 2,
            getHeight() / 2,
            new Vector2(-getWidth() / 2, 0),
            0
        );

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = rectangle;
        fixtureDef.density = 1000f;
        fixtureDef.restitution = .175f;
        fixtureDef.friction = .025f;

        fixtureDef.filter.categoryBits = BaseGame.BOX2D_ALL;
        fixtureDef.filter.maskBits = BaseGame.BOX2D_BALL;

        Fixture fixture = body.createFixture(fixtureDef);
        fixture.setUserData("flipper");
        rectangle.dispose();

        return body;
    }


    private void create_joint(World world) {
        // Static anchor at the pivot position
        BodyDef anchorDef = new BodyDef();
        anchorDef.type = BodyDef.BodyType.StaticBody;
        anchorDef.position.set(body.getPosition());

        Body anchor = world.createBody(anchorDef);
        RevoluteJointDef jointDef = new RevoluteJointDef();

        jointDef.bodyA = anchor;
        jointDef.bodyB = body;
        jointDef.localAnchorA.set(0, 0);
        jointDef.localAnchorB.set(0, 0);

        jointDef.referenceAngle = 0f;
        jointDef.enableLimit = true;
        jointDef.lowerAngle = 0f;
        jointDef.upperAngle = 45 * MathUtils.degreesToRadians;

        jointDef.enableMotor = true;
        jointDef.motorSpeed = 0f;
        jointDef.maxMotorTorque = torque;

        joint = (RevoluteJoint) world.createJoint(jointDef);
    }
}
