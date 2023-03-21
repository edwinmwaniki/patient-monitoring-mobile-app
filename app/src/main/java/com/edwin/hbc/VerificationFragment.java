package com.edwin.hbc;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link VerificationFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class VerificationFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private String mPhone;

    private Patient mPatient;
    private int patient_registered = -1;

    private PinView editTextPin;
    private TextView phoneText;

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public VerificationFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param phone Parameter 1.
     * @return A new instance of fragment VerificationFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static VerificationFragment newInstance(String phone) {
        VerificationFragment fragment = new VerificationFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, phone);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        mPhone = getArguments().getString(ARG_PARAM1);
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_verification, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        editTextPin = getView().findViewById(R.id.verification_code_text);
        phoneText = getView().findViewById(R.id.phone_number_text);

        String[] seperated_phone = mPhone.split(">>");

        PhoneNumberUtil phoneNumberUtil = PhoneNumberUtil.getInstance();
        Phonenumber.PhoneNumber parsed_phone = null;
        try {
            parsed_phone = phoneNumberUtil.parse(seperated_phone[1].trim(), seperated_phone[0].trim());

            String phoneStr = "+" + parsed_phone.getCountryCode() + " " + parsed_phone.getNationalNumber();
            phoneText.setText(phoneStr);
        } catch (NumberParseException e) {
            e.printStackTrace();
        }


        SmsRetrieverClient client = SmsRetriever.getClient(getActivity());

        Task<Void> task = client.startSmsRetriever();

        try {
            api_send_phone(mPhone);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }

        task.addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void aVoid) {

            }
        });

        task.addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {

            }
        });

        BroadcastReceiver smsReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (SmsRetriever.SMS_RETRIEVED_ACTION.equals(intent.getAction())) {
                    Bundle extras = intent.getExtras();
                    Status status = (Status) extras.get(SmsRetriever.EXTRA_STATUS);

                    switch (status.getStatusCode()) {
                        case CommonStatusCodes.SUCCESS:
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

                                    SharedPreferenceManager.getInstance(getContext()).userLogin(mPatient);

                                    Toast.makeText(getActivity(), "Welcome back " + mPatient.getPatient_f_name().trim(), Toast.LENGTH_SHORT).show();

                                    ((AppCompatActivity) getContext()).getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
                                    startActivity(new Intent(getContext(), HomeActivity.class));
                                } else {
                                    Toast.makeText(getActivity(), "This number is already registered.", Toast.LENGTH_SHORT).show();
                                    getActivity().onBackPressed();
                                }


                            } else {
                                final Intent intent1 = new Intent(getContext(), RegisterActivity.class);
                                intent1.putExtra("phone", MainActivity.validate_phone_number(mPatient.getPatient_phone_num(), mPatient.getPatient_phone_code()));

                                if (mPatient.getPatient_id() > 0) {
                                    intent1.putExtra("patient_id", mPatient.getPatient_id());
                                    intent1.putExtra("patient_approval", mPatient.getPatient_hcw_approved());
                                }

                                getActivity().getFragmentManager().popBackStack();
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
        };
        IntentFilter filter = new IntentFilter("android.provider.Telephony.SMS_RECEIVED");
        this.getContext().registerReceiver(smsReceiver, filter);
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
                    Toast.makeText(getActivity(), "No internet connection. Will retry once a connection is established.", Toast.LENGTH_LONG).show();

                } else if (error instanceof TimeoutError) {
                    //new patient

                } else {
                    NetworkResponse response = error.networkResponse;


                    if (response != null) {
                        int statusCode = response.statusCode;

                        switch (statusCode) {
                            case 404:
                                Toast.makeText(getActivity(), "Server not found", Toast.LENGTH_SHORT).show();
                                break;
                            case 204: //new patient

                                break;
                            default:
                                Toast.makeText(getActivity(), "Unknown error", Toast.LENGTH_SHORT).show();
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

        MySingleton.getInstance(getContext()).addToRequestQueue(request);
    }

    private void update_verification_code(String code) {

        String url = "https://easycareapp.000webhostapp.com/api/verify/" + code;

        StringRequest request = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                Toast.makeText(getActivity(), "Code verified successfully", Toast.LENGTH_SHORT).show();
            }


        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                String errMsg = "Unknown error.";

                if (error instanceof NetworkError) {
                    Toast.makeText(getActivity(), "No internet connection. Will retry once a connection is established.", Toast.LENGTH_LONG).show();

                } else {
                    NetworkResponse response = error.networkResponse;

                    if (response != null) {
                        int statusCode = response.statusCode;

                        switch (statusCode) {
                            case 404:
                                Toast.makeText(getActivity(), "Not found", Toast.LENGTH_SHORT).show();
                                break;
                            default:
                                Toast.makeText(getActivity(), "Unknown error", Toast.LENGTH_SHORT).show();
                                break;
                        }
                    } else {
                        Toast.makeText(getActivity(), "Unknown error", Toast.LENGTH_SHORT).show();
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

        MySingleton.getInstance(getContext()).addToRequestQueue(request);
    }
}