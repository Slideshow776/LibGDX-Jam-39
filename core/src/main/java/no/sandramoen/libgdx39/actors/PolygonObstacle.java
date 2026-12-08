package no.sandramoen.libgdx39.actors;

import com.badlogic.gdx.maps.objects.PolygonMapObject;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.scenes.scene2d.Stage;
import no.sandramoen.libgdx39.utils.BaseActor;
import no.sandramoen.libgdx39.utils.BaseGame;

public class PolygonObstacle extends BaseActor {

    public PolygonObstacle(Stage stage, PolygonMapObject poly, World world) {
        super(poly.getPolygon().getX() * BaseGame.UNIT_SCALE, poly.getPolygon().getY() * BaseGame.UNIT_SCALE, stage);
        setBoundaryPolygon(new Polygon(poly.getPolygon().getVertices()));
        setScale(BaseGame.UNIT_SCALE);
        setDebug(true);
        stage.addActor(this);


        createBody(world);
    }

    private Body createBody(World world) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.StaticBody;
        bodyDef.position.x = 0;
        bodyDef.position.y = 0;
        bodyDef.angle = 0;

        Body body = world.createBody(bodyDef);
        body.setFixedRotation(true);
        body.setUserData(this);

        PolygonShape polyShape = new PolygonShape();
        polyShape.set(getBoundaryPolygon().getTransformedVertices());

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = polyShape;
        fixtureDef.density = 1f;
        fixtureDef.restitution = 0.1f;

        fixtureDef.filter.categoryBits = BaseGame.BOX2D_ALL;
        fixtureDef.filter.maskBits = BaseGame.BOX2D_BALL;

        Fixture fixture = body.createFixture(fixtureDef);
        fixture.setUserData("wall");
        polyShape.dispose();

        return body;
    }

}
