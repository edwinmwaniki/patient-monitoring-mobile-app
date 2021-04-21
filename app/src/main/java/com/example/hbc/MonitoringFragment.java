package com.example.hbc;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static com.example.hbc.FlightFragment.getViewsByTag;


/**
 * A simple {@link Fragment} subclass.
 * Use the {@link MonitoringFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class MonitoringFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private ArrayList<View> booleanFields;
    private ArrayList<View> rangeFields;
    private ArrayList<View> requiredFields;

    private Button submitBtn;

    private HashMap<String, String> symptoms = new HashMap<>();

    private LinearLayout progress;

    SQLiteDatabase hbcDB;
    MyDBHelper myDBHelper;

    public MonitoringFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment MonitoringFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static MonitoringFragment newInstance(String param1, String param2) {
        MonitoringFragment fragment = new MonitoringFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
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
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_monitoring, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        LinearLayout monitoring = getView().findViewById(R.id.monitoring_form);
        booleanFields = getViewsByTag(monitoring, "boolean");
        rangeFields = getViewsByTag(monitoring, "range");
        requiredFields = getViewsByTag(monitoring, "required");

        submitBtn = getView().findViewById(R.id.submit_btn);
        submitBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validate_form()) {
                    post_daily_symptoms();
                }else{
                    Toast.makeText(getContext(), "Please complete all the required fields.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        progress = getView().findViewById(R.id.progress_container);

        new PopulateSpinners().execute();
    }

    private class PopulateSpinners extends AsyncTask<Void, Void, Void> {
        ArrayAdapter<String> range_adapter, boolean_adapter;

        @Override
        protected void onPreExecute() {

        }

        @Override
        protected Void doInBackground(Void... voids) {
            String[] range_values_array = new String[]{"Select One Option", "Not Present", "Slight", "Moderate", "Severe"};
            String[] boolean_values_array = new String[]{"Select One Option", "No", "Yes"};

            range_adapter = new ArrayAdapter<String>(getContext(), android.R.layout.simple_spinner_item, range_values_array);
            range_adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

            boolean_adapter = new ArrayAdapter<String>(getContext(), android.R.layout.simple_spinner_item, boolean_values_array);
            boolean_adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            for (View myView : booleanFields) {
                if (myView instanceof Spinner) {
                    ((Spinner) myView).setAdapter(boolean_adapter);
                }
            }

            for (View myView : rangeFields) {
                if (myView instanceof Spinner) {
                    ((Spinner) myView).setAdapter(range_adapter);
                }
            }
        }
    }

    private boolean validate_form() {
        boolean formComplete = true;

        ArrayList<View> allFields = new ArrayList<>();
        allFields.addAll(requiredFields);
        allFields.addAll(rangeFields);
        allFields.addAll(booleanFields);

        for (View myView : allFields) {
            if (myView instanceof EditText && TextUtils.isEmpty(((EditText) myView).getText())) {
                ((EditText) myView).setError("This field is required");
                myView.requestFocus();
                formComplete = false;
            } else if (myView instanceof Spinner && ((Spinner) myView).getSelectedItemPosition() <= 0) {
                ((TextInputLayout) (myView.getParent())).setError("Please select one option");
                myView.requestFocus();
                formComplete = false;
            }
        }

        return formComplete;
    }

    private void get_form_data() {
        ArrayList<View> allFields = new ArrayList<>();
        allFields.addAll(requiredFields);
        allFields.addAll(rangeFields);
        allFields.addAll(booleanFields);
        allFields.add(getView().findViewById(R.id.other_symptoms_presenting));

        ContentValues myContentValues = new ContentValues();

        for (View myView : allFields) {
            if (myView instanceof EditText) {
                symptoms.put(myView.getResources().getResourceEntryName(myView.getId()), ((EditText) myView).getText().toString());
                myContentValues.put(myView.getResources().getResourceEntryName(myView.getId()), ((EditText) myView).getText().toString());

            } else if (myView instanceof Spinner) {
                symptoms.put(myView.getResources().getResourceEntryName(myView.getId()), String.valueOf((((Spinner) myView).getSelectedItemPosition()) - 1));
                myContentValues.put(myView.getResources().getResourceEntryName(myView.getId()), String.valueOf((((Spinner) myView).getSelectedItemPosition()) - 1));
            }
        }

        Date date = Calendar.getInstance().getTime();
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String strDate = dateFormat.format(date);

        symptoms.put("date_captured", strDate);
        myContentValues.put("date_captured", date.getTime());

        if (myDBHelper == null) {
            myDBHelper = new MyDBHelper(getContext());
        }

        if (hbcDB == null) {
            hbcDB = myDBHelper.getWritableDatabase();
        }

        hbcDB.insert(MyDBHelper.SYMPTOMS_TABLE_NAME, null, myContentValues);

    }

    private void post_daily_symptoms() {
        get_form_data();

        String url = "https://fa9b25fb319b.ngrok.io/api/monitoring";

        Patient myPatient = SharedPreferenceManager.getInstance(getContext()).getPatient();

        url += "/" + myPatient.getPatient_id();

        Log.d("symptoms", String.valueOf(symptoms));

        StringRequest request = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                stopLoader();

                Log.d("response__", String.valueOf(response));
                Toast.makeText(getContext(), "Symptoms posted successfully.", Toast.LENGTH_SHORT).show();

            }


        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                stopLoader();
                String errMsg = "Unknown error.";

                if (error instanceof NetworkError) {
                    Toast.makeText(getContext(), "No internet connection. Will retry once a connection is established.", Toast.LENGTH_LONG).show();

                } else {
                    NetworkResponse response = error.networkResponse;

                    Log.d("errorObj", String.valueOf(error));

                    if (response != null) {
                        int statusCode = response.statusCode;

                        switch (statusCode) {
                            case 404:
                                Toast.makeText(getContext(), "Not found", Toast.LENGTH_SHORT).show();
                                break;
                            default:
                                Toast.makeText(getContext(), "Unknown error", Toast.LENGTH_SHORT).show();
                                break;
                        }
                    } else {
                        Toast.makeText(getContext(), "Unknown error", Toast.LENGTH_SHORT).show();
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
            protected Map<String, String> getParams() throws AuthFailureError {
                return symptoms;
            }
        };

        MySingleton.getInstance(getContext()).addToRequestQueue(request);
        startLoader();
    }

    private void startLoader() {
        progress.setVisibility(View.VISIBLE);
    }

    private void stopLoader() {
        progress.setVisibility(View.GONE);
    }
}