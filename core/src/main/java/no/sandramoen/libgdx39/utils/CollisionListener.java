package no.sandramoen.libgdx39.utils;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.physics.box2d.Contact;
import com.badlogic.gdx.physics.box2d.ContactImpulse;
import com.badlogic.gdx.physics.box2d.ContactListener;
import com.badlogic.gdx.physics.box2d.Manifold;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;

import no.sandramoen.libgdx39.actors.particles.ParticleActor;
import no.sandramoen.libgdx39.actors.pinball.Ball;
import no.sandramoen.libgdx39.actors.pinball.BashToy;
import no.sandramoen.libgdx39.actors.pinball.bumpers.ActiveBumper;
import no.sandramoen.libgdx39.actors.pinball.bumpers.DropTarget;
import no.sandramoen.libgdx39.actors.pinball.bumpers.PassiveBumper;

public class CollisionListener implements ContactListener {


    @Override
    public void beginContact(Contact contact) {
        String entityA = contact.getFixtureA().getUserData().toString();
        String entityB = contact.getFixtureB().getUserData().toString();

        checkBallCollides(contact, entityA, entityB);
        checkCollidesWithLoseSensor(contact, entityA, entityB);
        checkCollidesPassiveWithBumper(contact, entityA, entityB);
        checkCollidesWithActiveBumper(contact, entityA, entityB);
        checkCollidesDropTarget(contact, entityA, entityB);
        checkCollidesBashToy(contact, entityA, entityB);
    }


    @Override
    public void endContact(Contact contact) {
        /*String entityA = contact.getFixtureA().getUserData().toString();
        String entityB = contact.getFixtureB().getUserData().toString();
        if (entityA == "ball" && entityB == "lose_sensor") {
            Ball ball = (Ball) contact.getFixtureA().getBody().getUserData();
            ball.is_lost = false;
        } else if (entityA == "lose_sensor" && entityB == "ball") {
            Ball ball = (Ball) contact.getFixtureB().getBody().getUserData();
            ball.is_lost = false;
        }*/
    }


    @Override
    public void preSolve(Contact contact, Manifold oldManifold) {}


    @Override
    public void postSolve(Contact contact, ContactImpulse impulse) {}


    private void checkBallCollides(Contact contact, String entityA, String entityB) {
        Ball ball = null;
        if (entityA == "ball")
            ball = (Ball) contact.getFixtureA().getBody().getUserData();
        else if (entityB == "ball")
            ball = (Ball) contact.getFixtureB().getBody().getUserData();

        if (ball != null) {
            AssetLoader.button_sounds.random().play(BaseGame.soundVolume * 1.0f, MathUtils.random(0.8f, 1.2f), 0f);

            ParticleActor effect = new ParticleActor("effects/effect_burst.p");
            effect.setScale(0.0015f);
            ball.getParent().addActor(effect);
            effect.setPosition(ball.getX() + ball.diameter / 2, ball.getY() + ball.diameter / 2);
            //effect.setZIndex(0);
            effect.start();
        }
    }


    private void checkCollidesWithLoseSensor(Contact contact, String entityA, String entityB) {
        if (entityA == "ball" && entityB == "lose_sensor") {
            Ball ball = (Ball) contact.getFixtureA().getBody().getUserData();
            if (ball.is_collidable)
                ball.is_lost = true;
        } else if (entityA == "lose_sensor" && entityB == "ball") {
            Ball ball = (Ball) contact.getFixtureB().getBody().getUserData();
            if (ball.is_collidable)
                ball.is_lost = true;
        }
    }


    private void checkCollidesPassiveWithBumper(Contact contact, String entityA, String entityB) {
        PassiveBumper bumper = null;
        if (entityA == "ball" && entityB == "passive_bumper")
            bumper = (PassiveBumper) contact.getFixtureB().getBody().getUserData();
        else if (entityA == "passive_bumper" && entityB == "ball")
            bumper = (PassiveBumper) contact.getFixtureA().getBody().getUserData();
        if (bumper != null) {
            AssetLoader.zat_sound.play(BaseGame.soundVolume, MathUtils.random(0.8f, 1.0f), 0f);
            bumper.score = bumper.SCORE;
            float amount = 0.05f;
            float duration = .1f;
            bumper.addAction(Actions.sequence(
                Actions.scaleTo(1f - amount, 1f - amount, duration),
                Actions.scaleTo(1f + amount, 1f + amount, duration),
                Actions.scaleTo(1.0f, 1.0f, duration)
            ));
        }
    }


    private void checkCollidesWithActiveBumper(Contact contact, String entityA, String entityB) {
        ActiveBumper bumper = null;
        if (entityA == "ball" && entityB == "active_bumper")
            bumper = (ActiveBumper) contact.getFixtureB().getBody().getUserData();
        else if (entityA == "active_bumper" && entityB == "ball")
            bumper = (ActiveBumper) contact.getFixtureA().getBody().getUserData();
        if (bumper != null) {
            AssetLoader.zat_sound.play(BaseGame.soundVolume, MathUtils.random(1.0f, 1.2f), 0f);
            bumper.score = bumper.SCORE;
            float amount = 0.8f;
            float duration = .1f;
            bumper.addAction(Actions.sequence(
                Actions.scaleTo(1f - amount, 1f - amount, duration),
                Actions.scaleTo(1f + amount, 1f + amount, duration),
                Actions.scaleTo(1.0f, 1.0f, duration)
            ));
        }
    }


    private void checkCollidesDropTarget(Contact contact, String entityA, String entityB) {
        DropTarget drop_target = null;
        if (entityA == "ball" && entityB == "drop_target") {
            if (contact.getFixtureB().isSensor())
                return;
            drop_target = (DropTarget) contact.getFixtureB().getBody().getUserData();
        } else if (entityA == "drop_target" && entityB == "ball") {
            if (contact.getFixtureA().isSensor())
                return;
            drop_target = (DropTarget) contact.getFixtureA().getBody().getUserData();
        }

        if (drop_target != null) {
            drop_target.drop_down();
        }
    }


    private void checkCollidesBashToy(Contact contact, String entityA, String entityB) {
        BashToy bash_toy = null;
        if (entityA == "ball" && entityB == "bash_toy") {
            bash_toy = (BashToy) contact.getFixtureB().getBody().getUserData();
        } else if (entityA == "bash_toy" && entityB == "ball") {
            bash_toy = (BashToy) contact.getFixtureA().getBody().getUserData();
        }

        if (bash_toy != null) {
            bash_toy.triggered();
        }
    }
}
