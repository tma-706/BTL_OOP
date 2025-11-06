package org.arkanoid.arkanoid.myProject.System;

import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InputHandlerTest {
    
    private InputHandler inputHandler;
    
    @BeforeEach
    void setUp() {
        inputHandler = new InputHandler();
    }

    @Test
    void keyPressed() {
        // Initially no keys should be pressed
        assertFalse(inputHandler.isAnyKeyPressed());
        
        // Press a key
        inputHandler.KeyPressed(KeyCode.SPACE);
        
        // Verify the key is pressed
        assertTrue(inputHandler.isPressed(KeyCode.SPACE));
        assertTrue(inputHandler.isAnyKeyPressed());
        assertEquals(KeyCode.SPACE, inputHandler.getLastPressedKey());
    }

    @Test
    void keyPressed_multipleKeys() {
        // Press multiple keys
        inputHandler.KeyPressed(KeyCode.LEFT);
        inputHandler.KeyPressed(KeyCode.RIGHT);
        inputHandler.KeyPressed(KeyCode.SPACE);
        
        // Verify all keys are pressed
        assertTrue(inputHandler.isPressed(KeyCode.LEFT));
        assertTrue(inputHandler.isPressed(KeyCode.RIGHT));
        assertTrue(inputHandler.isPressed(KeyCode.SPACE));
        assertTrue(inputHandler.isAnyKeyPressed());
        
        // Last pressed key should be SPACE
        assertEquals(KeyCode.SPACE, inputHandler.getLastPressedKey());
    }
    
    @Test
    void keyPressed_sameKeyMultipleTimes() {
        // Press the same key multiple times
        inputHandler.KeyPressed(KeyCode.A);
        inputHandler.KeyPressed(KeyCode.A);
        inputHandler.KeyPressed(KeyCode.A);
        
        // Should still be registered as pressed only once
        assertTrue(inputHandler.isPressed(KeyCode.A));
        assertEquals(KeyCode.A, inputHandler.getLastPressedKey());
    }
    
    @Test
    void isPressed_unpressedKey() {
        // Check a key that was never pressed
        assertFalse(inputHandler.isPressed(KeyCode.ESCAPE));
    }
    
    @Test
    void getLastPressedKey_noKeysPressed() {
        // When no keys are pressed, should return null
        assertNull(inputHandler.getLastPressedKey());
    }

    @Test
    void keyReleased() {
        // Press and then release a key
        inputHandler.KeyPressed(KeyCode.ENTER);
        assertTrue(inputHandler.isPressed(KeyCode.ENTER));
        
        inputHandler.KeyReleased(KeyCode.ENTER);
        assertFalse(inputHandler.isPressed(KeyCode.ENTER));
        assertFalse(inputHandler.isAnyKeyPressed());
    }
    
    @Test
    void keyReleased_multipleKeys() {
        // Press multiple keys
        inputHandler.KeyPressed(KeyCode.W);
        inputHandler.KeyPressed(KeyCode.A);
        inputHandler.KeyPressed(KeyCode.S);
        
        // Release one key
        inputHandler.KeyReleased(KeyCode.A);
        
        // Check remaining keys are still pressed
        assertTrue(inputHandler.isPressed(KeyCode.W));
        assertFalse(inputHandler.isPressed(KeyCode.A));
        assertTrue(inputHandler.isPressed(KeyCode.S));
        assertTrue(inputHandler.isAnyKeyPressed());
    }
    
    @Test
    void clearPressedKeys() {
        // Press multiple keys
        inputHandler.KeyPressed(KeyCode.UP);
        inputHandler.KeyPressed(KeyCode.DOWN);
        inputHandler.KeyPressed(KeyCode.LEFT);
        
        assertTrue(inputHandler.isAnyKeyPressed());
        
        // Clear all pressed keys
        inputHandler.clearPressedKeys();
        
        // Verify all keys are cleared
        assertFalse(inputHandler.isPressed(KeyCode.UP));
        assertFalse(inputHandler.isPressed(KeyCode.DOWN));
        assertFalse(inputHandler.isPressed(KeyCode.LEFT));
        assertFalse(inputHandler.isAnyKeyPressed());
    }
    
    @Test
    void lastPressedKey_afterClear() {
        // Press keys and clear
        inputHandler.KeyPressed(KeyCode.X);
        inputHandler.clearPressedKeys();
        
        // Last pressed key should still be available even after clear
        assertEquals(KeyCode.X, inputHandler.getLastPressedKey());
    }
}