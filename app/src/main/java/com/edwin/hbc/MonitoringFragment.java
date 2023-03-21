package com.edwin.hbc;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.text.TextUtils;
import android.text.format.DateUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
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

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static com.edwin.hbc.FlightFragment.getViewsByTag;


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
    private ContentValues myContentValues = new ContentValues();

    private LinearLayout progress;

    SQLiteDatabase hbcDB;
    MyDBHelper myDBHelper;

    Patient patient;

    private int LAST_ENTRY_ID = 0;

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

        patient = SharedPreferenceManager.getInstance(getContext()).getPatient();
        Long last_submit = patient.getLast_symptom_submit();

        Long interval = System.currentTimeMillis() - last_submit;
        int hours_elapsed = (int) TimeUnit.MILLISECONDS.toHours(interval);

        Log.d("last_submit", String.valueOf(last_submit));

        if (DateUtils.isToday(last_submit)) {
            Toast.makeText(getActivity(), "You have already submitted today's symptoms.", Toast.LENGTH_SHORT).show();
            getActivity().onBackPressed();
            //getActivity().getFragmentManager().beginTransaction().remove(MonitoringFragment.this).commit();

        } else if (hours_elapsed < 8) {
            int remaining = 8 - hours_elapsed;
            String msg = "You need to wait at least 8 hours between submissions. " + remaining + " hours remaining.";
            Toast.makeText(getActivity(), msg, Toast.LENGTH_LONG).show();
            getActivity().onBackPressed();
            //getActivity().getFragmentManager().beginTransaction().remove(this).commit();
        }

        if (myDBHelper == null) {
            myDBHelper = new MyDBHelper(getContext());
        }

        if (hbcDB == null) {
            hbcDB = myDBHelper.getWritableDatabase();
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
                } else {
                    Toast.makeText(getActivity(), "Please complete all the required fields.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        progress = getView().findViewById(R.id.progress_container);

        new PopulateSpinners().execute();
        new Get_morning_temp().execute();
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
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        String strDate = dateFormat.format(date);

        symptoms.put("date_captured", strDate);
        myContentValues.put("date_captured", date.getTime());
    }

    private void post_daily_symptoms() {
        get_form_data(); //get user entered data in the form of an object

        String url = "https://easycareapp.000webhostapp.com/api/monitoring"; //URL to the API endpoint on the server

        Patient myPatient = SharedPreferenceManager.getInstance(getContext()).getPatient();

        url += "/" + myPatient.getPatient_id(); //append patient ID to URL

        StringRequest request = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                stopLoader();

                Toast.makeText(getActivity(), "Symptoms posted successfully.", Toast.LENGTH_SHORT).show();

                new Save_to_DB().execute(); //save symptoms to local DB
            }


        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                stopLoader();

                String errMsg = "Unknown error.";

                if (error instanceof NetworkError) {
                    Toast.makeText(getActivity(), "No internet connection. Will retry once a connection is established.", Toast.LENGTH_LONG).show();

                } else {
                    NetworkResponse response = error.networkResponse;

                    Log.d("errorObj", String.valueOf(error));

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
                HashMap<String, String> headers = new HashMap<String, String>();
                return headers;
            }

            @Override
            protected Map<String, String> getParams() {
                return symptoms;
            }
        };

        MySingleton.getInstance(getContext()).addToRequestQueue(request);
        startLoader();
    }

    private class Save_to_DB extends AsyncTask<Void, Void, String[]> {

        @Override
        protected String[] doInBackground(Void... voids) {

            if (myDBHelper == null) {
                myDBHelper = new MyDBHelper(getContext());
            }

            if (hbcDB == null) {
                hbcDB = myDBHelper.getWritableDatabase();
            }

            if (LAST_ENTRY_ID > 0) {
                hbcDB.update(MyDBHelper.SYMPTOMS_TABLE_NAME, myContentValues, "_id = " + LAST_ENTRY_ID, null);
            } else {
                hbcDB.insert(MyDBHelper.SYMPTOMS_TABLE_NAME, null, myContentValues);
            }

            return new String[0];
        }

        @Override
        protected void onPostExecute(String[] strings) {
            SharedPreferenceManager.getInstance(getContext()).updateLastSubmitDate(System.currentTimeMillis());
            getActivity().onBackPressed();
        }
    }

    private class Get_morning_temp extends AsyncTask<Void, Void, String[]> {

        double morning_temp = 0;

        @Override
        protected String[] doInBackground(Void... voids) {

            if (myDBHelper == null) {
                myDBHelper = new MyDBHelper(getContext());
            }

            if (hbcDB == null) {
                hbcDB = myDBHelper.getWritableDatabase();
            }

            Cursor tmp_cursor = hbcDB.rawQuery("SELECT * FROM " + MyDBHelper.SYMPTOMS_TABLE_NAME + " WHERE deleted = 0 AND date(datetime(date_captured / 1000 , 'unixepoch')) = date('now') AND morning_temperature_reading IS NOT NULL", null);

            if (tmp_cursor.moveToFirst()) {
                LAST_ENTRY_ID = tmp_cursor.getInt(tmp_cursor.getColumnIndex("_id"));
                morning_temp = tmp_cursor.getDouble(tmp_cursor.getColumnIndex("morning_temperature_reading"));
            }

            Log.d("morning_temp", String.valueOf(morning_temp));

            tmp_cursor.close();

            return new String[0];
        }

        @Override
        protected void onPostExecute(String[] strings) {
            if (morning_temp != 0) {

                EditText editText = getView().findViewById(R.id.morning_temperature_reading);
                editText.setText(String.valueOf(morning_temp));
            }
        }
    }

    private void startLoader() {
        minimise_keyboard(getActivity());
        progress.setVisibility(View.VISIBLE);
    }

    private void stopLoader() {
        progress.setVisibility(View.GONE);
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