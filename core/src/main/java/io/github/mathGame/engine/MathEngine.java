package io.github.mathGame.engine;

import java.util.Random;

/**
 * Generates math questions and validates answers based on difficulty.
 * Used to power move outcomes during battle.
 *
 * Supported question types by difficulty:
 *  - EASY:   Addition, Subtraction, Multiplication
 *  - MEDIUM: Division (exact), Fractions (simplify), Basic Algebra (1-step)
 *  - HARD:   Advanced Algebra (2-step), Geometry (area/perimeter), Mixed challenge
 */
public class MathEngine {

    /**
     * Difficulty tiers that control the range of operands and question types.
     */
    public enum Difficulty {
        EASY(10), MEDIUM(25), HARD(50);

        private final int maxOperand;

        Difficulty(int maxOperand) {
            this.maxOperand = maxOperand;
        }

        public int getMaxOperand() {
            return maxOperand;
        }
    }

    /**
     * Data class to hold a generated question's text and its correct integer answer.
     */
    @lombok.Value
    public static class Question {
        String text;
        int answer;
    }

    private final Random random = new Random();

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /**
     * Generates a random math question appropriate for the given difficulty.
     * All answers are guaranteed to be whole integers so existing checkAnswer()
     * logic requires no changes.
     *
     * @param difficulty The desired difficulty level.
     * @return A Question object containing the problem text and correct answer.
     */
    public Question generate(Difficulty difficulty) {
        switch (difficulty) {
            case EASY:   return generateEasy();
            case MEDIUM: return generateMedium();
            case HARD:   return generateHard();
            default:     return new Question("1 + 1", 2);
        }
    }

    /**
     * Validates a user's answer against the correct integer result.
     *
     * @param input         The text input from the user UI.
     * @param correctAnswer The pre-calculated correct answer.
     * @return true if the answer matches, false otherwise.
     */
    public boolean checkAnswer(String input, int correctAnswer) {
        try {
            return Integer.parseInt(input.trim()) == correctAnswer;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // EASY: Addition, Subtraction, Multiplication
    // -------------------------------------------------------------------------

    private Question generateEasy() {
        int max = Difficulty.EASY.getMaxOperand();
        int op  = random.nextInt(3);
        int a   = random.nextInt(max) + 1;
        int b   = random.nextInt(max) + 1;

        switch (op) {
            case 0: // Addition
                return new Question(a + " + " + b + " = ?", a + b);

            case 1: // Subtraction — ensure non-negative result
                if (a < b) { int t = a; a = b; b = t; }
                return new Question(a + " - " + b + " = ?", a - b);

            case 2: // Multiplication — scale down operands to stay manageable
                int multMax = (int) Math.sqrt(max) + 2;
                a = random.nextInt(multMax) + 1;
                b = random.nextInt(multMax) + 1;
                return new Question(a + " × " + b + " = ?", a * b);

            default:
                return new Question("1 + 1 = ?", 2);
        }
    }

    // -------------------------------------------------------------------------
    // MEDIUM: Exact Division, Fraction Simplification, 1-Step Algebra
    // -------------------------------------------------------------------------

    private Question generateMedium() {
        int type = random.nextInt(3);
        switch (type) {
            case 0: return generateDivision();
            case 1: return generateFractionSimplify();
            case 2: return generateOneStepAlgebra();
            default: return generateDivision();
        }
    }

    /**
     * Division question where b always divides a evenly (no decimals).
     * Example: "48 ÷ 6 = ?"  → answer: 8
     */
    private Question generateDivision() {
        // Pick a divisor first, then build a dividend that divides cleanly
        int divisor  = random.nextInt(9) + 2;          // 2–10
        int quotient = random.nextInt(10) + 1;         // 1–10
        int dividend = divisor * quotient;
        return new Question(dividend + " ÷ " + divisor + " = ?", quotient);
    }

    /**
     * Fraction simplification question.
     * Generates a fraction (n/d) that simplifies to a whole integer.
     * Example: "Simplify: 18 / 6 = ?"  → answer: 3
     *
     * Note: We keep it as whole-number results to stay compatible with
     * the integer answer system. True fractional simplification (e.g. 3/4)
     * would require a future answer-type extension.
     */
    private Question generateFractionSimplify() {
        int denominator = random.nextInt(8) + 2;       // 2–9
        int result      = random.nextInt(10) + 1;      // 1–10
        int numerator   = denominator * result;
        return new Question("Simplify: " + numerator + " / " + denominator + " = ?", result);
    }

    /**
     * One-step linear algebra question.
     * Forms: x + b = c  or  x - b = c  or  x × b = c
     * Example: "x + 7 = 15 → x = ?"  → answer: 8
     */
    private Question generateOneStepAlgebra() {
        int op = random.nextInt(3);
        int x  = random.nextInt(15) + 1;   // The hidden value (answer)
        int b  = random.nextInt(10) + 1;

        switch (op) {
            case 0: // x + b = c
                return new Question("x + " + b + " = " + (x + b) + "  →  x = ?", x);

            case 1: // x - b = c  (ensure c ≥ 0)
                int safeX = b + random.nextInt(10) + 1; // guarantees x > b
                return new Question("x - " + b + " = " + (safeX - b) + "  →  x = ?", safeX);

            case 2: // x × b = c
                return new Question("x × " + b + " = " + (x * b) + "  →  x = ?", x);

            default:
                return new Question("x + 1 = 2  →  x = ?", 1);
        }
    }

    // -------------------------------------------------------------------------
    // HARD: 2-Step Algebra, Geometry (Area / Perimeter), Mixed
    // -------------------------------------------------------------------------

    private Question generateHard() {
        int type = random.nextInt(3);
        switch (type) {
            case 0: return generateTwoStepAlgebra();
            case 1: return generateGeometryArea();
            case 2: return generateGeometryPerimeter();
            default: return generateTwoStepAlgebra();
        }
    }

    /**
     * Two-step linear algebra: a·x + b = c
     * Example: "3x + 5 = 20 → x = ?"  → answer: 5
     */
    private Question generateTwoStepAlgebra() {
        int a = random.nextInt(5) + 2;     // coefficient 2–6
        int x = random.nextInt(8) + 1;     // the answer 1–8
        int b = random.nextInt(10) + 1;    // constant 1–10
        int c = a * x + b;
        return new Question(a + "x + " + b + " = " + c + "  →  x = ?", x);
    }

    /**
     * Area of a rectangle: A = width × height
     * Example: "Rectangle: width=6, height=7. Area = ?"  → answer: 42
     */
    private Question generateGeometryArea() {
        int width  = random.nextInt(12) + 2;   // 2–13
        int height = random.nextInt(12) + 2;
        int area   = width * height;
        return new Question(
            "Rectangle: width=" + width + ", height=" + height + "\nArea = ?",
            area
        );
    }

    /**
     * Perimeter of a rectangle: P = 2(width + height)
     * Example: "Rectangle: width=4, height=5. Perimeter = ?"  → answer: 18
     */
    private Question generateGeometryPerimeter() {
        int width     = random.nextInt(10) + 2;   // 2–11
        int height    = random.nextInt(10) + 2;
        int perimeter = 2 * (width + height);
        return new Question(
            "Rectangle: width=" + width + ", height=" + height + "\nPerimeter = ?",
            perimeter
        );
    }
}
