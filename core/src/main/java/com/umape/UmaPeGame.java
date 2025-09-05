package com.umape;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.umape.screens.SplashScreen;

public class UmaPeGame extends Game {
    public SpriteBatch batch;

    // Dimensiones de pantalla
    public static final int SCREEN_WIDTH = 800;
    public static final int SCREEN_HEIGHT = 600;

    @Override
    public void create() {
        batch = new SpriteBatch();

        // Empezar con la pantalla de splash
        setScreen(new SplashScreen(this));
    }

    @Override
    public void dispose() {
        super.dispose();
        if (batch != null) {
            batch.dispose();
        }
    }
}
