package org.arkanoid.arkanoid.myProject.System.UserDatabase;

import org.arkanoid.arkanoid.myProject.System.Controller.GameManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HighScoreServiceTest {

    private GameManager gameManager;

    @BeforeEach
    void setUp() {
        gameManager = new GameManager();
    }

    @Test
    void submitScore() {
        // Basic score submission test
        gameManager.setScore(1000);
        assertEquals(1000, gameManager.getScore());
    }

    @Test
    void testScoreOverflow_MaxIntValue() {
        // Test with maximum integer value
        gameManager.setScore(Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, gameManager.getScore());
    }

    @Test
    void testScoreOverflow_BeyondMaxInt() {
        // Test overflow scenario - adding to max value
        gameManager.setScore(Integer.MAX_VALUE);
        int currentScore = gameManager.getScore();

        // Attempting to add more would cause overflow
        // In Java, this wraps around to negative
        long expectedOverflow = (long) currentScore + 1000;
        int actualOverflow = currentScore + 1000; // This will overflow

        assertTrue(actualOverflow < 0, "Score should overflow to negative when exceeding Integer.MAX_VALUE");
        assertEquals((int) expectedOverflow, actualOverflow);
    }

    @Test
    void testScoreOverflow_NearMaxValue() {
        // Test score near maximum value
        int nearMax = Integer.MAX_VALUE - 1000;
        gameManager.setScore(nearMax);
        assertEquals(nearMax, gameManager.getScore());

        // Verify it's still a valid positive score
        assertTrue(gameManager.getScore() > 0);
    }

    @Test
    void testNegativeScore_DirectAssignment() {
        // Test setting a negative score directly
        gameManager.setScore(-100);
        assertEquals(-100, gameManager.getScore());
    }

    @Test
    void testNegativeScore_Zero() {
        // Test zero score (edge case between positive and negative)
        gameManager.setScore(0);
        assertEquals(0, gameManager.getScore());
    }

    @Test
    void testNegativeScore_MinIntValue() {
        // Test with minimum integer value
        gameManager.setScore(Integer.MIN_VALUE);
        assertEquals(Integer.MIN_VALUE, gameManager.getScore());
    }

    @Test
    void testNegativeScore_Underflow() {
        // Test underflow scenario
        gameManager.setScore(Integer.MIN_VALUE);
        int currentScore = gameManager.getScore();

        // Attempting to subtract more would cause underflow
        // In Java, this wraps around to positive
        long expectedUnderflow = (long) currentScore - 1000;
        int actualUnderflow = currentScore - 1000; // This will underflow

        assertTrue(actualUnderflow > 0, "Score should underflow to positive when going below Integer.MIN_VALUE");
        assertEquals((int) expectedUnderflow, actualUnderflow);
    }

    @Test
    void testScoreTransitions_PositiveToNegative() {
        // Test transition from positive to negative score
        gameManager.setScore(500);
        assertEquals(500, gameManager.getScore());

        gameManager.setScore(-500);
        assertEquals(-500, gameManager.getScore());
        assertTrue(gameManager.getScore() < 0);
    }

    @Test
    void testScoreTransitions_NegativeToPositive() {
        // Test transition from negative to positive score
        gameManager.setScore(-300);
        assertEquals(-300, gameManager.getScore());

        gameManager.setScore(300);
        assertEquals(300, gameManager.getScore());
        assertTrue(gameManager.getScore() > 0);
    }

    @Test
    void testScoreBoundaryValues() {
        // Test various boundary values
        int[] boundaryValues = {
                -1000000,
                -1,
                0,
                1,
                1000000,
                Integer.MAX_VALUE / 2,
                Integer.MIN_VALUE / 2
        };

        for (int value : boundaryValues) {
            gameManager.setScore(value);
            assertEquals(value, gameManager.getScore(),
                    "Score should correctly handle boundary value: " + value);
        }
    }

    @Test
    void testScoreValidation_RealisticGameplay() {
        // Simulate realistic gameplay scenario
        gameManager.setScore(0);

        // Add points
        for (int i = 0; i < 100; i++) {
            gameManager.setScore(gameManager.getScore() + 100);
        }

        assertEquals(10000, gameManager.getScore());

        // Verify score is positive
        assertTrue(gameManager.getScore() >= 0,
                "Score in normal gameplay should remain positive");
    }
}