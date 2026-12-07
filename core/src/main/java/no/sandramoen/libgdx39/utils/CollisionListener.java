package no.sandramoen.libgdx39.utils;

import com.badlogic.gdx.physics.box2d.Contact;
import com.badlogic.gdx.physics.box2d.ContactImpulse;
import com.badlogic.gdx.physics.box2d.ContactListener;
import com.badlogic.gdx.physics.box2d.Manifold;

import no.sandramoen.libgdx39.actors.Ball;

public class CollisionListener implements ContactListener {


    @Override
    public void beginContact(Contact contact) {
        String entityA = contact.getFixtureA().getUserData().toString();
        String entityB = contact.getFixtureB().getUserData().toString();

        checkCollidesWithSensor(contact, entityA, entityB);
        //checkFartsColliding(contact, entityA, entityB);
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


    private void checkCollidesWithSensor(Contact contact, String entityA, String entityB) {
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


    private void checkFartsColliding(Contact contact, String entityA, String entityB) {
        /*if (!Objects.equals(entityA, "fart") || !Objects.equals(entityB, "fart"))
            return;

        Fart fartA = (Fart) contact.getFixtureA().getBody().getUserData();
        Fart fartB = (Fart) contact.getFixtureB().getBody().getUserData();

        if (fartA.size == BaseGame.sizes.get(BaseGame.sizes.size - 1))
            return;

        *//*fartA.collide();
        fartB.collide();*//*

        if (fartA.size == fartB.size) {
            // Calculate the midpoint between fartA and fartB
            float centerX = (fartA.getX() + fartA.getWidth() / 2 + fartB.getX() + fartB.getWidth() / 2) / 2;
            float centerY = (fartA.getY() + fartA.getHeight() / 2 + fartB.getY() + fartB.getHeight() / 2) / 2;
            fartA.spawnNewFart = new Vector2(centerX, centerY);

            // Mark both farts for removal
            fartA.isRemoving = true;
            fartB.isRemoving = true;
        }*/

    }
}
