package com.nowtakemoney.financequicktools;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import android.view.MenuItem;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        // Default fragment
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, new EMIFragment())
                .commit();

        bottomNav.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                Fragment selected = null;

                int id = item.getItemId();

                if (id == R.id.nav_emi) selected = new EMIFragment();
                else if (id == R.id.nav_discount) selected = new DiscountFragment();
                else if (id == R.id.nav_gst) selected = new GSTFragment();
                else if (id == R.id.nav_split) selected = new SplitFragment();

                if (selected != null) {
                    getSupportFragmentManager()
                            .beginTransaction()
                            .replace(R.id.fragmentContainer, selected)
                            .commit();
                    return true;
                }
                return false;
            }
        });
    }
}
