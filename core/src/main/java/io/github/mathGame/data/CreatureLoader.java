package io.github.mathGame.data;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import io.github.mathGame.engine.MathEngine;
import io.github.mathGame.model.Creature;
import io.github.mathGame.model.Move;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads creature data from JSON files.
 * Parses creature stats, moves, and difficulty tier.
 *
 * Expected JSON structure per creature:
 * {
 *   "name":       "Fire Drake",
 *   "type":       "FIRE",
 *   "maxHP":      60,
 *   "difficulty": "HARD",    <-- optional, defaults to EASY if missing
 *   "moves": [
 *     { "name": "Ember", "power": 20, "category": "QUICK", "element": "FIRE" }
 *   ]
 * }
 */
public class CreatureLoader {
    private final JsonReader jsonReader = new JsonReader();

    /**
     * Loads all creatures from assets/data/creatures.json.
     *
     * @return A list of fully populated Creature objects.
     */
    public List<Creature> loadCreatures() {
        List<Creature> creatures = new ArrayList<>();
        try {
            JsonValue root = jsonReader.parse(Gdx.files.internal("data/creatures.json"));
            for (JsonValue entry : root) {

                // --- Base stats ---
                Creature c = new Creature(
                    entry.getString("name"),
                    entry.getString("type"),
                    entry.getInt("maxHP")
                );

                // --- Difficulty (optional field, safe default = EASY) ---
                String difficultyStr = entry.getString("difficulty", "EASY");
                try {
                    c.setDifficulty(MathEngine.Difficulty.valueOf(difficultyStr.toUpperCase()));
                } catch (IllegalArgumentException e) {
                    Gdx.app.error("CreatureLoader",
                        "Unknown difficulty '" + difficultyStr + "' for " + c.getName()
                        + ". Defaulting to EASY.");
                    c.setDifficulty(MathEngine.Difficulty.EASY);
                }

                // --- Moves ---
                JsonValue movesJson = entry.get("moves");
                if (movesJson != null && movesJson.isArray()) {
                    for (JsonValue moveEntry : movesJson) {
                        Move move = new Move(
                            moveEntry.getString("name"),
                            moveEntry.getInt("power"),
                            Move.Category.valueOf(moveEntry.getString("category").toUpperCase()),
                            Move.Element.valueOf(moveEntry.getString("element").toUpperCase())
                        );
                        c.addMove(move);
                    }
                }

                // Fallback: ensure creature always has at least one move
                if (c.getMoves().isEmpty()) {
                    c.addMove(new Move("Tackle", 10, Move.Category.QUICK, Move.Element.NEUTRAL));
                }

                creatures.add(c);
            }
        } catch (Exception e) {
            Gdx.app.error("CreatureLoader", "Error loading creatures: " + e.getMessage());
            e.printStackTrace();
        }
        return creatures;
    }
}
