package io.github.mathGame.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

import io.github.mathGame.constants.GameConstants;

/**
 * A reusable on-screen Numpad for mathGame input that hooks directly into a TextField,
 * completely bypassing the mobile OS soft keyboard.
 */
public class VirtualNumPad extends Table {

    private TextField targetField;
    private Runnable onSubmitAction;

    public VirtualNumPad(Skin skin) {
        super();

        float btnSize = Gdx.graphics.getWidth() * 0.12f; // ~12% of screen width per button

        // Setup the Numpad Grid
        // Row 1
        addButton("7", skin, btnSize);
        addButton("8", skin, btnSize);
        addButton("9", skin, btnSize);
        addButton("/", skin, btnSize); // requested fraction support
        row();

        // Row 2
        addButton("4", skin, btnSize);
        addButton("5", skin, btnSize);
        addButton("6", skin, btnSize);
        addActionButton("Del", skin, btnSize, this::handleDelete);
        row();

        // Row 3
        addButton("1", skin, btnSize);
        addButton("2", skin, btnSize);
        addButton("3", skin, btnSize);
        addActionButton("Enter", skin, btnSize, this::handleSubmit);
        row();

        // Row 4
        addButton("0", skin, btnSize);
        addButton(".", skin, btnSize); // requested decimal support
    }

    /**
     * Binds this Numpad to a specific external TextField so its buttons
     * type directly into it.
     */
    public void bindTo(TextField field, Runnable onSubmit) {
        this.targetField = field;
        this.onSubmitAction = onSubmit;
    }

    public void unbind() {
        this.targetField = null;
        this.onSubmitAction = null;
    }

    private void addButton(String text, Skin skin, float size) {
        TextButton btn = new TextButton(text, skin);
        btn.getLabel().setFontScale(GameConstants.FONT_SCALE * 2.0f);
        btn.addListener(new ClickListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                btn.getColor().a = 0.5f; // Visual feedback
                if (targetField != null) {
                    targetField.setText(targetField.getText() + text);
                    targetField.setCursorPosition(targetField.getText().length());
                }
                return super.touchDown(event, x, y, pointer, button);
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                super.touchUp(event, x, y, pointer, button);
                btn.getColor().a = 1.0f;
            }
        });
        add(btn).size(size, size).pad(5);
    }

    private void addActionButton(String text, Skin skin, float size, Runnable action) {
        TextButton btn = new TextButton(text, skin);
        btn.getLabel().setFontScale(GameConstants.FONT_SCALE * 1.5f);
        btn.addListener(new ClickListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                btn.getColor().a = 0.5f; // Visual feedback
                action.run();
                return super.touchDown(event, x, y, pointer, button);
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                super.touchUp(event, x, y, pointer, button);
                btn.getColor().a = 1.0f;
            }
        });
        add(btn).size(size, size).pad(5);
    }

    private void handleDelete() {
        if (targetField != null) {
            String currentText = targetField.getText();
            if (currentText.length() > 0) {
                targetField.setText(currentText.substring(0, currentText.length() - 1));
                targetField.setCursorPosition(targetField.getText().length());
            }
        }
    }

    private void handleSubmit() {
        if (onSubmitAction != null) {
            onSubmitAction.run();
        }
    }
}
