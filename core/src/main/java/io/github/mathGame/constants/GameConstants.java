package io.github.mathGame.constants;

import lombok.experimental.UtilityClass;

/**
 * Global constants used throughout the game to ensure consistency.
 * Moving constants here makes it easier to tune game balance and UI scale in one place.
 */
@UtilityClass
public class GameConstants {

    // UI Constants
    public static final float FONT_SCALE = 1.5f;
    public static final float UI_ANIMATION_DELAY = 1.5f;
    public static final float BUTTON_WIDTH = 200f;
    public static final float BUTTON_HEIGHT = 80f;
    public static final float ENCOUNTER_BUTTON_WIDTH = 300f;
    public static final float ENCOUNTER_BUTTON_HEIGHT = 80f;

    // Battle Logic Constant
    public static final float ENEMY_SIMULATED_ACCURACY = 0.7f;
}
