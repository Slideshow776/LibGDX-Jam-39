package no.sandramoen.libgdx39.actors;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.maps.objects.PolygonMapObject;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.scenes.scene2d.Stage;
import no.sandramoen.libgdx39.utils.BaseActor;
import no.sandramoen.libgdx39.utils.BaseGame;
import space.earlygrey.shapedrawer.JoinType;

public class PolygonObstacle extends BaseActor {

    Color purple_ish = new Color(Color.valueOf("#3e3785"));

    public PolygonObstacle(Stage stage, PolygonMapObject poly, World world) {
        super(poly.getPolygon().getX() * BaseGame.UNIT_SCALE, poly.getPolygon().getY() * BaseGame.UNIT_SCALE, stage);

        setBoundaryPolygon(new Polygon(poly.getPolygon().getVertices()));
        setScale(BaseGame.UNIT_SCALE);
        setDebug(false);
        stage.addActor(this);
        setColor(purple_ish);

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

    @Override
    public void draw(Batch batch, float parentAlpha) {
        BaseGame.shape_drawer.setColor(getColor());
        BaseGame.shape_drawer.filledPolygon(getBoundaryPolygon());
        BaseGame.shape_drawer.setColor(purple_ish);
        BaseGame.shape_drawer.polygon(getBoundaryPolygon(), 0.04f, JoinType.SMOOTH);
    }
}
