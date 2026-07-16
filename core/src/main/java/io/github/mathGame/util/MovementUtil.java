package io.github.mathGame.util;

import com.badlogic.gdx.math.Vector2;

import lombok.experimental.UtilityClass;

/**
 * Utility methods for applying movement bounds and updates.
 *
 * Keeping movement logic in a separate class makes screens thinner and
 * allows reuse between overworld/battle or other future areas.
 */
@UtilityClass
public class MovementUtil {


    /**
     * Applies a generic directional vector to a position, moving it by the given speed
     * and delta time. The result is clamped bounds.
     *
     * @param x current x position
     * @param y current y position
     * @param speed movement speed in units per second
     * @param delta time step in seconds
     * @param minX minimum allowed x coordinate
     * @param minY minimum allowed y coordinate
     * @param maxX maximum allowed x coordinate
     * @param maxY maximum allowed y coordinate
     * @param direction The normalized Vector2 indicating which way to move.
     * @return updated position vector
     */
    public static Vector2 applyMovementVector(float x,
                                             float y,
                                             float speed,
                                             float delta,
                                             float minX,
                                             float minY,
                                             float maxX,
                                             float maxY,
                                             Vector2 direction) {
        if (direction != null) {
            x += direction.x * speed * delta;
            y += direction.y * speed * delta;
        }

        x = Math.max(minX, Math.min(maxX, x));
        y = Math.max(minY, Math.min(maxY, y));

        return new Vector2(x, y);
    }
}
