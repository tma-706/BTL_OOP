package org.arkanoid.arkanoid.myProject.System;

import javafx.scene.Scene;
import javafx.scene.input.KeyCode;

import java.util.HashSet;

public class InputHandler {
    private static InputHandler instance = null;
    Scene scene;
    HashSet<KeyCode> pressedKeys = new HashSet<>();
    KeyCode lastPressedKey;
    private double mouseX;
    private double mouseY;
    private boolean mousePressed;
    private boolean mouseMoved;

    InputHandler() {
    }

    public static InputHandler getInstance() {
        if (instance == null) {
            instance = new InputHandler();
        }
        return instance;
    }

    public Scene getScene() {
        return scene;
    }

    public void setScene(Scene scene) {
        this.scene = scene;
        SceneInput();
    }

    public void SceneInput() {
        this.scene.setOnKeyPressed(e -> KeyPressed(e.getCode()));
        this.scene.setOnKeyReleased(e -> KeyReleased(e.getCode()));
        this.scene.setOnMouseClicked(e -> MouseButtonPressed(true, e.getX(), e.getY()));
        this.scene.setOnMouseMoved(e -> MouseMoved(true, e.getX(), e.getY()));
    }

    public void KeyPressed(KeyCode keyCode) {
        lastPressedKey = keyCode;
        pressedKeys.add(keyCode);
    }

    public void KeyReleased(KeyCode keyCode) {
        pressedKeys.remove(keyCode);
    }

    public boolean isPressed(KeyCode keyCode) {
        return pressedKeys.contains(keyCode);
    }

    public void clearPressedKeys() {
        pressedKeys.clear();
    }

    public boolean isAnyKeyPressed() {
        return !pressedKeys.isEmpty();
    }

    public KeyCode getLastPressedKey() {
        if (pressedKeys.isEmpty()) return null;
        return lastPressedKey;
    }

    public double getMouseX() {
        return mouseX;
    }

    public void setMouseX(double mouseX) {
        this.mouseX = mouseX;
    }

    public double getMouseY() {
        return mouseY;
    }

    public void setMouseY(double mouseY) {
        this.mouseY = mouseY;
    }

    public void MouseButtonPressed(boolean mousePressed, double mouseX, double mouseY) {
        if (!mousePressed) {
        }
        else {
            setMouseX(mouseX);
            setMouseY(mouseY);
            this.mousePressed = true;
        }
    }

    public void MouseMoved(boolean isMouseMoved, double mouseX, double mouseY) {
        if (!isMouseMoved) {
        }
        else {
            setMouseX(mouseX);
            setMouseY(mouseY);
            this.mouseMoved = true;
        }
    }

    public boolean isMousePressed() {
        boolean temp = this.mousePressed;
        this.mousePressed = false;
        return temp;
    }

    // Peek: xem có click không nhưng KHÔNG reset cờ (không "ăn" sự kiện)
    public boolean isMousePressedPeek() {
        return this.mousePressed;
    }


    public boolean isMouseMoved() {
        boolean temp = this.mouseMoved;
        this.mouseMoved = false;
        return temp;
    }
}
