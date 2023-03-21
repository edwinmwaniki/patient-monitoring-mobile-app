package com.edwin.hbc;

import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.chaos.view.PinView;

import java.util.HashMap;
import java.util.Map;

public class ResetVerificationActivity extends AppCompatActivity {

    private PinView editTextPin;
    private TextView emailText;

    private LinearLayout progress;


    private Patient mPatient;
    private int patient_id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_verification);

        mPatient = SharedPreferenceManager.getInstance(getApplicationContext()).getPatient();

        editTextPin = findViewById(R.id.verification_code_text);
        emailText = findViewById(R.id.email_text);
        progress = findViewById(R.id.progress_container);

        emailText.setText(mPatient.getPatient_email());

        editTextPin.requestFocus();
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.showSoftInput(editTextPin, InputMethodManager.SHOW_IMPLICIT);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);

        editTextPin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editTextPin.requestFocus();
                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.showSoftInput(editTextPin, InputMethodManager.SHOW_IMPLICIT);
                getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
            }
        });

        editTextPin.addTextChangedListener(textWatcher);

    }

    private TextWatcher textWatcher = new TextWatcher() {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {

        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {

        }

        @Override
        public void afterTextChanged(Editable s) {
            if (s.length() == 4) {
                verify_code(s.toString());
            }
        }
    };

    private void verify_code(String code) {

        String url = "https://easycareapp.000webhostapp.com/api/verify_reset_pin/" + code + "/" + mPatient.getPatient_id();

        StringRequest request = new StringRequest(Request.Method.GET, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                //stopLoader();
                Toast.makeText(ResetVerificationActivity.this, "Code verified successfully", Toast.LENGTH_SHORT).show();

                finish();
                Intent intent = new Intent(getApplicationContext(), LockScreenActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                intent.putExtra("reset", true);
                startActivity(intent);

            }


        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                stopLoader();

                String errMsg = "Unknown error.";

                if (error instanceof NetworkError) {
                    Toast.makeText(ResetVerificationActivity.this, "No internet connection. Will retry once a connection is established.", Toast.LENGTH_LONG).show();

                } else {
                    NetworkResponse response = error.networkResponse;

                    if (response != null) {
                        int statusCode = response.statusCode;

                        switch (statusCode) {
                            case 404:
                                Toast.makeText(ResetVerificationActivity.this, "Not found", Toast.LENGTH_SHORT).show();
                                break;
                            default:
                                Toast.makeText(ResetVerificationActivity.this, "Unknown error", Toast.LENGTH_SHORT).show();
                                break;
                        }
                    } else {
                        Toast.makeText(ResetVerificationActivity.this, "Unknown error", Toast.LENGTH_SHORT).show();
                    }
                }

            }
        }) {

            /**
             * Passing some request headers
             */
            @Override
            public Map<String, String> getHeaders() {
                HashMap<String, String> headers = new HashMap<>();
                return headers;
            }


        };

        request.setRetryPolicy(new DefaultRetryPolicy(
                0,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        MySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
        startLoader();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        editTextPin.removeTextChangedListener(textWatcher);
    }

    private void startLoader() {
        progress.setVisibility(View.VISIBLE);
        editTextPin.setEnabled(false);
        minimise_keyboard(ResetVerificationActivity.this);
    }

    private void stopLoader() {
        progress.setVisibility(View.GONE);
        editTextPin.setEnabled(true);
    }

    public void minimise_keyboard(Activity activity) {
        InputMethodManager inputManager = (InputMethodManager) activity
                .getSystemService(Context.INPUT_METHOD_SERVICE);

        // check if no view has focus:
        View currentFocusedView = activity.getCurrentFocus();
        if (currentFocusedView != null) {
            inputManager.hideSoftInputFromWindow(currentFocusedView.getWindowToken(), InputMethodManager.HIDE_NOT_ALWAYS);
        }
    }
}