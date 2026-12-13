package no.sandramoen.libgdx39.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.assets.AssetErrorListener;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.resolvers.InternalFileHandleResolver;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Array;
import com.github.tommyettinger.textra.FWSkin;
import com.github.tommyettinger.textra.FWSkinLoader;
import com.github.tommyettinger.textra.Font;
import com.github.tommyettinger.textra.Styles;

public class AssetLoader implements AssetErrorListener {


    public static TextureAtlas textureAtlas;
    public static FWSkin mySkin;

    public static String defaultShader;
    public static String shockwaveShader;
    public static String backgroundShader;
    public static String glowShader;

    public static Sound click_sound;
    public static Sound self_destruct_sound;
    public static Sound door_sound;
    public static Sound dexgun_charge_sound;
    public static Sound zat_sound;
    public static Sound dial_fail_sound;
    public static Array<Sound> shevron_sounds;
    public static Array<Sound> button_sounds;
    public static Array<Sound> dex_gun_sounds;
    public static Array<Sound> teleport_sounds;
    public static Sound iris_hit_sound;
    public static Array<Sound> rodney_sounds;
    public static Sound gate_open_sound;
    public static Sound john_sheppard_atlantis_secrets_sound;

    public static Array<Music> music;
    public static Music ambient_loop;
    public static Music level_music;
    public static Music off_world_alarm;

    public static TiledMap level0;
    public static TiledMap level1;
    public static TiledMap level2;


    static {
        long time = System.currentTimeMillis();
        no.sandramoen.libgdx39.utils.BaseGame.assetManager = new AssetManager();
        no.sandramoen.libgdx39.utils.BaseGame.assetManager. setLoader(Skin. class, new FWSkinLoader(no.sandramoen.libgdx39.utils.BaseGame.assetManager. getFileHandleResolver()));
        no.sandramoen.libgdx39.utils.BaseGame.assetManager.setErrorListener(new AssetLoader());

        loadAssets();
        no.sandramoen.libgdx39.utils.BaseGame.assetManager.finishLoading();
        assignAssets();

        Gdx.app.log(AssetLoader.class.getSimpleName(), "Asset manager took " + (System.currentTimeMillis() - time) + " ms to load all game assets.");
    }


    @Override
    public void error(AssetDescriptor asset, Throwable throwable) {
        Gdx.app.error(AssetLoader.class.getSimpleName(), "Could not load asset: " + asset.fileName, throwable);
    }


    public static Styles.LabelStyle getLabelStyle(String fontName) {
        return new Styles.LabelStyle(
            new Font(
                AssetLoader.mySkin.get(fontName, Font.class)
            ), Color.WHITE);
    }


    private static void loadAssets() {
        // images
        no.sandramoen.libgdx39.utils.BaseGame.assetManager.setLoader(no.sandramoen.libgdx39.utils.Text.class, new no.sandramoen.libgdx39.utils.TextLoader(new InternalFileHandleResolver()));
        no.sandramoen.libgdx39.utils.BaseGame.assetManager.load("images/included/packed/images.pack.atlas", TextureAtlas.class);

        // music
        BaseGame.assetManager.load("audio/music/wormhole_loop.wav", Music.class);
        BaseGame.assetManager.load("audio/music/Joel_Goldsmith_-_Main_Theme_Stargate_Atlantis_2005_(mp3.pm).wav", Music.class);
        BaseGame.assetManager.load("audio/sounds/sga_offworld-alarm.wav", Music.class);

        // sounds
        BaseGame.assetManager.load("audio/sounds/click.wav", Sound.class);
        BaseGame.assetManager.load("audio/sounds/sga_midway_selfdestruct_old.wav", Sound.class);
        BaseGame.assetManager.load("audio/sounds/atlantis_door_chime.wav", Sound.class);
        BaseGame.assetManager.load("audio/sounds/dexgun_engage.mp3", Sound.class);
        for (int i = 1; i <= 7; i++)
            BaseGame.assetManager.load("audio/sounds/chevron/chev_usual_" + i + ".wav", Sound.class);
        BaseGame.assetManager.load("audio/sounds/ancient_button1.wav", Sound.class);
        BaseGame.assetManager.load("audio/sounds/ancient_button2.wav", Sound.class);
        BaseGame.assetManager.load("audio/sounds/dexgun1.mp3", Sound.class);
        BaseGame.assetManager.load("audio/sounds/dexgun2.mp3", Sound.class);
        BaseGame.assetManager.load("audio/sounds/zat_shot2.mp3", Sound.class);
        BaseGame.assetManager.load("audio/sounds/dial_fail.mp3", Sound.class);
        for (int i = 1; i <= 8; i++)
            BaseGame.assetManager.load("audio/sounds/teleport/teleport_" + i + ".mp3", Sound.class);
        BaseGame.assetManager.load("audio/sounds/iris_hit_atlantis.mp3", Sound.class);
        BaseGame.assetManager.load("audio/sounds/rodney/best_friend.mp3", Sound.class);
        BaseGame.assetManager.load("audio/sounds/rodney/generator.wav", Sound.class);
        BaseGame.assetManager.load("audio/sounds/rodney/using-power-using-power-using-power.wav", Sound.class);
        BaseGame.assetManager.load("audio/sounds/rodney/airlock-is-opening.wav", Sound.class);
        BaseGame.assetManager.load("audio/sounds/rodney/override-the-system.wav", Sound.class);
        BaseGame.assetManager.load("audio/sounds/rodney/what-the-hell.wav", Sound.class);
        BaseGame.assetManager.load("audio/sounds/rodney/what-the-hell-2.wav", Sound.class);
        BaseGame.assetManager.load("audio/sounds/rodney/6-7.wav", Sound.class);
        BaseGame.assetManager.load("audio/sounds/rodney/coming-in-hot.wav", Sound.class);
        BaseGame.assetManager.load("audio/sounds/rodney/nice-work-rodney.wav", Sound.class);
        BaseGame.assetManager.load("audio/sounds/rodney/about-to-explode.wav", Sound.class);
        BaseGame.assetManager.load("audio/sounds/rodney/against-a-wraith.wav", Sound.class);
        BaseGame.assetManager.load("audio/sounds/rodney/attracts-shuts-in.wav", Sound.class);
        BaseGame.assetManager.load("audio/sounds/rodney/downside.wav", Sound.class);
        BaseGame.assetManager.load("audio/sounds/rodney/familiarize-controls.wav", Sound.class);
        BaseGame.assetManager.load("audio/sounds/rodney/loose-radio-contact.wav", Sound.class);
        BaseGame.assetManager.load("audio/sounds/rodney/mouse-trap.wav", Sound.class);
        BaseGame.assetManager.load("audio/sounds/rodney/shut-up.wav", Sound.class);
        BaseGame.assetManager.load("audio/sounds/rodney/staying-right-here.wav", Sound.class);
        BaseGame.assetManager.load("audio/sounds/rodney/what-the-hell-3.wav", Sound.class);
        BaseGame.assetManager.load("audio/sounds/rodney/you-shot-me.wav", Sound.class);
        BaseGame.assetManager.load("audio/sounds/gate_open_atlantis.mp3", Sound.class);
        BaseGame.assetManager.load("audio/sounds/john sheppard/here-to-unlock-the-secrets.mp3", Sound.class);

        // i18n

        // shaders
        no.sandramoen.libgdx39.utils.BaseGame.assetManager.load(new AssetDescriptor("shaders/default.vs", no.sandramoen.libgdx39.utils.Text.class, new no.sandramoen.libgdx39.utils.TextLoader.TextParameter()));
        no.sandramoen.libgdx39.utils.BaseGame.assetManager.load(new AssetDescriptor("shaders/shockwave.fs", no.sandramoen.libgdx39.utils.Text.class, new no.sandramoen.libgdx39.utils.TextLoader.TextParameter()));
        no.sandramoen.libgdx39.utils.BaseGame.assetManager.load(new AssetDescriptor("shaders/voronoi.fs", no.sandramoen.libgdx39.utils.Text.class, new no.sandramoen.libgdx39.utils.TextLoader.TextParameter()));
        no.sandramoen.libgdx39.utils.BaseGame.assetManager.load(new AssetDescriptor("shaders/glow-pulse.fs", no.sandramoen.libgdx39.utils.Text.class, new no.sandramoen.libgdx39.utils.TextLoader.TextParameter()));

        // skins

        // fonts

        // tiled maps
        BaseGame.assetManager.setLoader(TiledMap.class, new TmxMapLoader(new InternalFileHandleResolver()));
        BaseGame.assetManager.load("maps/level0.tmx", TiledMap.class);
        BaseGame.assetManager.load("maps/level1.tmx", TiledMap.class);
        BaseGame.assetManager.load("maps/level2.tmx", TiledMap.class);

        // other
        // BaseGame.assetManager.load(AssetDescriptor("other/jentenavn.csv", Text::class.java, TextLoader.TextParameter()))
    }


    private static void assignAssets() {
        // images
        textureAtlas = no.sandramoen.libgdx39.utils.BaseGame.assetManager.get("images/included/packed/images.pack.atlas");

        // music
        music = new Array<Music>();
        ambient_loop = BaseGame.assetManager.get("audio/music/wormhole_loop.wav", Music.class);
        level_music = BaseGame.assetManager.get("audio/music/Joel_Goldsmith_-_Main_Theme_Stargate_Atlantis_2005_(mp3.pm).wav", Music.class);
        off_world_alarm = BaseGame.assetManager.get("audio/sounds/sga_offworld-alarm.wav", Music.class);
        music.add(level_music);
        music.add(ambient_loop);

        // sounds
        self_destruct_sound = BaseGame.assetManager.get("audio/sounds/sga_midway_selfdestruct_old.wav", Sound.class);
        click_sound = BaseGame.assetManager.get("audio/sounds/click.wav", Sound.class);
        door_sound = BaseGame.assetManager.get("audio/sounds/atlantis_door_chime.wav", Sound.class);
        dexgun_charge_sound = BaseGame.assetManager.get("audio/sounds/dexgun_engage.mp3", Sound.class);
        shevron_sounds = new Array<Sound>();
        for (int i = 1; i <= 7; i++)
            shevron_sounds.add(BaseGame.assetManager.get("audio/sounds/chevron/chev_usual_" + i + ".wav", Sound.class));
        button_sounds = new Array<Sound>();
        button_sounds.add(BaseGame.assetManager.get("audio/sounds/ancient_button1.wav", Sound.class));
        button_sounds.add(BaseGame.assetManager.get("audio/sounds/ancient_button2.wav", Sound.class));
        dex_gun_sounds = new Array<Sound>();
        dex_gun_sounds.add(BaseGame.assetManager.get("audio/sounds/dexgun1.mp3", Sound.class));
        dex_gun_sounds.add(BaseGame.assetManager.get("audio/sounds/dexgun2.mp3", Sound.class));
        zat_sound = BaseGame.assetManager.get("audio/sounds/zat_shot2.mp3", Sound.class);
        dial_fail_sound = BaseGame.assetManager.get("audio/sounds/dial_fail.mp3", Sound.class);
        teleport_sounds = new Array<Sound>();
        for (int i = 1; i <= 8; i++)
            teleport_sounds.add(BaseGame.assetManager.get("audio/sounds/teleport/teleport_" + i + ".mp3", Sound.class));
        iris_hit_sound = BaseGame.assetManager.get("audio/sounds/iris_hit_atlantis.mp3", Sound.class);
        rodney_sounds = new Array<Sound>();
        rodney_sounds.add(BaseGame.assetManager.get("audio/sounds/rodney/best_friend.mp3", Sound.class));
        rodney_sounds.add(BaseGame.assetManager.get("audio/sounds/rodney/generator.wav", Sound.class));
        rodney_sounds.add(BaseGame.assetManager.get("audio/sounds/rodney/using-power-using-power-using-power.wav", Sound.class));
        rodney_sounds.add(BaseGame.assetManager.get("audio/sounds/rodney/airlock-is-opening.wav", Sound.class));
        rodney_sounds.add(BaseGame.assetManager.get("audio/sounds/rodney/override-the-system.wav", Sound.class));
        rodney_sounds.add(BaseGame.assetManager.get("audio/sounds/rodney/what-the-hell.wav", Sound.class));
        rodney_sounds.add(BaseGame.assetManager.get("audio/sounds/rodney/what-the-hell-2.wav", Sound.class));
        rodney_sounds.add(BaseGame.assetManager.get("audio/sounds/rodney/6-7.wav", Sound.class));
        rodney_sounds.add(BaseGame.assetManager.get("audio/sounds/rodney/coming-in-hot.wav", Sound.class));
        rodney_sounds.add(BaseGame.assetManager.get("audio/sounds/rodney/nice-work-rodney.wav", Sound.class));
        rodney_sounds.add(BaseGame.assetManager.get("audio/sounds/rodney/about-to-explode.wav", Sound.class));
        rodney_sounds.add(BaseGame.assetManager.get("audio/sounds/rodney/against-a-wraith.wav", Sound.class));
        rodney_sounds.add(BaseGame.assetManager.get("audio/sounds/rodney/attracts-shuts-in.wav", Sound.class));
        rodney_sounds.add(BaseGame.assetManager.get("audio/sounds/rodney/downside.wav", Sound.class));
        rodney_sounds.add(BaseGame.assetManager.get("audio/sounds/rodney/familiarize-controls.wav", Sound.class));
        rodney_sounds.add(BaseGame.assetManager.get("audio/sounds/rodney/loose-radio-contact.wav", Sound.class));
        rodney_sounds.add(BaseGame.assetManager.get("audio/sounds/rodney/mouse-trap.wav", Sound.class));
        rodney_sounds.add(BaseGame.assetManager.get("audio/sounds/rodney/shut-up.wav", Sound.class));
        rodney_sounds.add(BaseGame.assetManager.get("audio/sounds/rodney/staying-right-here.wav", Sound.class));
        rodney_sounds.add(BaseGame.assetManager.get("audio/sounds/rodney/what-the-hell-3.wav", Sound.class));
        rodney_sounds.add(BaseGame.assetManager.get("audio/sounds/rodney/you-shot-me.wav", Sound.class));
        gate_open_sound = BaseGame.assetManager.get("audio/sounds/gate_open_atlantis.mp3", Sound.class);
        john_sheppard_atlantis_secrets_sound = BaseGame.assetManager.get("audio/sounds/john sheppard/here-to-unlock-the-secrets.mp3", Sound.class);

        // i18n

        // shaders
        defaultShader = no.sandramoen.libgdx39.utils.BaseGame.assetManager.get("shaders/default.vs", no.sandramoen.libgdx39.utils.Text.class).getString();
        shockwaveShader = no.sandramoen.libgdx39.utils.BaseGame.assetManager.get("shaders/shockwave.fs", no.sandramoen.libgdx39.utils.Text.class).getString();
        backgroundShader = no.sandramoen.libgdx39.utils.BaseGame.assetManager.get("shaders/voronoi.fs", no.sandramoen.libgdx39.utils.Text.class).getString();
        glowShader = no.sandramoen.libgdx39.utils.BaseGame.assetManager.get("shaders/glow-pulse.fs", no.sandramoen.libgdx39.utils.Text.class).getString();

        // skins
        mySkin = new FWSkin(Gdx.files.internal("skins/mySkin/mySkin.json"));

        // fonts
        float scale = Gdx.graphics.getWidth() * .05f; // magic number ensures scale ~= 1, based on screen width
        scale *= 1.01f; // make x percent bigger, bigger = more fuzzy

        mySkin.get("Play-Bold20white", Font.class).scale(scale*0.25f);
        mySkin.get("Play-Bold40white", Font.class).scale(scale*0.75f);
        mySkin.get("Play-Bold59white", Font.class).scale(scale);

        // tiled maps
        level0 = BaseGame.assetManager.get("maps/level0.tmx", TiledMap.class);
        level1 = BaseGame.assetManager.get("maps/level1.tmx", TiledMap.class);
        level2 = BaseGame.assetManager.get("maps/level2.tmx", TiledMap.class);
    }
}
