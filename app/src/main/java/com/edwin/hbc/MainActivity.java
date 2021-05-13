package com.edwin.hbc;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.telephony.PhoneNumberUtils;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber;
import com.hbb20.CountryCodePicker;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;


public class MainActivity extends AppCompatActivity {
    EditText phoneTxt;
    Button proceedBtn;
    CountryCodePicker country;
    ViewPager viewPager;
    LinearLayout progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        if (SharedPreferenceManager.getInstance(this).isLoggedIn()) {
            finish();
            Intent intent = new Intent(this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        }

        phoneTxt = findViewById(R.id.phone);
        proceedBtn = findViewById(R.id.proceedBtn);
        country = findViewById(R.id.country);

        country.registerCarrierNumberEditText(phoneTxt);

        viewPager = findViewById(R.id.viewPager);

        progress = findViewById(R.id.progress_container);

        AccountPagerAdapter pagerAdapter = new AccountPagerAdapter(getSupportFragmentManager());

        viewPager.setAdapter(pagerAdapter);

        proceedBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String countryCode = country.getSelectedCountryNameCode();

                if (!TextUtils.isEmpty(phoneTxt.getText()) && validate_phone_number(phoneTxt.getText().toString(), countryCode) != null) {
                    try {
                        api_query_phone(validate_phone_number(phoneTxt.getText().toString(), countryCode));
                    } catch (UnsupportedEncodingException e) {
                        e.printStackTrace();
                    }
                } else {
                    phoneTxt.setError("Please enter a valid phone number for " + country.getSelectedCountryEnglishName());
                    phoneTxt.requestFocus();
                }


            }
        });


    }

    public static String validate_phone_number(String phone, String country_code) {
        PhoneNumberUtil phoneNumberUtil = PhoneNumberUtil.getInstance();
        phone = (phone.replaceAll("\\s+", "")).trim();


        if (!PhoneNumberUtils.isGlobalPhoneNumber(phone)) {
            return null;
        } else {
            try {
                Phonenumber.PhoneNumber parsed_phone = phoneNumberUtil.parse(phone, country_code);

                String raw_phone = String.valueOf(parsed_phone.getNationalNumber());
                String prefix = raw_phone.substring(0, 1);

                if (!phoneNumberUtil.isValidNumberForRegion(parsed_phone, country_code) && (!prefix.equalsIgnoreCase("1") && country_code.equalsIgnoreCase("KE"))) {
                    return null;
                }

                return parsed_phone.getCountryCode() + ">>" + parsed_phone.getNationalNumber();
            } catch (NumberParseException e) {
                e.printStackTrace();
                return null;
            }

        }
    }


    public void api_query_phone(final String phone) throws UnsupportedEncodingException {
        //proceedBtn.setEnabled(false);

        JSONObject object = new JSONObject();

        final Intent intent = new Intent(getApplicationContext(), RegisterActivity.class);
        intent.putExtra("phone", phone);


        //String url = "https://a8e19726e926.ngrok.io/api/patient";
        String url = String.format("https://86c1b02c528b.ngrok.io/api/patient/0/%s", URLEncoder.encode(phone, "utf-8"));


        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {
                stopLoader();

                Log.d("respObj", String.valueOf(response));

                int patient_id = 0, patient_registered = -1;

                for (int i = 0; i < response.length(); i++) {
                    JSONObject jsonobject = null;

                    try {
                        jsonobject = response.getJSONObject(i);
                        patient_id = jsonobject.getInt("patient_id");
                        patient_registered = jsonobject.getInt("patient_registered");
                        int patient_approval = jsonobject.getInt("patient_hcw_approved");
                        String patient_status = jsonobject.getString("patient_current_status");

                        if (patient_registered == 1) {

                            if (!patient_status.equalsIgnoreCase("Discharged") && !patient_status.equalsIgnoreCase("Admitted")) {
                                //TODO: Send verification text
                                //login
                                Patient patient = new Patient(jsonobject.getInt("patient_id"), jsonobject.getString("patient_f_name"),
                                        jsonobject.getString("patient_l_name"), jsonobject.getString("patient_email"),
                                        jsonobject.getString("patient_phone_code"), jsonobject.getString("patient_phone_num"),
                                        jsonobject.getString("patient_dob"), null,
                                        jsonobject.getString("patient_current_status"), jsonobject.getInt("patient_hcw_approved"),
                                        PrescriptionsFragment.sqlDate_to_Long(jsonobject.getString("patient_date_registered")),
                                        null, null, jsonobject.getInt("patient_pending"));

                                SharedPreferenceManager.getInstance(getApplicationContext()).userLogin(patient);

                                Toast.makeText(getApplicationContext(), "Welcome back " + jsonobject.getString("patient_f_name"), Toast.LENGTH_SHORT).show();

                                finish();
                                startActivity(new Intent(getApplicationContext(), HomeActivity.class));
                            } else {
                                Toast.makeText(getApplicationContext(), "This number is already registered.", Toast.LENGTH_SHORT).show();
                            }


                        } else {
                            if (patient_id > 0) {
                                intent.putExtra("patient_id", patient_id);
                                intent.putExtra("patient_approval", patient_approval);
                            }

                            startActivity(intent);
                        }


                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                }

                /*try {
                    int patient_id = response.getInt("patient_id");
                    Log.d("patient_id", String.valueOf(patient_id));
                } catch (JSONException e) {
                    e.printStackTrace();
                }*/


            }


        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                stopLoader();
                String errMsg = "Unknown error.";

                Log.d("query_phone_response", String.valueOf(error));

                if (error instanceof NetworkError) {
                    Toast.makeText(MainActivity.this, "No internet connection. Will retry once a connection is established.", Toast.LENGTH_LONG).show();

                } else if (error instanceof TimeoutError) {
                    //new patient
                    //TODO: Send verification text
                    startActivity(intent);
                } else {
                    NetworkResponse response = error.networkResponse;


                    if (response != null) {
                        int statusCode = response.statusCode;

                        switch (statusCode) {
                            case 404:
                                Toast.makeText(MainActivity.this, "Server not found", Toast.LENGTH_SHORT).show();
                                break;
                            case 204: //new patient
                                startActivity(intent);
                                break;
                            default:
                                Toast.makeText(MainActivity.this, "Unknown error", Toast.LENGTH_SHORT).show();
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
                            //TODO: Send verification text
                            startActivity(intent);
                        }
                    }
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                }
                return super.parseNetworkResponse(response);
            }

        };

        MySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
        startLoader();

    }

    class AccountPagerAdapter extends PagerAdapter {
        private ArrayList<Fragment> fragmentList = new ArrayList<>();

        public AccountPagerAdapter(FragmentManager fm) {
            super();
        }

        @Override
        public int getCount() {
            return 0;
        }

        @Override
        public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
            return false;
        }
    }

    private void startLoader() {
        progress.setVisibility(View.VISIBLE);
        proceedBtn.setEnabled(false);
        minimise_keyboard(MainActivity.this);
    }

    private void stopLoader() {
        progress.setVisibility(View.GONE);
        proceedBtn.setEnabled(true);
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