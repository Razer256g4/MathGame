package io.github.mathGame;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;

import io.github.mathGame.screens.OverworldScreen;

/**
 * Main Game class that handles screen switching and resource management.
 * This class is the primary entry point for the LibGDX game logic.
 */
public class Main extends Game {
    /**
     * Shared SpriteBatch for rendering 2D elements efficiently.
     */
    public SpriteBatch batch;

    /**
     * Shared UI Skin for consistent styling across different screens.
     */
    public Skin skin;

    /**
     * Called once when the application is first created.
     * Initializes core resources and sets the starting screen.
     */
    @Override
    public void create() {
        // Initialize the batch for drawing textures
        batch = new SpriteBatch();

        // Load the default UI skin from the assets folder.
        // This includes fonts, textures, and JSON style definitions.
        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));

        // Transition to the OverworldScreen to begin the game.
        setScreen(new OverworldScreen(this));
    }

    /**
     * Called when the application is being destroyed.
     * Ensures all disposable resources are freed to prevent memory leaks.
     */
    @Override
    public void dispose() {
        if (batch != null) batch.dispose();
        if (skin != null) skin.dispose();
        // Dispose of the currently active screen
        if (getScreen() != null) getScreen().dispose();
    }
}
