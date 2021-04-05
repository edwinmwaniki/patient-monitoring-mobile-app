package com.example.hbc;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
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
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.stepstone.stepper.StepperLayout;
import com.stepstone.stepper.VerificationError;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity implements StepperLayout.StepperListener, DataManager {

    private StepperLayout mStepperLayout;
    private MyStepperAdapter stepperAdapter;
    String phone = null;
    int patientID;
    int patientApproved;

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
            startPosition = 1;
        }

        data = savedInstanceState != null ? (HashMap<String, String>) savedInstanceState.getSerializable(DATA) : null;

        mStepperLayout = (StepperLayout) findViewById(R.id.stepperLayout);
        stepperAdapter = new MyStepperAdapter(getSupportFragmentManager(), this);
        mStepperLayout.setAdapter(stepperAdapter, startPosition);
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
        Log.d("complete", "complete!");
        startLoader();
        post_patient_data();
    }

    @Override
    public void onError(VerificationError verificationError) {

    }

    @Override
    public void onStepSelected(int newStepPosition) {
        if (phone != null) {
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
        String url = "https://6219bf775343.ngrok.io/api/patient";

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
                                    jsonobject.getString("patient_current_status"), jsonobject.getInt("patient_hcw_approved"));

                            SharedPreferenceManager.getInstance(getApplicationContext()).userLogin(patient);

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                    }

                    finish();
                    startActivity(new Intent(getApplicationContext(), HomeActivity.class));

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
                            Toast.makeText(getApplicationContext(), "Not found", Toast.LENGTH_SHORT).show();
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

    private void startLoader() {
        progress.setVisibility(View.VISIBLE);
    }

    private void stopLoader() {
        progress.setVisibility(View.GONE);
    }
}