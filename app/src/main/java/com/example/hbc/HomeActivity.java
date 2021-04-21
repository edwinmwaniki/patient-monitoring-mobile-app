package com.example.hbc;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.Navigation;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.navigation.NavigationView;

public class HomeActivity extends AppCompatActivity {
    private ActionBarDrawerToggle myDToggle;
    private NavigationView myNav;
    DrawerLayout myDl;
    private Patient myPatient;
    private NavController navController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        if (!SharedPreferenceManager.getInstance(getApplicationContext()).isLoggedIn()) {
            finish();
            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            return;
        }

        myPatient = SharedPreferenceManager.getInstance(getApplicationContext()).getPatient();

        myDl = findViewById(R.id.my_drawer_layout);
        navController = Navigation.findNavController(this, R.id.nav_host_fragment);
        myNav = findViewById(R.id.my_nav_view);

        setupDrawer();


    }

    protected void onCreateDrawer() {

        myDToggle = new ActionBarDrawerToggle(this, myDl, R.string.open, R.string.close);
        myDl.addDrawerListener(myDToggle);
        myDToggle.syncState();

        myNav = findViewById(R.id.my_nav_view);

        myNav.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();

                myDl.closeDrawer(Gravity.LEFT);

                /*switch (id) {
                    case R.id.monitoring:
                        MonitoringFragment monitoringFragment = new MonitoringFragment();
                        getSupportFragmentManager()
                                .beginTransaction()
                                .replace(R.id.fragmentFrame, monitoringFragment)
                                .commit();
                        Navigation.findNavController(item).navigate(R.id.viewTransactionsAction);
                        return true;

                    case R.id.logout:
                        SharedPreferenceManager.getInstance(getApplicationContext()).logout();

                        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                        finish();
                        startActivity(intent);
                        return true;

                    default:
                        return true;
                }*/

                return true;

            }
        });
    }

    private void setupDrawer() {
        myDToggle = new ActionBarDrawerToggle(this, myDl, R.string.open, R.string.close);
        myDl.addDrawerListener(myDToggle);
        myDToggle.syncState();

        // Set up the Action Bar with NavController
        NavigationUI.setupActionBarWithNavController(this, navController, myDl);

        NavigationUI.setupWithNavController(myNav, navController);

        myNav.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                if (item.getItemId() == R.id.logout) {
                    SharedPreferenceManager.getInstance(getApplicationContext()).logout();

                    Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    finish();
                    startActivity(intent);
                    return true;
                }

                NavigationUI.onNavDestinationSelected(item, navController);
                myDl.closeDrawer(GravityCompat.START);
                return true;
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        if (myDToggle.onOptionsItemSelected(item)) {
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}