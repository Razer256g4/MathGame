package io.github.mathGame.screens;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import io.github.mathGame.ui.VirtualDPad;
import io.github.mathGame.ui.VirtualNumPad;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Timer;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import io.github.mathGame.Main;
import io.github.mathGame.constants.GameConstants;
import io.github.mathGame.engine.BattleController;
import io.github.mathGame.engine.MathEngine;
import io.github.mathGame.model.Creature;
import io.github.mathGame.model.Move;
import io.github.mathGame.util.MovementUtil;

/**
 * Screen that handles the Battle UI and interaction.
 * Manages the turn-based flow between player and enemy.
 *
 * Math difficulty is now driven by the enemy creature's difficulty tier,
 * so harder enemies automatically trigger harder questions.
 */
public class BattleScreen extends ScreenAdapter {
    private final Main game;
    private final Stage stage;
    private final Creature player;
    private final Creature enemy;
    private final BattleController battleController;
    private final MathEngine mathEngine;
    private final ShapeRenderer shapeRenderer;

    /**
     * Difficulty tier pulled from the enemy creature.
     * This replaces the previous hardcoded MathEngine.Difficulty.EASY.
     */
    private final MathEngine.Difficulty battleDifficulty;

    private Label playerHPLabel;
    private Label enemyHPLabel;
    private Label logLabel;
    private Table moveTable;
    private Table mathOverlay;          // permanent overlay replacing Dialog
    private Table engagementOverlay;    // permanent overlay for "Do you want to battle?"
    private Label mathQuestionLabel;    // updated each time a question is shown
    private TextField mathAnswerField;  // input field in the overlay
    private Move mathPendingMove;       // move waiting for answer
    private MathEngine.Question currentQuestion;
    private VirtualDPad virtualDPad;
    private VirtualNumPad virtualNumPad;
    // True when running on a desktop – toggles keyboard input and hides virtual controls
    private final boolean isDesktop;
    private float enemyX, enemyY;
    private float playerX, playerY;
    private float enemyR, enemyG, enemyB;
    private static final float PLAYER_SPEED = 150f;
    private static final float CIRCLE_RADIUS = 30f;
    private boolean battleStarted = false;
    private boolean battlePromptShown = false;
    private static final float ENGAGEMENT_DISTANCE = 80f;

    public BattleScreen(Main game, Creature player, Creature enemy) {
        this.game             = game;
        this.player           = player;
        this.enemy            = enemy;
        this.mathEngine       = new MathEngine();
        this.battleController = new BattleController(mathEngine);
        this.stage            = new Stage(new ScreenViewport());
        this.shapeRenderer    = new ShapeRenderer();
        this.isDesktop = Gdx.app.getType() == Application.ApplicationType.Desktop;

        // Key change: read difficulty from the enemy rather than hardcoding EASY
        this.battleDifficulty = enemy.getDifficulty();

        // Initialize positions restricted to top 75% playable area
        float minPlayableY = Gdx.graphics.getHeight() * 0.25f;
        float playAreaHeight = Gdx.graphics.getHeight() * 0.75f;
        this.enemyX = Gdx.graphics.getWidth() * 0.75f;
        this.enemyY = minPlayableY + (playAreaHeight * 0.75f);
        this.playerX = Gdx.graphics.getWidth() * 0.25f;
        this.playerY = minPlayableY + (playAreaHeight * 0.25f);
        this.enemyR = 0.8f;
        this.enemyG = 0.2f;
        this.enemyB = 0.2f;

        initUI();
    }

    /**
     * Initializes all UI components for the battle screen.
     */
private void initUI() {
    // ---------------- TOP UI ----------------
    Table topTable = new Table();
    topTable.setFillParent(true);
    topTable.setTouchable(Touchable.childrenOnly);
    topTable.top();
    stage.addActor(topTable);

    Table statusTable = new Table();

    enemyHPLabel = new Label(
        enemy.getName() + " HP: " + enemy.getCurrentHP(), game.skin);
    enemyHPLabel.setFontScale(GameConstants.FONT_SCALE);

    playerHPLabel = new Label(
        player.getName() + " HP: " + player.getCurrentHP(), game.skin);
    playerHPLabel.setFontScale(GameConstants.FONT_SCALE);

    Table enemyRow = new Table();
    enemyRow.add(enemyHPLabel).padRight(10);

    statusTable.add(enemyRow).row();
    statusTable.add(playerHPLabel).pad(20);

    topTable.add(statusTable).expandX().top().padTop(20);

    // ---------------- CENTER / LOWER UI ----------------
    Table centerTable = new Table();
    centerTable.setFillParent(true);
    centerTable.setTouchable(Touchable.childrenOnly);
    centerTable.bottom();
    stage.addActor(centerTable);

    moveTable = new Table();
    moveTable.setVisible(false);
    refreshMoveButtons();

    // On mobile, push move table above the 25% input bar. On desktop, use a small fixed pad.
    float movePadBottom = isDesktop ? 40 : Gdx.graphics.getHeight() * 0.26f;
    centerTable.add(moveTable).padBottom(movePadBottom).row();

    // ---------------- BOTTOM MESSAGE ----------------
    Table bottomTable = new Table();
    bottomTable.setFillParent(true);
    bottomTable.setTouchable(Touchable.childrenOnly);
    bottomTable.bottom();
    stage.addActor(bottomTable);

    logLabel = new Label("Approach the enemy to engage!", game.skin);
    logLabel.setFontScale(GameConstants.FONT_SCALE);
    logLabel.setWrap(true);
    logLabel.setAlignment(Align.center);

    // On mobile, push log label above the 25% input bar. On desktop, minimal pad.
    float logPadBottom = isDesktop ? 20 : Gdx.graphics.getHeight() * 0.26f;
    bottomTable.add(logLabel)
        .expandX()
        .fillX()
        .padLeft(20)
        .padRight(20)
        .padBottom(logPadBottom);

    // ---------------- ENGAGEMENT OVERLAY ("Do you want to battle?") ----------------
    engagementOverlay = new Table(game.skin);
    engagementOverlay.setTouchable(Touchable.childrenOnly);
    engagementOverlay.setVisible(false);

    float engW = Gdx.graphics.getWidth() * 0.75f;
    float btnW  = engW * 0.4f;
    float btnH  = Gdx.graphics.getHeight() * 0.1f;

    Label engLabel = new Label("Do you want to battle?", game.skin);
    engLabel.setFontScale(GameConstants.FONT_SCALE * 2.0f);
    engLabel.setAlignment(Align.center);
    engLabel.setWrap(true);
    engagementOverlay.add(engLabel).width(engW).pad(16).row();

    // Nested button row — always centred inside the overlay
    Table btnRow = new Table();
    TextButton yesBtn = new TextButton("  Yes!  ", game.skin);
    yesBtn.getLabel().setFontScale(GameConstants.FONT_SCALE * 1.5f);
    yesBtn.addListener(new ChangeListener() {
        @Override
        public void changed(ChangeEvent event, Actor actor) {
            engagementOverlay.setVisible(false);
            battleStarted = true;
            moveTable.setVisible(true);
            logLabel.setText("What will " + player.getName() + " do?");
        }
    });
    TextButton noBtn = new TextButton("  No  ", game.skin);
    noBtn.getLabel().setFontScale(GameConstants.FONT_SCALE * 1.5f);
    noBtn.addListener(new ChangeListener() {
        @Override
        public void changed(ChangeEvent event, Actor actor) {
            engagementOverlay.setVisible(false);
            battlePromptShown = false;
        }
    });
    btnRow.add(yesBtn).width(btnW).height(btnH).padRight(16);
    btnRow.add(noBtn).width(btnW).height(btnH);
    engagementOverlay.add(btnRow).center().padBottom(16).row();

    // Position in the midpoint of the top 75% game area, horizontally centred
    engagementOverlay.pack();
    float gameAreaMidY = Gdx.graphics.getHeight() * 0.25f
        + (Gdx.graphics.getHeight() * 0.75f - engagementOverlay.getPrefHeight()) / 2f;
    engagementOverlay.setPosition(
        (Gdx.graphics.getWidth() - engW) / 2f,
        gameAreaMidY
    );
    stage.addActor(engagementOverlay);

    // ---------------- MATH CHALLENGE OVERLAY (hidden until needed) ----------------
    // Built once, sits permanently in the stage BEFORE the input containers so it
    // does NOT block touches to the numpad/dpad below it.
    mathOverlay = new Table(game.skin);
    mathOverlay.setFillParent(false);
    mathOverlay.setTouchable(Touchable.childrenOnly);
    mathOverlay.setVisible(false);

    float overlayW = Gdx.graphics.getWidth() * 0.85f;
    float overlayH = Gdx.graphics.getHeight() * 0.45f;

    mathQuestionLabel = new Label("", game.skin);
    mathQuestionLabel.setFontScale(GameConstants.FONT_SCALE * 2.5f);
    mathQuestionLabel.setAlignment(Align.center);
    mathQuestionLabel.setWrap(true);
    mathOverlay.add(mathQuestionLabel).width(overlayW).pad(20).row();

    mathAnswerField = new TextField("", game.skin);
    mathAnswerField.getStyle().font.getData().setScale(GameConstants.FONT_SCALE * 1.5f);
    // Desktop: allow native keyboard; Mobile: virtual numpad only
    mathAnswerField.setTouchable(isDesktop ? Touchable.enabled : Touchable.disabled);
    mathOverlay.add(mathAnswerField).width(overlayW * 0.5f).height(100).pad(10).row();

    TextButton attackBtn = new TextButton("ATTACK!", game.skin);
    attackBtn.getLabel().setFontScale(GameConstants.FONT_SCALE * 1.5f);
    attackBtn.addListener(new ChangeListener() {
        @Override
        public void changed(ChangeEvent event, Actor actor) {
            if (mathPendingMove == null) return;
            boolean correct = mathEngine.checkAnswer(mathAnswerField.getText(), currentQuestion.getAnswer());
            mathOverlay.setVisible(false);
            virtualNumPad.unbind();
            resolvePlayerTurn(mathPendingMove, correct);
            mathPendingMove = null;
        }
    });
    mathOverlay.add(attackBtn).width(overlayW * 0.5f).height(100).pad(10);

    // Size + centre horizontally above the input bar
    mathOverlay.pack();
    mathOverlay.setSize(overlayW, overlayH);
    mathOverlay.setPosition(
        (Gdx.graphics.getWidth() - overlayW) / 2f,
        Gdx.graphics.getHeight() * 0.25f + 20
    );
    stage.addActor(mathOverlay);

    // On mobile: bottom 25% is strict input compartment with virtual controls.
    // On desktop: no virtual controls, full screen is play area.
    Table bottomContainer = new Table();
    bottomContainer.setFillParent(true);
    bottomContainer.bottom();
    bottomContainer.setTouchable(Touchable.childrenOnly);
    stage.addActor(bottomContainer);

    float halfWidth = Gdx.graphics.getWidth() * 0.5f;
    float bottomHeight = Gdx.graphics.getHeight() * 0.25f;

    // Left 50% - Virtual NumPad
    virtualNumPad = new VirtualNumPad(game.skin);
    Table leftContainer = new Table();
    leftContainer.add(virtualNumPad).center();
    bottomContainer.add(leftContainer).width(halfWidth).height(bottomHeight);

    // Right 50% - Virtual D-Pad
    virtualDPad = new VirtualDPad(game.skin);
    Table rightContainer = new Table();
    rightContainer.add(virtualDPad).center();
    bottomContainer.add(rightContainer).width(halfWidth).height(bottomHeight);

    // On desktop, hide the entire virtual control bar
    bottomContainer.setVisible(!isDesktop);
}

    /**
     * Rebuilds the move buttons based on player's current moves.
     */
    private void refreshMoveButtons() {
        moveTable.clear();
        for (Move move : player.getMoves()) {
            TextButton moveBtn = new TextButton(move.getName(), game.skin);
            moveBtn.getLabel().setFontScale(GameConstants.FONT_SCALE);

            moveBtn.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    onMoveSelected(move);
                }
            });
            moveTable.add(moveBtn)
                .width(GameConstants.BUTTON_WIDTH)
                .height(GameConstants.BUTTON_HEIGHT)
                .pad(10);
            if (player.getMoves().indexOf(move) % 2 == 1) moveTable.row();
        }
    }

    /**
     * Called when the player selects an attack move.
     * Generates a question using the enemy's difficulty tier.
     */
    private void onMoveSelected(Move move) {
        moveTable.setVisible(false);

        // *** The core fix: use battleDifficulty instead of hardcoded EASY ***
        currentQuestion = mathEngine.generate(battleDifficulty);

        showMathDialog(move);
    }

    /**
     * Shows the permanent math overlay with the current question.
     * Uses no Dialog widget - avoids all touch-blocking issues.
     */
    private void showMathDialog(Move move) {
        mathPendingMove = move;
        mathAnswerField.setText("");
        mathQuestionLabel.setText("MATH CHALLENGE — " + battleDifficulty.name()
            + "\n" + currentQuestion.getText());
        mathOverlay.setVisible(true);

        if (isDesktop) {
            // On desktop: give native keyboard focus to the answer field
            stage.setKeyboardFocus(mathAnswerField);
        } else {
            // On mobile: wire virtual numpad to submit via ATTACK button
            virtualNumPad.bindTo(mathAnswerField, () -> {
                TextButton attackBtn = (TextButton) mathOverlay.getChildren().get(2);
                ChangeListener.ChangeEvent ev = new ChangeListener.ChangeEvent();
                attackBtn.fire(ev);
            });
        }
    }

    /**
     * Resolves the player's part of the turn.
     */
    private void resolvePlayerTurn(Move playerMove, boolean correct) {
        virtualNumPad.unbind();
        
        int damage = battleController.executeMove(playerMove, player, enemy, correct);
        String msg = player.getName() + " used " + playerMove.getName() + "!";
        if (correct) {
            msg += "\nCorrect! Critical Hit! (" + damage + " dmg)";
        } else {
            msg += "\nIncorrect! The attack was weak. (" + damage + " dmg)";
        }
        logLabel.setText(msg);
        updateHP();

        Timer.schedule(new Timer.Task() {
            @Override
            public void run() {
                if (enemy.isFainted()) {
                    logLabel.setText("Victory! " + enemy.getName() + " fainted.");
                    endBattle();
                } else {
                    resolveEnemyTurn();
                }
            }
        }, GameConstants.UI_ANIMATION_DELAY);
    }

    /**
     * Resolves the enemy's part of the turn.
     */
    private void resolveEnemyTurn() {
        Move enemyMove = enemy.getMoves().get(0);
        boolean enemyCorrect = Math.random() < GameConstants.ENEMY_SIMULATED_ACCURACY;

        int damage = battleController.executeMove(enemyMove, enemy, player, enemyCorrect);
        logLabel.setText(enemy.getName() + " used " + enemyMove.getName()
            + "!\n" + player.getName() + " took " + damage + " damage.");
        updateHP();

        Timer.schedule(new Timer.Task() {
            @Override
            public void run() {
                if (player.isFainted()) {
                    logLabel.setText("Game Over! " + player.getName() + " fainted.");
                    endBattle();
                } else {
                    logLabel.setText("What will " + player.getName() + " do?");
                    moveTable.setVisible(true);
                }
            }
        }, GameConstants.UI_ANIMATION_DELAY);
    }

    private void updateHP() {
        playerHPLabel.setText(player.getName() + " HP: " + player.getCurrentHP());
        enemyHPLabel.setText(enemy.getName() + " HP: " + enemy.getCurrentHP());
    }

    private void endBattle() {
        moveTable.clear();
        moveTable.setVisible(true);
        TextButton backBtn = new TextButton("Return to World", game.skin);
        backBtn.getLabel().setFontScale(GameConstants.FONT_SCALE);
        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new OverworldScreen(game));
            }
        });
        moveTable.add(backBtn).width(300).height(80);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        // Handle directional input
        handleInput(delta);

        // Check for engagement with enemy (before battle starts)
        if (!battleStarted && !battlePromptShown) {
            checkEngagement();
        }

        Gdx.gl.glClearColor(0.1f, 0.1f, 0.2f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Draw creatures as colored circles
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        // Enemy (red circle)
        shapeRenderer.setColor(enemyR, enemyG, enemyB, 1);
        shapeRenderer.circle(enemyX, enemyY, CIRCLE_RADIUS);
        // Player (blue circle)
        shapeRenderer.setColor(0.2f, 0.2f, 0.8f, 1);
        shapeRenderer.circle(playerX, playerY, CIRCLE_RADIUS);
        shapeRenderer.end();

        stage.act(delta);
        stage.draw();
    }

    private void handleInput(float delta) {
        if (battleStarted) return; // Don't move during battle

        Vector2 direction;
        if (isDesktop) {
            // Keyboard: WASD + Arrow keys
            float dx = 0, dy = 0;
            if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT))  dx -= 1;
            if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) dx += 1;
            if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP))    dy += 1;
            if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN))  dy -= 1;
            // Normalize diagonal
            float len = (float) Math.sqrt(dx * dx + dy * dy);
            if (len > 1) { dx /= len; dy /= len; }
            direction = new Vector2(dx, dy);
        } else {
            direction = virtualDPad.getDirection();
        }

        float minY = isDesktop ? CIRCLE_RADIUS : (Gdx.graphics.getHeight() * 0.25f) + CIRCLE_RADIUS;
        Vector2 pos = MovementUtil.applyMovementVector(
            playerX, playerY,
            PLAYER_SPEED, delta,
            CIRCLE_RADIUS, minY,
            Gdx.graphics.getWidth() - CIRCLE_RADIUS,
            Gdx.graphics.getHeight() - CIRCLE_RADIUS,
            direction
        );
        playerX = pos.x;
        playerY = pos.y;
    }

    private void checkEngagement() {
        float dx = playerX - enemyX;
        float dy = playerY - enemyY;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        if (distance < ENGAGEMENT_DISTANCE) {
            showEngagementPrompt();
            battlePromptShown = true;
        }
    }

    private void showEngagementPrompt() {
        engagementOverlay.setVisible(true);
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
        shapeRenderer.dispose();
    }
}
