package no.sandramoen.libgdx39.actors;

import com.badlogic.gdx.maps.objects.PolygonMapObject;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.scenes.scene2d.Stage;
import no.sandramoen.libgdx39.utils.BaseActor;
import no.sandramoen.libgdx39.utils.BaseGame;

public class PolygonObstacle extends BaseActor {

    public PolygonObstacle(Stage stage, PolygonMapObject poly) {
        super(poly.getPolygon().getX() * BaseGame.UNIT_SCALE, poly.getPolygon().getY() * BaseGame.UNIT_SCALE, stage);
        setBoundaryPolygon(new Polygon(poly.getPolygon().getVertices()));
        setScale(BaseGame.UNIT_SCALE);
        setDebug(true);
        stage.addActor(this);
    }
}
