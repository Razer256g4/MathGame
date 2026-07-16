package io.github.mathGame.engine;

import io.github.mathGame.model.Creature;
import io.github.mathGame.model.Move;

/**
 * Handles the calculation of damage and state transitions in battle.
 * Implements the core combat rules.
 */
public class BattleController {
    /**
     * Possible states for the battle state machine.
     */
    public enum BattleState {
        PLAYER_TURN
    }

    /**
     * Initializes the controller with a reference to the math engine.
     *
     * @param mathEngine The engine responsible for question logic.
     */
    public BattleController(MathEngine mathEngine) {
        BattleState currentState = BattleState.PLAYER_TURN;
    }

    /**
     * Executes a combat move and calculates the resulting health changes.
     * Includes logic for healing and elemental type advantages.
     *
     * @param move The move being performed.
     * @param attacker The creature performing the move.
     * @param defender The creature receiving the move.
     * @param isCorrect Whether the user answered the math question correctly.
     * @return The amount of damage dealt (or healing applied).
     */
    public int executeMove(Move move, Creature attacker, Creature defender, boolean isCorrect) {
        if (move == null || attacker == null || defender == null) return 0;

        int value = 0;
        if (move.getCategory() == Move.Category.HEAL) {
            // Restore HP to the attacker
            value = move.getPower();
            attacker.heal(value);
        } else {
            // Calculate damage based on math question accuracy
            // Correct answer deals 100% power, incorrect deals 50%
            int damage = isCorrect ? move.getPower() : move.getPower() / 2;

            // Simple type advantage (Fire > Leaf > Water > Fire)
            // Multiplies damage by 1.5x if the attacker has the advantage
            float multiplier = getTypeMultiplier(move.getElement(), defender.getType());
            damage = (int) (damage * multiplier);

            // Subtract health from the target
            defender.applyDamage(damage);
            value = damage;
        }
        return value;
    }

    /**
     * Internal helper to determine elemental multipliers.
     *
     * @param moveType The elemental type of the attack.
     * @param defenderType The elemental type of the target creature.
     * @return A multiplier value (1.0 or 1.5).
     */
    private float getTypeMultiplier(Move.Element moveType, String defenderType) {
        if (moveType == Move.Element.FIRE && defenderType.equalsIgnoreCase("LEAF")) return 1.5f;
        if (moveType == Move.Element.LEAF && defenderType.equalsIgnoreCase("WATER")) return 1.5f;
        if (moveType == Move.Element.WATER && defenderType.equalsIgnoreCase("FIRE")) return 1.5f;
        return 1.0f;
    }
}
