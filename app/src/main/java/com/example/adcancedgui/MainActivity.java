package com.example.adcancedgui;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView nav = findViewById(R.id.bottomNav);

        // Start with tasks
        loadFragment(new TasksFragment());

        nav.setOnItemSelectedListener(item -> {
            Fragment f = null;
            int id = item.getItemId();
            if (id == R.id.nav_tasks) f = new TasksFragment();
            else if (id == R.id.nav_habits) f = new HabitsFragment();
            else if (id == R.id.nav_money) f = new MoneyFragment();
            if (f != null) loadFragment(f);
            return true;
        });
    }

    private void loadFragment(Fragment f) {
        getSupportFragmentManager()
            .beginTransaction()
            .replace(R.id.container, f)
            .commit();
    }
}
