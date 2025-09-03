package com.example.emergencylocation;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.Arrays;

public class LocationHistoryActivity extends AppCompatActivity {

    ListView listView;
    ArrayList<String> historyItems = new ArrayList<>();
    ArrayList<String> emergencyItems = new ArrayList<>();
    SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listView = findViewById(R.id.listView);
        TabLayout tabLayout = findViewById(R.id.tabLayout);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigation);

        prefs = getSharedPreferences("LocateMePrefs", MODE_PRIVATE);
        loadHistoryData();
        loadEmergencyData();

        listView.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, historyItems));

        tabLayout.addTab(tabLayout.newTab().setText("History"));
        tabLayout.addTab(tabLayout.newTab().setText("Emergency"));

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    listView.setAdapter(new ArrayAdapter<>(LocationHistoryActivity.this,
                            android.R.layout.simple_list_item_1, historyItems));
                } else {
                    listView.setAdapter(new ArrayAdapter<>(LocationHistoryActivity.this,
                            android.R.layout.simple_list_item_1, emergencyItems));
                }
            }

            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_home) {
                finish();
                return true;
            }
            if (item.getItemId() == R.id.nav_history) {
                Toast.makeText(LocationHistoryActivity.this, "Already on History", Toast.LENGTH_SHORT).show();
                return true;
            }
            return false;
        });
    }

    private void loadHistoryData() {
        String savedHistory = prefs.getString("location_history", "");
        if (!savedHistory.isEmpty()) {
            historyItems = new ArrayList<>(Arrays.asList(savedHistory.split("\\|")));
        } else {
            historyItems.add("No location history found.");
        }
    }

    private void loadEmergencyData() {
        String savedEmergency = prefs.getString("emergency_history", "");
        if (!savedEmergency.isEmpty()) {
            emergencyItems = new ArrayList<>(Arrays.asList(savedEmergency.split("\\|")));
        } else {
            emergencyItems.add("No emergency history found.");
        }
    }
}
