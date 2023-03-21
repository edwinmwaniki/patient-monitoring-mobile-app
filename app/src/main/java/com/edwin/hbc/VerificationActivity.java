package com.edwin.hbc;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.chaos.view.PinView;
import com.google.android.gms.auth.api.phone.SmsRetriever;
import com.google.android.gms.auth.api.phone.SmsRetrieverClient;
import com.google.android.gms.common.api.CommonStatusCodes;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

public class VerificationActivity extends AppCompatActivity {

    private PinView editTextPin;
    private TextView phoneText;

    private LinearLayout progress;

    private String mPhone;
    private String country_iso;
    private String country_code_;
    private int patient_registered = -1;
    private Patient mPatient;

    private SmsBroadcastReceiver smsListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verification);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            mPhone = extras.getString("phone");
            country_iso = extras.getString("country");
            country_code_ = extras.getString("country_code");
        }

        editTextPin = findViewById(R.id.verification_code_text);
        phoneText = findViewById(R.id.phone_number_text);
        progress = findViewById(R.id.progress_container);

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

        String[] seperated_phone = mPhone.split(">>");

        Log.d("seperated_phone", seperated_phone[0]);

        PhoneNumberUtil phoneNumberUtil = PhoneNumberUtil.getInstance();
        Phonenumber.PhoneNumber parsed_phone = null;
        try {
            parsed_phone = phoneNumberUtil.parse(seperated_phone[1].trim(), country_iso);

            String phoneStr = "+" + parsed_phone.getCountryCode() + " " + parsed_phone.getNationalNumber();
            phoneText.setText(phoneStr);
        } catch (NumberParseException e) {
            e.printStackTrace();
        }

        SmsRetrieverClient client = SmsRetriever.getClient(VerificationActivity.this);
        Task<Void> task = client.startSmsRetriever();

        task.addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void aVoid) {
                try {
                    api_send_phone(mPhone);
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                }
            }
        });

        task.addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Toast.makeText(VerificationActivity.this, "Unable to complete verification", Toast.LENGTH_SHORT).show();
            }
        });


        OnNewMessageListener onNewMessageListener = new OnNewMessageListener() {
            @Override
            public void onNewMessageReceived(String activationCode) {
                Toast.makeText(VerificationActivity.this, "SMS detected", Toast.LENGTH_SHORT).show();

                editTextPin.setText(activationCode);

                update_verification_code(activationCode);
            }
        };

        smsListener = new SmsBroadcastReceiver(onNewMessageListener);
        if (getApplicationContext() != null)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                getApplicationContext().registerReceiver(smsListener, new IntentFilter(SmsRetriever.SMS_RETRIEVED_ACTION));
            }

        /*BroadcastReceiver smsReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (SmsRetriever.SMS_RETRIEVED_ACTION.equals(intent.getAction())) {
                    Bundle extras = intent.getExtras();
                    Status status = (Status) extras.get(SmsRetriever.EXTRA_STATUS);

                    switch (status.getStatusCode()) {
                        case CommonStatusCodes.SUCCESS:
                            Toast.makeText(VerificationActivity.this, "SMS detected", Toast.LENGTH_SHORT).show();

                            // Get SMS message contents
                            String message = (String) extras.get(SmsRetriever.EXTRA_SMS_MESSAGE);
                            // Extract one-time code from the message and complete verification
                            // by sending the code back to server.
                            String[] separated = message.split(":");
                            String code = (separated[1].trim()).substring(0, 4);

                            editTextPin.setText(code);

                            update_verification_code(code);

                            if (patient_registered == 1) {
                                String patient_status = mPatient.getCurrent_status();

                                if (!patient_status.equalsIgnoreCase("Discharged") && !patient_status.equalsIgnoreCase("Admitted")) {
                                    //login

                                    SharedPreferenceManager.getInstance(getApplicationContext()).userLogin(mPatient);

                                    Toast.makeText(VerificationActivity.this, "Welcome back " + mPatient.getPatient_f_name().trim(), Toast.LENGTH_SHORT).show();

                                    ((AppCompatActivity) getApplicationContext()).getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
                                    startActivity(new Intent(getApplicationContext(), HomeActivity.class));
                                } else {
                                    Toast.makeText(VerificationActivity.this, "This number is already registered.", Toast.LENGTH_SHORT).show();
                                    finish();
                                }


                            } else {
                                final Intent intent1 = new Intent(getApplicationContext(), RegisterActivity.class);
                                intent1.putExtra("phone", MainActivity.validate_phone_number(mPatient.getPatient_phone_num(), mPatient.getPatient_phone_code()));

                                if (mPatient.getPatient_id() > 0) {
                                    intent1.putExtra("patient_id", mPatient.getPatient_id());
                                    intent1.putExtra("patient_approval", mPatient.getPatient_hcw_approved());
                                }

                                intent1.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                                startActivity(intent1);
                            }
                            break;
                        case CommonStatusCodes.TIMEOUT:
                            // Waiting for SMS timed out (5 minutes)
                            // Handle the error ...
                            break;
                    }
                }
            }
        };*/
        /*IntentFilter filter = new IntentFilter("android.provider.Telephony.SMS_RECEIVED");
        this.getApplicationContext().registerReceiver(smsReceiver, filter);*/
    }

    private void api_send_phone(final String phone) throws UnsupportedEncodingException {

        String url = String.format("https://easycareapp.000webhostapp.com/api/patient/0/%s/1", URLEncoder.encode(phone, "utf-8"));


        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {
                int patient_id = 0;

                for (int i = 0; i < response.length(); i++) {
                    JSONObject jsonobject = null;

                    try {
                        jsonobject = response.getJSONObject(i);

                        patient_registered = jsonobject.getInt("patient_registered");

                        mPatient = new Patient(jsonobject.getInt("patient_id"), jsonobject.getString("patient_f_name"),
                                jsonobject.getString("patient_l_name"), jsonobject.getString("patient_email"),
                                jsonobject.getString("patient_phone_code"), jsonobject.getString("patient_phone_num"),
                                jsonobject.getString("patient_dob"), null,
                                jsonobject.getString("patient_current_status"), jsonobject.getInt("patient_hcw_approved"),
                                PrescriptionsFragment.sqlDate_to_Long(jsonobject.getString("patient_date_registered")),
                                null, null, jsonobject.getInt("patient_pending"));

                        Toast.makeText(VerificationActivity.this, "Verification code sent", Toast.LENGTH_SHORT).show();

                        update_verification_code(jsonobject.getString("ver_code")); // TODO: remove

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                String errMsg = "Unknown error.";


                if (error instanceof NetworkError) {
                    Toast.makeText(VerificationActivity.this, "No internet connection. Will retry once a connection is established.", Toast.LENGTH_LONG).show();

                } else if (error instanceof TimeoutError) {
                    //new patient

                } else {
                    NetworkResponse response = error.networkResponse;


                    if (response != null) {
                        int statusCode = response.statusCode;

                        switch (statusCode) {
                            case 404:
                                Toast.makeText(VerificationActivity.this, "Server not found", Toast.LENGTH_SHORT).show();
                                break;
                            case 204: //new patient

                                break;
                            default:
                                Toast.makeText(VerificationActivity.this, "Unknown error", Toast.LENGTH_SHORT).show();
                                break;
                        }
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
                headers.put("Accept", "application/json");
                return headers;
            }

            @Override
            protected Response parseNetworkResponse(NetworkResponse response) {
                try {
                    if (response.data.length == 0) {
                        byte[] responseData = "{}".getBytes("UTF8");
                        response = new NetworkResponse(response.statusCode, responseData, response.notModified, response.networkTimeMs, response.allHeaders);

                        if (response.statusCode == 204) {
                            //new patient

                        }
                    }
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                }
                return super.parseNetworkResponse(response);
            }

        };

        MySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    private void update_verification_code(String code) {

        String url = "https://easycareapp.000webhostapp.com/api/verify/" + code;

        StringRequest request = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                //stopLoader();
                Toast.makeText(VerificationActivity.this, "Code verified successfully", Toast.LENGTH_SHORT).show();

                if (mPatient == null) {
                    final Intent intent1 = new Intent(getApplicationContext(), RegisterActivity.class);
                    intent1.putExtra("phone", mPhone);


                    intent1.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent1);

                } else if (patient_registered == 1) {
                    String patient_status = mPatient.getCurrent_status();

                    if (!patient_status.equalsIgnoreCase("Discharged") && !patient_status.equalsIgnoreCase("Admitted")) {
                        //login

                        SharedPreferenceManager.getInstance(getApplicationContext()).userLogin(mPatient);

                        Toast.makeText(VerificationActivity.this, "Welcome back " + mPatient.getPatient_f_name().trim(), Toast.LENGTH_SHORT).show();

                        Intent intent2 = new Intent(getApplicationContext(), HomeActivity.class);
                        intent2.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                        startActivity(intent2);
                    } else {
                        Toast.makeText(VerificationActivity.this, "This number is already registered.", Toast.LENGTH_SHORT).show();
                        finish();
                    }


                } else {
                    final Intent intent1 = new Intent(getApplicationContext(), RegisterActivity.class);
                    intent1.putExtra("phone", MainActivity.validate_phone_number(mPatient.getPatient_phone_num(), mPatient.getPatient_phone_code()));

                    if (mPatient.getPatient_id() > 0) {
                        intent1.putExtra("patient_id", mPatient.getPatient_id());
                        intent1.putExtra("patient_approval", mPatient.getPatient_hcw_approved());
                    }

                    intent1.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent1);
                }
            }


        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                stopLoader();

                String errMsg = "Unknown error.";

                if (error instanceof NetworkError) {
                    Toast.makeText(VerificationActivity.this, "No internet connection. Will retry once a connection is established.", Toast.LENGTH_LONG).show();

                } else {
                    NetworkResponse response = error.networkResponse;

                    if (response != null) {
                        int statusCode = response.statusCode;

                        switch (statusCode) {
                            case 404:
                                Toast.makeText(VerificationActivity.this, "Not found", Toast.LENGTH_SHORT).show();
                                break;
                            default:
                                Toast.makeText(VerificationActivity.this, "Unknown error", Toast.LENGTH_SHORT).show();
                                break;
                        }
                    } else {
                        Toast.makeText(VerificationActivity.this, "Unknown error", Toast.LENGTH_SHORT).show();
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

    public interface OnNewMessageListener {
        void onNewMessageReceived(String activationCode);
    }

    @Override
    public void onStop() {
        super.onStop();
        try {
            if (getApplicationContext() != null && smsListener != null) {
                getApplicationContext().unregisterReceiver(smsListener);
                smsListener = null;
            }
        } catch (Exception ignored) {
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        editTextPin.removeTextChangedListener(textWatcher);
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
                update_verification_code(s.toString());
            }
        }
    };

    private void startLoader() {
        progress.setVisibility(View.VISIBLE);
        editTextPin.setEnabled(false);
        minimise_keyboard(VerificationActivity.this);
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