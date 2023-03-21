package com.edwin.hbc;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Bundle;
import android.telephony.PhoneNumberUtils;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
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
import com.orhanobut.dialogplus.DialogPlus;
import com.orhanobut.dialogplus.OnClickListener;
import com.orhanobut.dialogplus.ViewHolder;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;


public class MainActivity extends AppCompatActivity {
    EditText phoneTxt;
    Button proceedBtn;
    CountryCodePicker country;
    ViewPager viewPager;
    LinearLayout progress;
    Patient patient;
    String country_iso;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        if (SharedPreferenceManager.getInstance(this).isLoggedIn()) {
            finish();
            //Intent intent = new Intent(this, HomeActivity.class);
            Intent intent = new Intent(this, LockScreenActivity.class);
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
                String countryCodeNum = country.getSelectedCountryCodeWithPlus();
                country_iso = countryCode;

                if (!TextUtils.isEmpty(phoneTxt.getText()) && validate_phone_number(phoneTxt.getText().toString(), countryCode) != null) {
                    //api_query_phone(validate_phone_number(phoneTxt.getText().toString(), countryCode));
                    minimise_keyboard(MainActivity.this);
                    warning_dialog(MainActivity.this, R.layout.general_dialog, "Confirm", "We will be verifying the phone number " + countryCodeNum + phoneTxt.getText().toString(), R.drawable.ic_error_black_24dp, true);

                } else {
                    phoneTxt.setError("Please enter a valid phone number for " + country.getSelectedCountryEnglishName());
                    phoneTxt.requestFocus();
                }
            }
        });

        /*PackageInfo info;
        try {
            info = getPackageManager().getPackageInfo("com.edwin.hbc", PackageManager.GET_SIGNATURES);
            for (Signature signature : info.signatures) {
                MessageDigest md;
                md = MessageDigest.getInstance("SHA");
                md.update(signature.toByteArray());
                String something = new String(Base64.encode(md.digest(), 0));
                //String something = new String(Base64.encodeBytes(md.digest()));
                Log.e("hash key", something);
            }
        } catch (PackageManager.NameNotFoundException e1) {
            Log.e("name not found", e1.toString());
        } catch (NoSuchAlgorithmException e) {
            Log.e("no such an algorithm", e.toString());
        } catch (Exception e) {
            Log.e("exception", e.toString());
        }*/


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
        String url = String.format("https://easycareapp.000webhostapp.com/api/patient/0/%s", URLEncoder.encode(phone, "utf-8"));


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

                            if (patient_status.equalsIgnoreCase("Discharged") || patient_status.equalsIgnoreCase("Admitted")) {
                                Toast.makeText(getApplicationContext(), "This number is already registered.", Toast.LENGTH_SHORT).show();
                            } else {

                                Intent verificationIntent = new Intent(getApplicationContext(), VerificationActivity.class);
                                verificationIntent.putExtra("phone", phone);
                                verificationIntent.putExtra("country", country_iso);
                                verificationIntent.putExtra("country_code", country.getSelectedCountryCode());
                                startActivity(verificationIntent);
                            }


                        } else {
                            Intent verificationIntent = new Intent(getApplicationContext(), VerificationActivity.class);
                            verificationIntent.putExtra("phone", phone);
                            verificationIntent.putExtra("country", country_iso);
                            startActivity(verificationIntent);
                        }


                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                }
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

                    //startActivity(intent);
                } else {
                    NetworkResponse response = error.networkResponse;


                    if (response != null) {
                        int statusCode = response.statusCode;

                        switch (statusCode) {
                            case 404:
                                Toast.makeText(MainActivity.this, "Server not found", Toast.LENGTH_SHORT).show();
                                break;
                            case 204: //new patient
                                //startActivity(intent);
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
                            Intent verificationIntent = new Intent(getApplicationContext(), VerificationActivity.class);
                            verificationIntent.putExtra("phone", phone);
                            verificationIntent.putExtra("country", country_iso);
                            startActivity(verificationIntent);
                            //startActivity(intent);
                        }
                    }
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                }
                return super.parseNetworkResponse(response);
            }

        };

        request.setRetryPolicy(new DefaultRetryPolicy(
                0,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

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

    public void warning_dialog(final Context context, int layout, String title, String content, int icon, Boolean cancellable) {
        Boolean returnValue = false;
        ViewHolder viewHolder = new ViewHolder(layout);

        final DialogPlus dialog = DialogPlus.newDialog(context)
                .setExpanded(false)  // This will enable the expand feature, (similar to android L share dialog)
                .setGravity(Gravity.CENTER)
                .setContentHolder(viewHolder)
                .setCancelable(cancellable)
                .setHeader(R.layout.dialog_header)
                .setFooter(R.layout.dialog_footer)
                .setOnClickListener(new OnClickListener() {
                    @Override
                    public void onClick(DialogPlus dialog, View view) {
                        if (view.getId() == R.id.footer_close_button) {
                            dialog.dismiss();
                        } else if (view.getId() == R.id.footer_confirm_button) {
                            String countryCode = country.getSelectedCountryNameCode();
                            try {
                                api_query_phone(validate_phone_number(phoneTxt.getText().toString(), countryCode));
                            } catch (UnsupportedEncodingException e) {
                                e.printStackTrace();
                            }
                            dialog.dismiss();
                        }
                    }
                })
                .create();


        //set title

        ViewHolder headerHolder = new ViewHolder(R.layout.dialog_header);
        TextView titleView = dialog.getHeaderView().findViewById(R.id.dialog_header_title);
        titleView.setText(title);

        Button closeButton = dialog.getFooterView().findViewById(R.id.footer_close_button);
        closeButton.setText("Cancel");

        Button confirmButton = dialog.getFooterView().findViewById(R.id.footer_confirm_button);
        confirmButton.setText("Continue");

        //set text
        TextView contentText = dialog.getHolderView().findViewById(R.id.dialog_content_text);
        if (content != null) {
            contentText.setText(content);
        }

        //set icon
        if (icon > 0) {
            RelativeLayout dialog_icon = dialog.getHolderView().findViewById(R.id.dialog_icon);
            dialog_icon.setBackground(ResourcesCompat.getDrawable(getResources(), icon, context.getTheme()));
        }

        dialog.show();
    }


}