package io.github.mathGame.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

import io.github.mathGame.constants.GameConstants;

/**
 * A highly reusable 8-way virtual directional pad mimicking a Gameboy.
 */
public class VirtualDPad extends Table {

    private final TextButton upLeftBtn, upBtn, upRightBtn;
    private final TextButton leftBtn, centerBtn, rightBtn;
    private final TextButton downLeftBtn, downBtn, downRightBtn;

    public VirtualDPad(Skin skin) {
        super();

        // Top Row
        upLeftBtn = createDpadButton("\\", skin);
        upBtn = createDpadButton("^", skin);
        upRightBtn = createDpadButton("/", skin);

        // Middle Row
        leftBtn = createDpadButton("<", skin);
        centerBtn = createDpadButton("", skin); // empty center
        centerBtn.setDisabled(true); // purely visual spacer
        rightBtn = createDpadButton(">", skin);

        // Bottom Row
        downLeftBtn = createDpadButton("/", skin);
        downBtn = createDpadButton("v", skin);
        downRightBtn = createDpadButton("\\", skin);

        // Layout
        float btnSize = Gdx.graphics.getWidth() * 0.14f; // ~14% of screen width

        add(upLeftBtn).size(btnSize, btnSize);
        add(upBtn).size(btnSize, btnSize);
        add(upRightBtn).size(btnSize, btnSize).row();

        add(leftBtn).size(btnSize, btnSize);
        add(centerBtn).size(btnSize, btnSize);
        add(rightBtn).size(btnSize, btnSize).row();

        add(downLeftBtn).size(btnSize, btnSize);
        add(downBtn).size(btnSize, btnSize);
        add(downRightBtn).size(btnSize, btnSize);
    }

    private TextButton createDpadButton(String text, Skin skin) {
        TextButton btn = new TextButton(text, skin);
        btn.getLabel().setFontScale(GameConstants.FONT_SCALE * 2.5f);
        
        btn.addListener(new ClickListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                btn.getColor().a = 0.5f;
                return super.touchDown(event, x, y, pointer, button);
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                super.touchUp(event, x, y, pointer, button);
                btn.getColor().a = 1.0f;
            }
        });
        
        return btn;
    }

    /**
     * Polls the current state of the 8 buttons and returns a normalized directional vector.
     * @return A vector ranging from (-1, -1) to (1, 1), normalized if diagonal.
     */
    public Vector2 getDirection() {
        float moveX = 0;
        float moveY = 0;

        // Horizontals
        if (leftBtn.isPressed() || upLeftBtn.isPressed() || downLeftBtn.isPressed()) moveX -= 1;
        if (rightBtn.isPressed() || upRightBtn.isPressed() || downRightBtn.isPressed()) moveX += 1;

        // Verticals
        if (upBtn.isPressed() || upLeftBtn.isPressed() || upRightBtn.isPressed()) moveY += 1;
        if (downBtn.isPressed() || downLeftBtn.isPressed() || downRightBtn.isPressed()) moveY -= 1;

        // Normalize
        float length = (float) Math.sqrt(moveX * moveX + moveY * moveY);
        if (length > 1) {
            moveX /= length;
            moveY /= length;
        }

        return new Vector2(moveX, moveY);
    }
}
