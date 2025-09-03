package com.example.emergencylocation;

import android.accessibilityservice.AccessibilityService;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;

public class SOSAccessibilityService extends AccessibilityService {

    private boolean volumeUpPressed = false;
    private boolean volumeDownPressed = false;

    @Override
    protected boolean onKeyEvent(KeyEvent event) {
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            if (event.getKeyCode() == KeyEvent.KEYCODE_VOLUME_UP) {
                volumeUpPressed = true;
            }
            if (event.getKeyCode() == KeyEvent.KEYCODE_VOLUME_DOWN) {
                volumeDownPressed = true;
            }

            if (volumeUpPressed && volumeDownPressed) {
                MainActivity._init_$lambda$5(this);
                volumeUpPressed = false;
                volumeDownPressed = false;
            }
        }
        return super.onKeyEvent(event);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {

    }

    @Override
    public void onInterrupt() {
        // No-op
    }
}
