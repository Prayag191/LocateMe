package com.example.emergencylocation;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.telephony.SmsManager;
import android.view.KeyEvent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_PERMISSIONS = 101;
    private static final int PICK_CONTACT = 1;

    private EditText phoneInput;
    private Button sendButton, contactButton, addEmergencyButton;
    private LinearLayout historySection;

    private FusedLocationProviderClient fusedLocationClient;
    private SharedPreferences prefs;
    private static final String EMERGENCY_PREF = "emergency_contact";

    private boolean volumeUpPressed = false;
    private boolean volumeDownPressed = false;

    public static void _init_$lambda$5(SOSAccessibilityService sosAccessibilityService) {
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        phoneInput = findViewById(R.id.et_phone);
        sendButton = findViewById(R.id.btn_send);
        contactButton = findViewById(R.id.btn_contact);
        addEmergencyButton = findViewById(R.id.btn_add_emergency);
        historySection = findViewById(R.id.historySection);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        prefs = getSharedPreferences("LocateMePrefs", MODE_PRIVATE);

        ActivityCompat.requestPermissions(this, new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.SEND_SMS,
                Manifest.permission.READ_CONTACTS
        }, REQUEST_PERMISSIONS);

        sendButton.setOnClickListener(v -> {
            if (!checkPermissions()) {
                Toast.makeText(MainActivity.this, "Permissions not granted!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED || ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                // TODO: Consider calling
                //    ActivityCompat#requestPermissions
                // here to request the missing permissions, and then overriding
                //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                //                                          int[] grantResults)
                // to handle the case where the user grants the permission. See the documentation
                // for ActivityCompat#requestPermissions for more details.
                return;
            }
            getLocationAndSendSMS(phoneInput.getText().toString().trim(), false);
        });

        contactButton.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI);
            startActivityForResult(intent, PICK_CONTACT);
        });

        addEmergencyButton.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
            builder.setTitle("Add Emergency Contact");

            final EditText input = new EditText(MainActivity.this);
            input.setHint("Enter mobile number");
            builder.setView(input);

            builder.setPositiveButton("Save", (dialog, which) -> {
                String number = input.getText().toString().trim();
                if (!number.isEmpty()) {
                    prefs.edit().putString(EMERGENCY_PREF, number).apply();
                    Toast.makeText(MainActivity.this, "Emergency contact saved!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this, "Invalid number!", Toast.LENGTH_SHORT).show();
                }
            });
            builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
            builder.show();
        });

        historySection.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LocationHistoryActivity.class);
            startActivity(intent);
        });
    }

    private boolean checkPermissions() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED;
    }

    @RequiresPermission(allOf = {Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION})
    private void getLocationAndSendSMS(String numbersInput, boolean isEmergency) {
        if (numbersInput.isEmpty()) {
            Toast.makeText(this, "Please enter at least one phone number", Toast.LENGTH_SHORT).show();
            return;
        }

        LocationRequest request = LocationRequest.create();
        request.setPriority(Priority.PRIORITY_HIGH_ACCURACY);
        request.setInterval(5000);
        request.setNumUpdates(1);

        fusedLocationClient.requestLocationUpdates(request, new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                Location location = locationResult.getLastLocation();
                if (location != null) {
                    String url = "http://maps.google.com/?q=" + location.getLatitude() + "," + location.getLongitude();
                    String message = "My location: " + url;
                    sendToAllContacts(numbersInput, message, isEmergency);
                } else {
                    Toast.makeText(MainActivity.this, "Unable to get location.", Toast.LENGTH_LONG).show();
                }
            }
        }, getMainLooper());
    }

    private void sendToAllContacts(String numbersInput, String message, boolean isEmergency) {
        String[] numbers = numbersInput.split(",");
        SmsManager smsManager = SmsManager.getDefault();

        for (String number : numbers) {
            String phone = number.trim();
            if (!phone.isEmpty()) {
                try {
                    smsManager.sendTextMessage(phone, null, message, null, null);
                    saveHistory(phone, isEmergency);
                } catch (Exception e) {
                    Toast.makeText(this, "Failed to send to: " + phone, Toast.LENGTH_SHORT).show();
                    e.printStackTrace();
                }
            }
        }
        Toast.makeText(this, "Location sent!", Toast.LENGTH_LONG).show();
    }

    private void saveHistory(String phone, boolean isEmergency) {
        String timestamp = new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault()).format(new Date());
        String entry = phone + " - " + timestamp;

        String key = isEmergency ? "emergency_history" : "location_history";
        String old = prefs.getString(key, "");
        String updated = entry + "|" + old;
        prefs.edit().putString(key, updated).apply();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
            volumeUpPressed = true;
        }
        if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            volumeDownPressed = true;
        }

        if (volumeUpPressed && volumeDownPressed) {
            triggerSOS();
            volumeUpPressed = false;
            volumeDownPressed = false;
        }

        return super.onKeyDown(keyCode, event);
    }

    private void triggerSOS() {
        String emergencyNumber = prefs.getString(EMERGENCY_PREF, "");
        if (emergencyNumber.isEmpty()) {
            Toast.makeText(this, "No emergency contact saved!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!checkPermissions()) {
            ActivityCompat.requestPermissions(this, new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.SEND_SMS
            }, REQUEST_PERMISSIONS);
            return;
        }

        getLocationAndSendSMS(emergencyNumber, true);
        Toast.makeText(this, "SOS sent to emergency contact!", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_CONTACT && resultCode == RESULT_OK) {
            Uri contactUri = data.getData();
            String[] projection = {ContactsContract.CommonDataKinds.Phone.NUMBER};

            Cursor cursor = getContentResolver().query(contactUri, projection, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER);
                String number = cursor.getString(index);
                String current = phoneInput.getText().toString();
                if (!current.isEmpty()) {
                    phoneInput.setText(current + ", " + number);
                } else {
                    phoneInput.setText(number);
                }
                cursor.close();
            }
        }
    }
}
