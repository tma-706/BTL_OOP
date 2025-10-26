package org.arkanoid.arkanoid.myProject.System;

 abstract public class StatesManager {
     abstract public void update();
     abstract public void drawAll();
     //TODO: add dispose method
     abstract public void dispose();
     abstract public void init();
     abstract public void handleInput();
 }
