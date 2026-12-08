
package no.sandramoen.libgdx39.actors;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.Align;
import com.github.tommyettinger.textra.TextraLabel;

import no.sandramoen.libgdx39.utils.AssetLoader;
import no.sandramoen.libgdx39.utils.BaseActor;
import no.sandramoen.libgdx39.utils.BaseGame;

public class Plunger extends BaseActor {

    private enum State {
        IDLE,
        COMPRESSING,
        RELEASING
    }

    private Body body;
    private State state = State.IDLE;

    private float original_y;
    private float compressed_distance;

    private float release_force = 15f;
    private float compression_speed = 4f;


    public Plunger(float x, float y, float width, float height,
                   Stage stage, World world) {
        super(x, y, stage);

        loadImage("whitePixel");
        setSize(width, height);
        setOrigin(Align.center);
        setColor(Color.YELLOW);
        getColor().a = 0.25f;

        original_y = y;

        createBody(world);
        compressed_distance = getHeight();
    }


    @Override
    public void act(float delta) {
        super.act(delta);

        float currentY = body.getPosition().y;
        float originalBodyY = original_y + getHeight() / 2f;
        float compressedBodyY = originalBodyY - compressed_distance;

        if (state == State.COMPRESSING) {
            if (currentY > compressedBodyY) {
                body.setLinearVelocity(0f, -compression_speed);
            } else {
                body.setTransform(
                    body.getPosition().x,
                    compressedBodyY,
                    0f
                );
                body.setLinearVelocity(0f, 0f);
            }

        } else if (state == State.RELEASING) {

            float distance = originalBodyY - currentY;

            if (distance > 0.01f) {
                body.setLinearVelocity(0f, distance * release_force);
            } else {
                body.setTransform(
                    body.getPosition().x,
                    originalBodyY,
                    0f
                );
                body.setLinearVelocity(0f, 0f);
                state = State.IDLE;
            }


        } else {
            body.setLinearVelocity(0f, 0f);
        }

        // Synchronize visual actor with physics body.
        setPosition(
            body.getPosition().x - getWidth() / 2f,
            body.getPosition().y - getHeight() / 2f
        );
    }


    public void press() {
        state = State.COMPRESSING;
    }


    public void release() {
        if (state == State.COMPRESSING)
            state = State.RELEASING;
    }


    private void createBody(World world) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.KinematicBody;
        bodyDef.position.set(
            getX() + getWidth() / 2,
            getY() + getHeight() / 2
        );

        body = world.createBody(bodyDef);
        body.setFixedRotation(true);
        body.setUserData(this);

        PolygonShape rectangle = new PolygonShape();
        rectangle.setAsBox(getWidth() / 2, getHeight() / 2);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = rectangle;
        fixtureDef.density = 100f;
        fixtureDef.restitution = 0.0f;
        fixtureDef.isSensor = false;

        fixtureDef.filter.categoryBits = BaseGame.BOX2D_ALL;
        fixtureDef.filter.maskBits = BaseGame.BOX2D_BALL;

        Fixture fixture = body.createFixture(fixtureDef);
        fixture.setUserData("plunger");

        rectangle.dispose();
    }
}
