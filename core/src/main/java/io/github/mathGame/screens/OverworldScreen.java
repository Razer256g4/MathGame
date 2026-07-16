package io.github.mathGame.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.mathGame.Main;
import io.github.mathGame.constants.GameConstants;
import io.github.mathGame.data.CreatureLoader;
import io.github.mathGame.engine.MathEngine;
import io.github.mathGame.model.Creature;
import io.github.mathGame.model.Move;

import java.util.List;
import java.util.Random;

/**
 * Screen for exploration and triggering encounters.
 * Acts as the "World Map" where the player can find wild MathMon.
 *
 * Creatures loaded from JSON carry their own difficulty tier, so
 * the math questions in battle scale automatically per enemy.
 */
public class OverworldScreen extends ScreenAdapter {
    private final Main game;
    private final Stage stage;
    private final Creature playerPartyMember;

    public OverworldScreen(Main game) {
        this.game  = game;
        this.stage = new Stage(new ScreenViewport());

        // Player creature — always EASY difficulty (player doesn't answer for themselves)
        playerPartyMember = new Creature("Player Hero", "NEUTRAL", 100);
        playerPartyMember.addMove(new Move("Tackle", 10, Move.Category.QUICK, Move.Element.NEUTRAL));
        playerPartyMember.addMove(new Move("Heal",   15, Move.Category.HEAL,  Move.Element.NEUTRAL));

        initUI();
    }

    private void initUI() {
        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Label label = new Label("Exploring the World...", game.skin);
        label.setFontScale(GameConstants.FONT_SCALE);
        table.add(label).padBottom(20).row();

        TextButton encounterButton = new TextButton("Find Wild MathMon", game.skin);
        encounterButton.getLabel().setFontScale(GameConstants.FONT_SCALE);
        encounterButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                startEncounter();
            }
        });
        table.add(encounterButton)
            .width(GameConstants.ENCOUNTER_BUTTON_WIDTH)
            .height(GameConstants.ENCOUNTER_BUTTON_HEIGHT);
    }

    /**
     * Loads a random creature from JSON and transitions to BattleScreen.
     * The creature's difficulty field (set in JSON) drives math question difficulty.
     *
     * Fallback enemy is EASY so the game never crashes without a valid JSON.
     */
    private void startEncounter() {
        CreatureLoader loader = new CreatureLoader();
        List<Creature> wildCreatures = loader.loadCreatures();

        Creature enemy;
        if (wildCreatures == null || wildCreatures.isEmpty()) {
            Gdx.app.error("OverworldScreen", "No creatures loaded! Using fallback.");

            // Fallback enemy — explicitly EASY so difficulty is always defined
            enemy = new Creature("Wild Slime", "NEUTRAL", 20);
            enemy.setDifficulty(MathEngine.Difficulty.EASY);
            enemy.addMove(new Move("Bop", 5, Move.Category.QUICK, Move.Element.NEUTRAL));
        } else {
            enemy = wildCreatures.get(new Random().nextInt(wildCreatures.size()));
        }

        game.setScreen(new BattleScreen(game, playerPartyMember, enemy));
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.2f, 0.5f, 0.2f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
    }
}
