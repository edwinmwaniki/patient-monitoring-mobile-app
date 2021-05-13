package com.edwin.hbc;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.PersistableBundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.stepstone.stepper.StepperLayout;
import com.stepstone.stepper.VerificationError;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity implements StepperLayout.StepperListener, DataManager {

    private StepperLayout mStepperLayout;
    private MyStepperAdapter stepperAdapter;
    private MySpecialStepperAdapter specialStepperAdapter;
    String phone = null;
    int patientID;
    int patientApproved;

    private MyDBHelper myDBHelper;
    private SQLiteDatabase hbcDB;

    private static final String CURRENT_STEP = "step";
    private static final String DATA = "data";

    HashMap<String, String> data = null;
    HashMap<String, String> formData = new HashMap<>();

    LinearLayout progress;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        getSupportActionBar().hide();

        if (SharedPreferenceManager.getInstance(this).isLoggedIn()) {
            finish();
            Intent intent = new Intent(this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        }

        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            phone = bundle.getString("phone");
            patientID = bundle.getInt("patient_id");
            patientApproved = bundle.getInt("patient_approval");
        }

        int startPosition = 0;

        if (savedInstanceState != null) {
            savedInstanceState.getInt(CURRENT_STEP);
        } else if (patientApproved == 1) {
            //startPosition = 1;
        }

        data = savedInstanceState != null ? (HashMap<String, String>) savedInstanceState.getSerializable(DATA) : null;

        mStepperLayout = (StepperLayout) findViewById(R.id.stepperLayout);

        if (patientApproved == 0) {
            stepperAdapter = new MyStepperAdapter(getSupportFragmentManager(), this);
            mStepperLayout.setAdapter(stepperAdapter, startPosition);
        } else if (patientApproved == 1) {
            specialStepperAdapter = new MySpecialStepperAdapter(getSupportFragmentManager(), this);
            mStepperLayout.setAdapter(specialStepperAdapter, startPosition);
        }

        mStepperLayout.setListener(this);

        progress = findViewById(R.id.progress_container);
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState, @NonNull PersistableBundle outPersistentState) {
        outState.putInt(CURRENT_STEP, mStepperLayout.getCurrentStepPosition());
        outState.putSerializable(DATA, data);
        super.onSaveInstanceState(outState, outPersistentState);
    }

    @Override
    public void onBackPressed() {
        int currentStepPosition = mStepperLayout.getCurrentStepPosition();

        if (currentStepPosition > 0) {
            mStepperLayout.onBackClicked();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public void onCompleted(View completeButton) {
        startLoader();
        post_patient_data();

        //save flight info to DB
        ContentValues contentValues = new ContentValues();

        contentValues.put("flight_number", formData.get("flight_number"));
        contentValues.put("seat_number", formData.get("seat_number"));
        contentValues.put("airline", formData.get("airline"));

        Date date = Calendar.getInstance().getTime();
        contentValues.put("date_created", date.getTime());

        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date dateOfArrival;
        try {
            dateOfArrival = dateFormat.parse(formData.get("arrival_date") + "T00:00:00Z");
            contentValues.put("arrival_date", dateOfArrival.getTime());
        } catch (ParseException e) {
            e.printStackTrace();
        }

        save_flight_to_db(contentValues);
    }

    @Override
    public void onError(VerificationError verificationError) {

    }

    @Override
    public void onStepSelected(int newStepPosition) {
        if (phone != null && patientApproved == 0) {
            StatusFragment fragment = (StatusFragment) stepperAdapter.findStep(0);
            fragment.pass_data(phone, patientID, patientApproved);
        }
    }

    @Override
    public void onReturn() {

    }

    @Override
    public void saveData(HashMap<String, String> data) {
        this.data = data;
        formData.putAll(data);
        Log.d("formData", String.valueOf(formData));
    }

    @Override
    public HashMap<String, String> getData() {
        return data;
    }

    private void post_patient_data() {
        String url = "https://86c1b02c528b.ngrok.io/api/patient";

        if (patientID > 0) {
            url += "/" + patientID;
        }

        JSONObject patientData = new JSONObject(formData);

        final Intent intent = new Intent(getApplicationContext(), MainActivity.class);


        StringRequest request = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                stopLoader();

                Log.d("response__", String.valueOf(response));
                Toast.makeText(getApplicationContext(), "Registration successful.", Toast.LENGTH_SHORT).show();

                try {
                    JSONArray jsonArray = new JSONArray(response);

                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonobject = null;

                        try {
                            jsonobject = jsonArray.getJSONObject(i);

                            Patient patient = new Patient(jsonobject.getInt("patient_id"), jsonobject.getString("patient_f_name"),
                                    jsonobject.getString("patient_l_name"), jsonobject.getString("patient_email"),
                                    jsonobject.getString("patient_phone_code"), jsonobject.getString("patient_phone_num"),
                                    jsonobject.getString("patient_dob"), null,
                                    jsonobject.getString("patient_current_status"), jsonobject.getInt("patient_hcw_approved"),
                                    PrescriptionsFragment.sqlDate_to_Long(jsonobject.getString("patient_date_registered")),
                                    null, null, jsonobject.getInt("patient_pending"));

                            SharedPreferenceManager.getInstance(getApplicationContext()).userLogin(patient);

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                    }

                    finish();
                    Intent homeIntent = new Intent(getApplicationContext(), HomeActivity.class);
                    homeIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(homeIntent);

                } catch (JSONException e) {
                    e.printStackTrace();
                }


            }


        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                stopLoader();
                String errMsg = "Unknown error.";

                NetworkResponse response = error.networkResponse;

                Log.d("errorObj", String.valueOf(error));

                if (response != null) {
                    int statusCode = response.statusCode;

                    switch (statusCode) {
                        case 404:
                            Toast.makeText(getApplicationContext(), "Server not found", Toast.LENGTH_SHORT).show();
                            break;
                        default:
                            Toast.makeText(getApplicationContext(), "Unknown error", Toast.LENGTH_SHORT).show();
                            break;
                    }
                } else {
                    Toast.makeText(getApplicationContext(), "Unknown error", Toast.LENGTH_SHORT).show();
                }

                startActivity(intent);
            }
        }) {

            /**
             * Passing some request headers
             */
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<String, String>();
                //headers.put("Content-Type", "application/json");
                headers.put("Accept", "application/json");
                return headers;
            }

            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                return formData;
            }
        };

        MySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    private void save_flight_to_db(ContentValues contentValues) {
        if (myDBHelper == null) {
            myDBHelper = new MyDBHelper(this);
        }

        if (hbcDB == null) {
            hbcDB = myDBHelper.getWritableDatabase();
        }

        hbcDB.insert(MyDBHelper.FLIGHTS_TABLE_NAME, null, contentValues);
    }

    private void startLoader() {
        progress.setVisibility(View.VISIBLE);
    }

    private void stopLoader() {
        progress.setVisibility(View.GONE);
    }
}