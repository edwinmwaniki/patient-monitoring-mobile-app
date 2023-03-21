package com.edwin.hbc;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.NavigationUI;

import com.amirarcane.lockscreen.activity.EnterPinActivity;
import com.android.volley.AuthFailureError;
import com.android.volley.NetworkError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.iid.FirebaseInstanceId;
import com.google.firebase.iid.InstanceIdResult;

import java.util.HashMap;
import java.util.Map;

public class HomeActivity extends AppCompatActivity {
    private ActionBarDrawerToggle myDToggle;
    private NavigationView myNav;
    DrawerLayout myDl;
    private Patient myPatient;
    private NavController navController;
    Toolbar myToolbar;

    private boolean mToolBarNavigationListenerIsRegistered = false;

    private static final int REQUEST_CODE = 8765;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);


        myToolbar = findViewById(R.id.my_toolbar);
        setSupportActionBar(myToolbar);
        //getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        ActionBar actionbar = getSupportActionBar();
        //actionbar.setHomeAsUpIndicator(R.drawable.ic_action_menu_white);
        actionbar.setDisplayHomeAsUpEnabled(true);


        if (!SharedPreferenceManager.getInstance(getApplicationContext()).isLoggedIn()) {
            finish();
            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            return;
        }

        /*Intent intent = new Intent(this, EnterPinActivity.class);
        startActivity(intent);*/

        myPatient = SharedPreferenceManager.getInstance(getApplicationContext()).getPatient();

        myDl = findViewById(R.id.my_drawer_layout);
        navController = Navigation.findNavController(this, R.id.nav_host_fragment);
        myNav = findViewById(R.id.my_nav_view);


        setupDrawer();

        /*FirebaseInstallations.getInstance().getToken(false).addOnCompleteListener(new OnCompleteListener<InstallationTokenResult>() {
            @Override
            public void onComplete(@NonNull Task<InstallationTokenResult> task) {
                if(!task.isSuccessful()){
                    return;
                }
                // Get new Instance ID token
                String token = task.getResult().getToken();

                Log.d("_token", token);

                SharedPreferenceManager.getInstance(getApplicationContext()).updateFCMtoken(token);

                post_token(token);

            }
        });*/


        FirebaseInstanceId.getInstance().getInstanceId().addOnSuccessListener(this, new OnSuccessListener<InstanceIdResult>() {
            @Override
            public void onSuccess(InstanceIdResult instanceIdResult) {
                String newToken = instanceIdResult.getToken();
                Log.e("newToken", newToken);
                SharedPreferenceManager.getInstance(getApplicationContext()).updateFCMtoken(newToken);

                post_token(newToken);
            }
        });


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
        //myDToggle = new ActionBarDrawerToggle(this, myDl, R.string.open, R.string.close);
        myDToggle = new ActionBarDrawerToggle(this, myDl, myToolbar, R.string.open, R.string.close);
        myDl.addDrawerListener(myDToggle);
        myDToggle.syncState();

        // Set up the Action Bar with NavController
        NavigationUI.setupActionBarWithNavController(this, navController, myDl);

        NavigationUI.setupWithNavController(myNav, navController);

        myNav.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                if (item.getItemId() == R.id.logout) {
                    /*SharedPreferenceManager.getInstance(getApplicationContext()).logout();

                    Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    finish();
                    startActivity(intent);*/

                    Intent intent = new Intent(getApplicationContext(), LockScreenActivity.class);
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

    private void enableViews(boolean enable) {

        // To keep states of ActionBar and ActionBarDrawerToggle synchronized,
        // when you enable on one, you disable on the other.
        // And as you may notice, the order for this operation is disable first, then enable - VERY VERY IMPORTANT.
        if (enable) {
            //You may not want to open the drawer on swipe from the left in this case
            myDl.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
            // Remove hamburger
            myDToggle.setDrawerIndicatorEnabled(false);
            // Show back button
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            // when DrawerToggle is disabled i.e. setDrawerIndicatorEnabled(false), navigation icon
            // clicks are disabled i.e. the UP button will not work.
            // We need to add a listener, as in below, so DrawerToggle will forward
            // click events to this listener.
            if (!mToolBarNavigationListenerIsRegistered) {
                myDToggle.setToolbarNavigationClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        // Doesn't have to be onBackPressed
                        onBackPressed();
                    }
                });

                mToolBarNavigationListenerIsRegistered = true;
            }

        } else {
            //You must regain the power of swipe for the drawer.
            myDl.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);

            // Remove back button
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
            // Show hamburger
            myDToggle.setDrawerIndicatorEnabled(true);
            // Remove the/any drawer toggle listener
            myDToggle.setToolbarNavigationClickListener(null);
            mToolBarNavigationListenerIsRegistered = false;
        }

        // So, one may think "Hmm why not simplify to:
        // .....
        // getSupportActionBar().setDisplayHomeAsUpEnabled(enable);
        // mDrawer.setDrawerIndicatorEnabled(!enable);
        // ......
        // To re-iterate, the order in which you enable and disable views IS important #dontSimplify.
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        switch (item.getItemId()) {
            case R.id.home:
                enableViews(mToolBarNavigationListenerIsRegistered);
                break;
            default:
                break;
        }




        /*if (myDToggle.onOptionsItemSelected(item)) {
            return super.onOptionsItemSelected(item);

        }*/


        return super.onOptionsItemSelected(item);
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        switch (requestCode) {
            /*case REQUEST_CODE:
                if (resultCode == EnterPinActivity.RESULT_BACK_PRESSED) {
                    Toast.makeText(HomeActivity.this, "back pressed", Toast.LENGTH_LONG).show();
                }
                break;*/
        }
    }


    private void post_token(String token) {
        final HashMap<String, String> mytoken = new HashMap<>();

        Patient patient = SharedPreferenceManager.getInstance(getApplicationContext()).getPatient();

        int patient_id = patient.getPatient_id();


        mytoken.put("fcmtoken", token);

        String url = "https://easycareapp.000webhostapp.com/api/fcm";

        url += "/" + patient_id;

        StringRequest request = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {

                Log.d("response__", String.valueOf(response));
                //Toast.makeText(HomeActivity.this, "Token posted successfully.", Toast.LENGTH_SHORT).show();

            }


        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                String errMsg = "Unknown error.";

                if (error instanceof NetworkError) {

                } else {
                    NetworkResponse response = error.networkResponse;

                    Log.d("errorObj", String.valueOf(error));

                    if (response != null) {
                        int statusCode = response.statusCode;

                        switch (statusCode) {
                            case 404:
                                //Toast.makeText(HomeActivity.this, "Not found", Toast.LENGTH_SHORT).show();
                                break;
                            default:
                                //Toast.makeText(HomeActivity.this, "Unknown error", Toast.LENGTH_SHORT).show();
                                break;
                        }
                    } else {
                        //Toast.makeText(HomeActivity.this, "Unknown error", Toast.LENGTH_SHORT).show();
                    }
                }


            }
        }) {

            /**
             * Passing some request headers
             */
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<String, String>();
                //headers.put("Content-Type", "application/json");
                return headers;
            }

            @Override
            protected Map<String, String> getParams() {
                return mytoken;
            }
        };

        MySingleton.getInstance(this).addToRequestQueue(request);
    }
}