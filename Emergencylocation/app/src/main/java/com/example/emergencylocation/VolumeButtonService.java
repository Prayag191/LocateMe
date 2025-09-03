package com.example.emergencylocation;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.os.Build;
import android.view.KeyEvent;

import androidx.annotation.RequiresApi;

import com.example.emergencylocation.LocationSenderService;

public abstract class VolumeButtonService extends AccessibilityService {

    private boolean volumeUpPressed = false;
    private boolean volumeDownPressed = false;

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected boolean onKeyEvent(KeyEvent event) {
        if (event.getKeyCode() == KeyEvent.KEYCODE_VOLUME_UP) {
            if (event.getAction() == KeyEvent.ACTION_DOWN) {
                volumeUpPressed = true;
            } else if (event.getAction() == KeyEvent.ACTION_UP) {
                volumeUpPressed = false;
            }
        } else if (event.getKeyCode() == KeyEvent.KEYCODE_VOLUME_DOWN) {
            if (event.getAction() == KeyEvent.ACTION_DOWN) {
                volumeDownPressed = true;
            } else if (event.getAction() == KeyEvent.ACTION_UP) {
                volumeDownPressed = false;
            }
        }

        if (volumeUpPressed && volumeDownPressed) {
            sendLocation();
        }

        return super.onKeyEvent(event);
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void sendLocation() {
        // Call your location sending logic here
        Intent serviceIntent = new Intent(this, LocationSenderService.class);
        startForegroundService(serviceIntent);
    }

    @Override
    public void onInterrupt() {
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
    }
}
