package no.sandramoen.libgdx39;


import no.sandramoen.libgdx39.screens.gameplay.LevelScreen;
import no.sandramoen.libgdx39.screens.shell.MenuScreen;
import no.sandramoen.libgdx39.utils.BaseGame;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class MyGdxGame extends BaseGame {

    @Override
    public void create() {
        super.create();
        //setActiveScreen(new SplashScreen());
        //setActiveScreen(new MenuScreen());

        //setActiveScreen(new LevelSelectScreen());
        setActiveScreen(new LevelScreen());
    }
}
