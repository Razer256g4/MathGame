package io.github.mathGame.model;

import lombok.Value;

/**
 * Represents a battle move with category and power.
 * Moves determine the amount of damage or healing during a combat turn.
 */
@Value
public class Move {
    /**
     * Move types that define special effects.
     */
    public enum Category {
        QUICK, HEAVY, HEAL, STATUS
    }

    /**
     * Elements used for type advantages (Fire > Leaf > Water).
     */
    public enum Element {
        FIRE, WATER, LEAF, NEUTRAL
    }

    String name;
    int power;
    Category category;
    Element element;
}

