package org.arkanoid.arkanoid.myProject.System.Controller.Level;

import java.util.prefs.Preferences;

public class LevelProgress {
    private static final String KEY_MAX_UNLOCKED = "max_unlocked";
    private static final String KEY_STARS_PREFIX = "stars_";
    private final Preferences pref = Preferences.userRoot().node("arkanoid_progress");

    public int getMaxUnlocked() {
        return Math.max(0, pref.getInt(KEY_MAX_UNLOCKED, 0));
    }

    public void setMaxUnlocked(int idx) {
        pref.putInt(KEY_MAX_UNLOCKED, Math.max(getMaxUnlocked(), idx));
    }

    public boolean isUnlocked(int idx) {
        return idx <= getMaxUnlocked();
    }

    public void setStars(int levelIdx, int stars) {
        pref.putInt(KEY_STARS_PREFIX + levelIdx, Math.max(0, Math.min(3, stars)));
    }

    public int getStars(int levelIdx) {
        return pref.getInt(KEY_STARS_PREFIX + levelIdx, 0);
    }

    // Gọi khi pass level: mở khóa level tiếp theo
    public void onLevelCleared(int levelIdx, int starsEarned) {
        setStars(levelIdx, Math.max(getStars(levelIdx), starsEarned));
        setMaxUnlocked(levelIdx + 1);
    }
}