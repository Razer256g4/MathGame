package io.github.mathGame.model;

import java.util.ArrayList;
import java.util.List;

import io.github.mathGame.engine.MathEngine;
import lombok.Getter;
import lombok.Setter;

/**
 * Represents a creature (MathMon) with combat stats, level, and move set.
 * Manages HP and fainted status.
 */
@Getter
public class Creature {
    private final String name;
    private final String type;
    private final int maxHP;
    private int currentHP;
    private final List<Move> moves;

    /**
     * The math difficulty tier this creature uses in battle.
     * Defaults to EASY so all existing code and JSON entries without a
     * "difficulty" field continue to work without modification.
     */
    @Setter
    private MathEngine.Difficulty difficulty;

    /**
     * Initializes a Creature with base stats.
     *
     * @param name  The display name.
     * @param type  The elemental type.
     * @param maxHP The maximum health capacity.
     */
    public Creature(String name, String type, int maxHP) {
        this.name       = name;
        this.type       = type;
        this.maxHP      = maxHP;
        this.currentHP  = maxHP;
        this.moves      = new ArrayList<>();
        this.difficulty = MathEngine.Difficulty.EASY; // safe default
    }

    /**
     * Adds a move to the creature's repertoire.
     * Limited to 4 moves total.
     *
     * @param move The move to add.
     */
    public void addMove(Move move) {
        if (moves.size() < 4) {
            moves.add(move);
        }
    }

    /**
     * Reduces the creature's current health by the specified amount.
     * Prevents HP from dropping below zero.
     *
     * @param damage The amount of HP to remove.
     */
    public void applyDamage(int damage) {
        currentHP = Math.max(0, currentHP - damage);
    }

    /**
     * Increases the creature's health by the specified amount.
     * Prevents HP from exceeding maxHP.
     *
     * @param amount The amount of HP to restore.
     */
    public void heal(int amount) {
        currentHP = Math.min(maxHP, currentHP + amount);
    }

    /**
     * Checks if the creature can no longer fight.
     *
     * @return true if HP is zero or less.
     */
    public boolean isFainted() {
        return currentHP <= 0;
    }
}
