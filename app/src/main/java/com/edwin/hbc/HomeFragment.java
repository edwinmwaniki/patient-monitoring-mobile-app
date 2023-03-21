package com.edwin.hbc;

import android.Manifest;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.AsyncTask;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.preference.PreferenceManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.text.InputType;
import android.text.TextUtils;
import android.text.format.DateUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.orhanobut.dialogplus.DialogPlus;
import com.orhanobut.dialogplus.OnClickListener;
import com.orhanobut.dialogplus.ViewHolder;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.text.DateFormat;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link HomeFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class HomeFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private static final Object LOCATION_SERVICE = 2323;

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private ProgressBar progressBar;
    private TextView progressText, patientName, patientRegDate, statusTxt, todayCasesTxt, totalCasesTxt,
            todayDeathsTxt, totalDeathsTxt, todayRecoveriesTxt, totalRecoveriesTxt, prescriptionNumTxt;

    private Patient myPatient;

    private SwipeRefreshLayout swipeRefreshLayout;

    private LinearLayout temperatureWidget, prescriptionWidget, monitoringWidget;
    private Button temperatureWidgetBtn, prescriptionsBtn, monitoringWidgetBtn;

    private MyDBHelper myDBHelper;
    private SQLiteDatabase hbcDB;

    private int SYMPTOM_ENTRY = -1;
    private long LAST_SUBMIT = 0;

    static final int PERMISSION_COARSE_LOCATION_CODE = 3902;
    static final int PERMISSION_FINE_LOCATION_CODE = 3903;
    long LOCATION_REFRESH_TIME = 10000;
    float LOCATION_REFRESH_DISTANCE = 2000;

    private LocationManager locationManager;
    private LocationListener locationListener;

    public HomeFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment HomeFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static HomeFragment newInstance(String param1, String param2) {
        HomeFragment fragment = new HomeFragment();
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

        myPatient = SharedPreferenceManager.getInstance(getContext()).getPatient();

        LAST_SUBMIT = myPatient.getLast_symptom_submit();

        Log.d("pending__", String.valueOf(myPatient.pending));


        locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(Location location) {
                String coordinates = location.getLatitude() + ">>" + location.getLongitude();
                SharedPreferenceManager.getInstance(getContext()).updateGeolocation(coordinates);
                Log.d("myLocation", coordinates);
                post_location(coordinates);
            }

            @Override
            public void onStatusChanged(String provider, int status, Bundle extras) {

            }

            @Override
            public void onProviderEnabled(String provider) {

            }

            @Override
            public void onProviderDisabled(String provider) {

            }
        };


        locationManager = (LocationManager) getActivity().getSystemService(Context.LOCATION_SERVICE);

        request_location();

        Geocoder geocoder;
        List<Address> addresses;
        geocoder = new Geocoder(getContext(), Locale.getDefault());

        double latitude = -1.0530935;
        double longitude = 37.0921839;

        try {
            addresses = geocoder.getFromLocation(latitude, longitude, 1); // Here 1 represent max location result to returned, by documents it recommended 1 to 5

            String address = addresses.get(0).getAddressLine(0); // If any additional address line present than only, check with max available address lines by getMaxAddressLineIndex()
            String city = addresses.get(0).getLocality();
            String state = addresses.get(0).getAdminArea();
            String country = addresses.get(0).getCountryCode();
            String postalCode = addresses.get(0).getPostalCode();
            String knownName = addresses.get(0).getFeatureName(); // Only if available else return NULL


        } catch (IOException e) {
            e.printStackTrace();
        }

        DateFormat dateFormat2 = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        DateFormat dateFormat3 = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        Date dateOfContact;
        try {
            dateOfContact = dateFormat2.parse("19/09/1997" + "T00:00:00Z");
            Log.d("__dob", dateFormat3.format(dateOfContact));
        } catch (ParseException e) {
            e.printStackTrace();
        }

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        progressBar = getView().findViewById(R.id.monitoringProgressBar);
        progressText = getView().findViewById(R.id.monitoring_progress_text);

        statusTxt = getView().findViewById(R.id.status_text);

        patientName = getView().findViewById(R.id.patientNameText);
        patientRegDate = getView().findViewById(R.id.patientRegDateText);

        swipeRefreshLayout = getView().findViewById(R.id.refresh);

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                get_patient_data(myPatient.getPatient_id());
                new GetPrescriptions().execute();
                new CheckMorningTemp().execute();
            }
        });

        temperatureWidget = getView().findViewById(R.id.temperature_widget);

        temperatureWidgetBtn = getView().findViewById(R.id.temperature_widget_btn);

        temperatureWidgetBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showTemperatureDialog(getContext());
            }
        });

        monitoringWidget = getView().findViewById(R.id.monitoring_widget);

        monitoringWidgetBtn = getView().findViewById(R.id.monitoring_widget_btn);

        monitoringWidgetBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Navigation.findNavController(v).navigate(R.id.action_homeFragment_to_monitoringFragment);
            }
        });

        todayCasesTxt = getView().findViewById(R.id.today_cases_text);
        totalCasesTxt = getView().findViewById(R.id.total_cases_text);
        todayDeathsTxt = getView().findViewById(R.id.today_deaths_text);
        totalDeathsTxt = getView().findViewById(R.id.total_deaths_text);
        todayRecoveriesTxt = getView().findViewById(R.id.today_recoveries_text);
        totalRecoveriesTxt = getView().findViewById(R.id.total_recoveries_text);

        prescriptionNumTxt = getView().findViewById(R.id.prescription_num_text);
        prescriptionsBtn = getView().findViewById(R.id.prescriptionsBtn);
        prescriptionWidget = getView().findViewById(R.id.prescriptionWidget);

        prescriptionsBtn.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Navigation.findNavController(v).navigate(R.id.action_homeFragment_to_prescriptionsFragment2);
                    }
                }
        );

        update_progress();
        get_covid_stats();
        get_patient_data(myPatient.getPatient_id());
        check_pending();

        new CheckMorningTemp().execute();
        new GetPrescriptions().execute();
    }

    private void update_progress() {
        Calendar regCalendar = Calendar.getInstance();

        Calendar currentCalendar = Calendar.getInstance();
        currentCalendar.set(Calendar.HOUR_OF_DAY, 0);
        currentCalendar.set(Calendar.MINUTE, 0);
        currentCalendar.set(Calendar.SECOND, 0);

        regCalendar.setTimeInMillis(myPatient.getDate_registered());

        if (regCalendar.get(Calendar.HOUR_OF_DAY) >= 16) {
            regCalendar.add(Calendar.DAY_OF_MONTH, 1);
        }
        regCalendar.set(Calendar.HOUR_OF_DAY, 0);
        regCalendar.set(Calendar.MINUTE, 0);
        regCalendar.set(Calendar.SECOND, 0);


        int days_elapsed_ = (int) TimeUnit.MILLISECONDS.toDays(currentCalendar.getTimeInMillis() - regCalendar.getTimeInMillis());
        days_elapsed_++;

        int last = 14;

        if (days_elapsed_ > 14) {
            last = days_elapsed_;
        }

        long regDate = myPatient.getDate_registered();
        double progress = ((double) days_elapsed_ / last) * 100;

        if (progress == 0) {
            progress = 1;
        }

        progressBar.setProgress((int) progress);
        String text = "Day " + days_elapsed_ + " of " + last;
        progressText.setText(text);

        String name = myPatient.getPatient_f_name() + " " + myPatient.getPatient_l_name();
        String dateString = "Registered on " + new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date(regDate));

        patientName.setText(name);
        patientRegDate.setText(dateString);

        String status = myPatient.getCurrent_status();
        status = status.substring(0, 1).toUpperCase() + status.substring(1).toLowerCase();

        statusTxt.setText(status);
    }

    @Override
    public void onResume() {
        super.onResume();

        check_pending();
        update_progress();
        get_covid_stats();

        new GetPrescriptions().execute();
        new CheckMorningTemp().execute();

    }

    private void check_pending() {
        if (myPatient.pending == 1) {
            String warning_text;

            if (myPatient.patient_hcw_approved <= 0) {
                warning_text = "You are required to visit the nearest health care facility urgently for treatment. " +
                        "Please make private arrangements to seek treatment or call the emergency line 719 for assistance.";
                warning_dialog(getContext(), R.layout.general_dialog, "Severe Symptoms Detected", warning_text, R.drawable.ic_error_black_24dp, true);

            }

        }
    }

    public void get_patient_data(final int patient_id) {

        String url = String.format(Locale.getDefault(), "https://easycareapp.000webhostapp.com/api/patient/%d", patient_id);


        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {
                stopLoader();


                int patient_registered = -1;

                for (int i = 0; i < response.length(); i++) {
                    JSONObject jsonobject = null;

                    try {
                        jsonobject = response.getJSONObject(i);

                        String patient_status = jsonobject.getString("patient_current_status");

                        if (patient_status.equalsIgnoreCase("Admitted") || patient_status.equalsIgnoreCase("Discharged")) {
                            SharedPreferenceManager.getInstance(getContext()).logout();

                            Intent intent = new Intent(getContext(), MainActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                            startActivity(intent);
                        } else {

                            Patient patient = new Patient(jsonobject.getInt("patient_id"), jsonobject.getString("patient_f_name"),
                                    jsonobject.getString("patient_l_name"), jsonobject.getString("patient_email"),
                                    jsonobject.getString("patient_phone_code"), jsonobject.getString("patient_phone_num"),
                                    jsonobject.getString("patient_dob"), null,
                                    jsonobject.getString("patient_current_status"), jsonobject.getInt("patient_hcw_approved"),
                                    PrescriptionsFragment.sqlDate_to_Long(jsonobject.getString("patient_date_registered")),
                                    null, null, jsonobject.getInt("patient_pending"));

                            // refresh user profile
                            SharedPreferenceManager.getInstance(getContext()).userLogin(patient);

                            Boolean email_notifications = jsonobject.getInt("email_notifications") == 1;
                            Boolean sms_notifications = jsonobject.getInt("sms_notifications") == 1;


                            myPatient = patient;
                            update_progress();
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
        }) {

            /**
             * Passing some request headers
             */
            @Override
            public Map<String, String> getHeaders() {
                HashMap<String, String> headers = new HashMap<String, String>();
                //headers.put("Content-Type", "application/json");
                headers.put("Accept", "application/json");
                return headers;
            }
        };

        MySingleton.getInstance(getContext()).addToRequestQueue(request);
        startLoader();

    }

    public void get_covid_stats() {

        String url = "https://corona.lmao.ninja/v2/countries/ke?yesterday=true&strict=true&query%20=";


        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {

                JSONObject jsonobject = response;

                Log.d("corona", String.valueOf(response));

                try {
                    int totalCases = jsonobject.getInt("cases");
                    int todayCases = jsonobject.getInt("todayCases");
                    int totalDeaths = jsonobject.getInt("deaths");
                    int todayDeaths = jsonobject.getInt("todayDeaths");
                    int totalRecoveries = jsonobject.getInt("recovered");
                    int todayRecoveries = jsonobject.getInt("todayRecovered");

                    totalCasesTxt.setText(NumberFormat.getNumberInstance(Locale.US).format(totalCases));
                    todayCasesTxt.setText(NumberFormat.getNumberInstance(Locale.US).format(todayCases));
                    totalDeathsTxt.setText(NumberFormat.getNumberInstance(Locale.US).format(totalDeaths));
                    todayDeathsTxt.setText(NumberFormat.getNumberInstance(Locale.US).format(todayDeaths));
                    totalRecoveriesTxt.setText(NumberFormat.getNumberInstance(Locale.US).format(totalRecoveries));
                    todayRecoveriesTxt.setText(NumberFormat.getNumberInstance(Locale.US).format(todayRecoveries));


                } catch (JSONException e) {
                    e.printStackTrace();
                }


            }


        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                String errMsg = "Unknown error.";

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
        }) {

            /**
             * Passing some request headers
             */
            @Override
            public Map<String, String> getHeaders() {
                HashMap<String, String> headers = new HashMap<String, String>();
                //headers.put("Content-Type", "application/json");
                headers.put("Accept", "*/*");
                return headers;
            }
        };

        MySingleton.getInstance(getContext()).addToRequestQueue(request);
    }

    private void check_morning_temperature() throws ParseException {
        Date date = Calendar.getInstance().getTime();

        String string = "12:00:00"; //TODO: change back to noon
        Calendar noon = Calendar.getInstance();
        noon.set(Calendar.HOUR_OF_DAY, 12);
        noon.set(Calendar.MINUTE, 0);

        Log.d("noon", String.valueOf(noon.getTime()));
        Log.d("date", String.valueOf(date));

        if (date.after(noon.getTime())) {
            if (myDBHelper == null) {
                myDBHelper = new MyDBHelper(getContext());
            }

            if (hbcDB == null) {
                hbcDB = myDBHelper.getWritableDatabase();
            }

            Cursor cursor = hbcDB.rawQuery("SELECT * FROM " + MyDBHelper.SYMPTOMS_TABLE_NAME + " WHERE deleted = 0 AND date(datetime(date_captured / 1000 , 'unixepoch')) = date('now') LIMIT 1", null);

            if (cursor.moveToFirst()) {
                double morningTemp = cursor.getDouble(cursor.getColumnIndex("morning_temperature_reading"));
                SYMPTOM_ENTRY = cursor.getInt(cursor.getColumnIndex("_id"));

                if (morningTemp <= 0) { //TODO:Change back to <=0
                    //show alert
                    temperatureWidget.setVisibility(View.VISIBLE);
                } else {
                    temperatureWidget.setVisibility(View.GONE);
                }
            } else {
                temperatureWidget.setVisibility(View.VISIBLE);
            }

            cursor.close();

        }
    }

    private class CheckMorningTemp extends AsyncTask<Void, Void, String[]> {

        double morningTemp;
        Date date;
        String string;
        Calendar noon;
        Cursor cursor;

        @Override
        protected void onPreExecute() {
            date = Calendar.getInstance().getTime();

            string = "12:00:00"; //TODO: change back to noon
            noon = Calendar.getInstance();
            noon.set(Calendar.HOUR_OF_DAY, 12);
            noon.set(Calendar.MINUTE, 0);
        }

        @Override
        protected String[] doInBackground(Void... voids) {

            if (date.after(noon.getTime())) {
                if (myDBHelper == null) {
                    myDBHelper = new MyDBHelper(getContext());
                }

                if (hbcDB == null) {
                    hbcDB = myDBHelper.getWritableDatabase();
                }

                cursor = hbcDB.rawQuery("SELECT * FROM " + MyDBHelper.SYMPTOMS_TABLE_NAME + " WHERE deleted = 0 AND date(datetime(date_captured / 1000 , 'unixepoch')) = date('now') LIMIT 1", null);

                if (cursor.moveToFirst()) {
                    morningTemp = cursor.getDouble(cursor.getColumnIndex("morning_temperature_reading"));
                    SYMPTOM_ENTRY = cursor.getInt(cursor.getColumnIndex("_id"));
                }
            }
            return new String[0];
        }

        @Override
        protected void onPostExecute(String[] strings) {

            Calendar deadline = Calendar.getInstance();
            deadline.set(Calendar.HOUR_OF_DAY, 16);
            deadline.set(Calendar.MINUTE, 0);

            if (LAST_SUBMIT <= 0 && date.after(deadline.getTime())) {
                monitoringWidget.setVisibility(View.VISIBLE);

            } else if (LAST_SUBMIT > 0) {
                Long last_submit = LAST_SUBMIT;

                Long interval = System.currentTimeMillis() - last_submit;
                int hours_elapsed = (int) TimeUnit.MILLISECONDS.toHours(interval);


                if (!DateUtils.isToday(last_submit) && hours_elapsed >= 8 && date.after(deadline.getTime())) {
                    monitoringWidget.setVisibility(View.VISIBLE);
                } else {
                    monitoringWidget.setVisibility(View.GONE);
                }
            } else if (date.after(noon.getTime())) {
                if (cursor.getCount() > 0) {
                    if (morningTemp <= 0) { //TODO:Change back to <=0
                        //show alert
                        temperatureWidget.setVisibility(View.VISIBLE);
                    } else {
                        temperatureWidget.setVisibility(View.GONE);
                    }
                } else {
                    temperatureWidget.setVisibility(View.VISIBLE);
                }
                cursor.close();
            } else {
                monitoringWidget.setVisibility(View.GONE);
                temperatureWidget.setVisibility(View.GONE);
            }
        }
    }

    private void startLoader() {
        swipeRefreshLayout.setRefreshing(true);
    }

    private void stopLoader() {
        swipeRefreshLayout.setRefreshing(false);
    }

    public void showTemperatureDialog(final Context context) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Enter Your Morning Temperature Reading");

        // Set up the input
        final EditText input = new EditText(context);
        // Specify the type of input expected; this, for example, sets the input as a password, and will mask the text
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        builder.setView(input);

        // Set up the buttons
        builder.setPositiveButton("Save", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String m_Text = input.getText().toString();

                if (!TextUtils.isEmpty(m_Text)) {
                    ContentValues contentValues = new ContentValues();
                    contentValues.put("morning_temperature_reading", m_Text);

                    if (SYMPTOM_ENTRY > 0) {
                        hbcDB.update(MyDBHelper.SYMPTOMS_TABLE_NAME, contentValues, "_id = " + SYMPTOM_ENTRY, null);
                    } else {
                        contentValues.put("morning_temperature_reading", m_Text);
                        contentValues.put("date_captured", System.currentTimeMillis());

                        hbcDB.insert(MyDBHelper.SYMPTOMS_TABLE_NAME, null, contentValues);

                        Cursor cursor = hbcDB.rawQuery("SELECT * FROM " + MyDBHelper.SYMPTOMS_TABLE_NAME + " WHERE deleted = 0", null);

                        if (cursor.moveToLast()) {
                            SYMPTOM_ENTRY = cursor.getInt(cursor.getColumnIndex("_id"));
                        }
                        cursor.close();
                    }

                    temperatureWidget.setVisibility(View.GONE);
                    Toast.makeText(context, "Temperature saved successfully.", Toast.LENGTH_SHORT).show();

                    /*try {
                        check_morning_temperature();
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }*/

                    dialog.cancel();
                }


            }
        });
        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });

        builder.show();
    }

    public boolean checkPermission(String permission, int requestCode) { //Function to check if given permission is granted
        if (ContextCompat.checkSelfPermission(getContext(), permission)
                == PackageManager.PERMISSION_DENIED) {

            // Requesting the permission
            requestPermissions(new String[]{permission}, requestCode);

            return false;
        }

        return true;
    }

    private void request_location() {
        if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            // make the device update its location
            locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, LOCATION_REFRESH_TIME, LOCATION_REFRESH_DISTANCE, locationListener);

        } else {
            checkPermission(Manifest.permission.ACCESS_FINE_LOCATION, PERMISSION_FINE_LOCATION_CODE);
        }
    }

    private void post_location(String coordinates) {
        final HashMap<String, String> mylocation = new HashMap<>();

        Patient myPatient = SharedPreferenceManager.getInstance(getContext()).getPatient();
        Log.d("myCurrLocation", myPatient.getPatient_geolocation());

        mylocation.put("geolocation", myPatient.getPatient_geolocation());

        String url = "https://easycareapp.000webhostapp.com/api/location";

        url += "/" + myPatient.getPatient_id();

        StringRequest request = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                //stopLoader();

                Log.d("response__", String.valueOf(response));
                //Toast.makeText(getActivity(), "Location posted successfully.", Toast.LENGTH_SHORT).show();

            }


        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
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
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<String, String>();
                //headers.put("Content-Type", "application/json");
                return headers;
            }

            @Override
            protected Map<String, String> getParams() {
                return mylocation;
            }
        };

        MySingleton.getInstance(getContext()).addToRequestQueue(request);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        switch (requestCode) {
            case PERMISSION_FINE_LOCATION_CODE:
                if (grantResults.length > 0
                        && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    request_location();
                }
                break;

            default:
                break;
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
        confirmButton.setVisibility(View.GONE);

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

    private class GetPrescriptions extends AsyncTask<Void, Void, String[]> {

        ArrayList<Long> active = new ArrayList<>();

        @Override
        protected String[] doInBackground(Void... voids) {
            if (myDBHelper == null) {
                myDBHelper = new MyDBHelper(getContext());
            }

            if (hbcDB == null) {
                hbcDB = myDBHelper.getWritableDatabase();
            }

            Cursor cursor = hbcDB.rawQuery("SELECT * FROM " + MyDBHelper.PRESCRIPTIONS_TABLE_NAME + " WHERE deleted = 0", null);


            while (cursor.moveToNext()) {
                int duration = cursor.getInt(cursor.getColumnIndex("prescription_duration"));
                long prescriptionDate = cursor.getLong(cursor.getColumnIndex("prescription_date"));

                Date nowDate = Calendar.getInstance().getTime();
                long days_elapsed = TimeUnit.MILLISECONDS.toDays(nowDate.getTime() - prescriptionDate);
                int days_left = (int) (duration - days_elapsed);

                if (days_left > 0) {
                    active.add(prescriptionDate);
                }
            }

            cursor.close();
            return new String[0];
        }

        @Override
        protected void onPostExecute(String[] strings) {
            if (active.size() > 0) {
                prescriptionWidget.setVisibility(View.VISIBLE);
                prescriptionNumTxt.setText(String.valueOf(active.size()));
            } else {
                prescriptionWidget.setVisibility(View.GONE);
            }
        }
    }
}