package no.sandramoen.libgdx39.actors;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.objects.PolygonMapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTile;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;
import com.badlogic.gdx.maps.tiled.renderers.OrthoCachedTiledMapRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;

import java.util.ArrayList;
import java.util.Iterator;

import no.sandramoen.libgdx39.screens.gameplay.LevelScreen;
import no.sandramoen.libgdx39.utils.AssetLoader;
import no.sandramoen.libgdx39.utils.BaseActor;
import no.sandramoen.libgdx39.utils.BaseGame;


public class TiledMapActor extends Actor {
    public static float mapTileWidth;
    public static float mapTileHeight;

    private static TiledMap tiledMap;
    private OrthoCachedTiledMapRenderer tiledMapRenderer;
    public int currentLevel = 0;

    public TiledMapActor(TiledMap tiledMap, Stage stage) {
        TiledMapActor.tiledMap = tiledMap;

        tiledMapRenderer = new OrthoCachedTiledMapRenderer(TiledMapActor.tiledMap, BaseGame.UNIT_SCALE);
        tiledMapRenderer.setBlending(true);

        setMapSize();
        centerPositionCamera(stage);
        BaseActor.setWorldBounds(mapTileWidth, mapTileHeight);
        stage.addActor(this);
    }


    public ArrayList<RectangleMapObject> getRectangleList(String propertyName) {
        ArrayList<RectangleMapObject> list = new ArrayList<>();

        for (MapLayer layer : tiledMap.getLayers()) {
            for (MapObject obj : layer.getObjects()) {
                if (!(obj instanceof RectangleMapObject))
                    continue;

                MapProperties props = obj.getProperties();

                if (propertyName.equals(props.get("name")))
                    list.add((RectangleMapObject)obj);
            }
        }
        return list;
    }


    public ArrayList<PolygonMapObject> getPolygonList() {
        ArrayList<PolygonMapObject> list = new ArrayList<>();

        for (MapLayer layer : tiledMap.getLayers()) {
            for (MapObject obj : layer.getObjects()) {
                if (!(obj instanceof PolygonMapObject))
                    continue;
                list.add((PolygonMapObject) obj);
            }
        }
        return list;
    }


    public ArrayList<MapObject> getTileList(String layerName, String propertyName) {
        ArrayList<MapObject> list = new ArrayList<>();

        for (MapLayer layer : tiledMap.getLayers()) {
            if (layer.getName().equalsIgnoreCase(layerName))
                for (MapObject obj : layer.getObjects()) {
                    if (!(obj instanceof TiledMapTileMapObject))
                        continue;

                    MapProperties props = obj.getProperties();

                    // Default MapProperties are stored within associated Tile object
                    // Instance-specific overrides are stored in MapObject

                    TiledMapTileMapObject tmtmo = (TiledMapTileMapObject) obj;
                    TiledMapTile t = tmtmo.getTile();
                    MapProperties defaultProps = t.getProperties();

                    if (propertyName.equals(defaultProps.get("name")))
                        list.add(obj);

                    // get list of default property keys
                    Iterator<String> propertyKeys = defaultProps.getKeys();

                    // iterate over keys; copy default values into props if needed
                    while (propertyKeys.hasNext()) {
                        String key = propertyKeys.next();

                        // check if value already exists; if not, create property with default value
                        if (!props.containsKey(key)) {
                            Object value = defaultProps.get(key);
                            props.put(key, value);
                        }
                    }
                }
        }
        return list;
    }


    public void draw(Batch batch, float parentAlpha) {
        tiledMapRenderer.setView((OrthographicCamera) getStage().getCamera());
        tiledMapRenderer.render();
    }


    public static void centerPositionCamera(Stage stage) {
        // System.out.println(mapTileWidth / 2 + ", " + mapTileHeight / 2);
        OrthographicCamera camera = (OrthographicCamera) stage.getCamera();
        camera.zoom = 1f;
        camera.position.set(
                mapTileWidth / 2,
                mapTileHeight / 2,
                0f
        );
        camera.update();
    }


    private void setMapSize() {
        mapTileWidth = (float) tiledMap.getProperties().get("width", Integer.class);
        mapTileHeight = (float)  tiledMap.getProperties().get("height", Integer.class);
    }


    private static Vector2 calculateAbsoluteCenterOfMap() {
        int tileWidth = tiledMap.getProperties().get("tilewidth", Integer.class);
        int tileHeight = tiledMap.getProperties().get("tileheight", Integer.class);
        int numTilesHorizontal = tiledMap.getProperties().get("width", Integer.class);
        int numTilesVertical = tiledMap.getProperties().get("height", Integer.class);
        int mapWidth = tileWidth * numTilesHorizontal;
        int mapHeight = tileHeight * numTilesVertical;

        System.out.println("center of map: (" + mapWidth / 2 + ", " + mapHeight / 2 + ")");
        System.out.println("center of screen: (" + Gdx.graphics.getWidth() / 2 + ", " + Gdx.graphics.getHeight() / 2 + ")");
        return new Vector2(mapWidth / 2, mapHeight / 2);
    }

    public void changeMap(int mapIndex){
        currentLevel = mapIndex;
        switch (mapIndex % 3){
            case 0: tiledMap = AssetLoader.level0; break;
            case 1: tiledMap = AssetLoader.level1; break;
            case 2:
            default:
                tiledMap = AssetLoader.level2; break;
        }
        tiledMapRenderer = new OrthoCachedTiledMapRenderer(tiledMap, BaseGame.UNIT_SCALE);
    }
}
