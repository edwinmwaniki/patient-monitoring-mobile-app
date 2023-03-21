package com.edwin.hbc;

import android.app.Activity;
import android.app.DatePickerDialog;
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
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import static com.edwin.hbc.FlightFragment.getViewsByTag;
import static com.edwin.hbc.FlightFragment.isNumeric;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link AddFlightsFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class AddFlightsFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private ArrayList<View> requiredFields;
    private Button submitBtn;

    private HashMap<String, String> flight_details = new HashMap<>();
    ContentValues myContentValues = new ContentValues();

    private LinearLayout progress;
    private EditText date_of_arrival;
    private EditText seatNumTxt;

    final Calendar myCalendar = Calendar.getInstance();

    SQLiteDatabase hbcDB;
    MyDBHelper myDBHelper;

    private int FLIGHT_ID = 0;

    public AddFlightsFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment AddFlightsFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static AddFlightsFragment newInstance(String param1, String param2) {
        AddFlightsFragment fragment = new AddFlightsFragment();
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
        return inflater.inflate(R.layout.fragment_add_flights, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        LinearLayout flights = getView().findViewById(R.id.flights_form);

        requiredFields = getViewsByTag(flights, "required");

        date_of_arrival = getView().findViewById(R.id.arrival_date);
        progress = getView().findViewById(R.id.progress_container);

        seatNumTxt = getView().findViewById(R.id.seat_number);

        final DatePickerDialog.OnDateSetListener date = new DatePickerDialog.OnDateSetListener() {

            @Override
            public void onDateSet(DatePicker view, int year, int monthOfYear,
                                  int dayOfMonth) {
                // TODO Auto-generated method stub
                myCalendar.set(Calendar.YEAR, year);
                myCalendar.set(Calendar.MONTH, monthOfYear);
                myCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                updateLabel();
            }
        };

        date_of_arrival.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                Calendar calendar = Calendar.getInstance();
                calendar.add(Calendar.DAY_OF_YEAR, -14);

                DatePickerDialog datePickerDialog = new DatePickerDialog(getContext(), date, myCalendar
                        .get(Calendar.YEAR), myCalendar.get(Calendar.MONTH),
                        myCalendar.get(Calendar.DAY_OF_MONTH));
                datePickerDialog.getDatePicker().setMaxDate(new Date().getTime());
                datePickerDialog.getDatePicker().setMinDate(calendar.getTimeInMillis());
                datePickerDialog.show();
            }
        });

        submitBtn = getView().findViewById(R.id.submit_btn);
        submitBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validate_form() && validate_seat_number()) {
                    get_form_data();
                } else {
                    Toast.makeText(getActivity(), "Please complete all the required fields correctly.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private boolean validate_form() {
        boolean formComplete = true;

        for (View myView : requiredFields) {
            if (myView instanceof EditText && TextUtils.isEmpty(((EditText) myView).getText())) {
                ((EditText) myView).setError("This field is required.");
                myView.requestFocus();
                formComplete = false;
            }
        }

        return formComplete;
    }

    private boolean validate_seat_number() {
        boolean formComplete = true;

        String seat_number = seatNumTxt.getText().toString();

        if (!seat_number.substring(seat_number.length() - 1).matches("[A-Za-z]+") || !isNumeric(seat_number.substring(0, (seat_number.length() - 1)))) {
            seatNumTxt.setError("Please enter a valid seat number e.g. 19C");
            seatNumTxt.requestFocus();
            formComplete = false;
        } else {
            seatNumTxt.setError("");
        }

        return formComplete;
    }

    private void updateLabel() {
        String myFormat = "dd/MM/yyyy"; //In which you need put here
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);

        date_of_arrival.setText(sdf.format(myCalendar.getTime()));
    }

    private void post_flight() {

        String url = "https://easycareapp.000webhostapp.com/api/flights";

        Patient myPatient = SharedPreferenceManager.getInstance(getContext()).getPatient();

        url += "/" + myPatient.getPatient_id();

        StringRequest request = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                stopLoader();

                Log.d("response__", String.valueOf(response));
                Toast.makeText(getActivity(), "Flight information posted successfully.", Toast.LENGTH_SHORT).show();

                new Mark_synced().execute();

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

                getActivity().onBackPressed();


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
                Log.d("reqObj", String.valueOf(flight_details));
                return flight_details;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(
                0,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        MySingleton.getInstance(getContext()).addToRequestQueue(request);
        startLoader();
    }

    private class Mark_synced extends AsyncTask<Void, Void, String[]> {

        @Override
        protected String[] doInBackground(Void... voids) {
            if (FLIGHT_ID > 0) {
                if (myDBHelper == null) {
                    myDBHelper = new MyDBHelper(getContext());
                }

                if (hbcDB == null) {
                    hbcDB = myDBHelper.getWritableDatabase();
                }

                ContentValues contentValues = new ContentValues();
                contentValues.put("synced", 1);
                contentValues.put("date_synced", System.currentTimeMillis());

                hbcDB.update(MyDBHelper.FLIGHTS_TABLE_NAME, contentValues, "_id = " + FLIGHT_ID, null);

            }

            return new String[0];
        }

        @Override
        protected void onPostExecute(String[] strings) {
            getActivity().onBackPressed();
        }
    }

    private void get_form_data() {
        ArrayList<View> allFields = new ArrayList<>();
        allFields.addAll(requiredFields);

        for (View myView : allFields) {
            if (myView instanceof EditText) {
                flight_details.put(myView.getResources().getResourceEntryName(myView.getId()), ((EditText) myView).getText().toString());
                myContentValues.put(myView.getResources().getResourceEntryName(myView.getId()), ((EditText) myView).getText().toString());
            }
        }

        Date date = Calendar.getInstance().getTime();
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String strDate = dateFormat.format(date);

        flight_details.put("date_created", strDate);
        myContentValues.put("date_created", date.getTime());

        DateFormat dateFormat2 = new SimpleDateFormat("dd/MM/yyyy");
        DateFormat dateFormat3 = new SimpleDateFormat("yyyy-MM-dd");
        Date dateOfArrival;
        try {
            dateOfArrival = dateFormat2.parse(flight_details.get("arrival_date") + "T00:00:00Z");
            flight_details.put("arrival_date", dateFormat3.format(dateOfArrival));
            myContentValues.put("arrival_date", dateOfArrival.getTime());
        } catch (ParseException e) {
            e.printStackTrace();
        }

        new Save_to_DB().execute();
    }

    private class Save_to_DB extends AsyncTask<Void, Void, String[]> {

        @Override
        protected String[] doInBackground(Void... voids) {
            if (FLIGHT_ID <= 0) {
                if (myDBHelper == null) {
                    myDBHelper = new MyDBHelper(getContext());
                }

                if (hbcDB == null) {
                    hbcDB = myDBHelper.getWritableDatabase();
                }

                hbcDB.insert(MyDBHelper.FLIGHTS_TABLE_NAME, null, myContentValues);

                Cursor tmp_cursor = hbcDB.rawQuery("SELECT * FROM " + MyDBHelper.FLIGHTS_TABLE_NAME + " WHERE deleted = 0", null);
                tmp_cursor.moveToLast();
                FLIGHT_ID = tmp_cursor.getInt(tmp_cursor.getColumnIndex("_id"));
                tmp_cursor.close();
            }

            return new String[0];
        }

        @Override
        protected void onPostExecute(String[] strings) {
            post_flight();
        }
    }

    private void startLoader() {
        progress.setVisibility(View.VISIBLE);
        minimise_keyboard(getActivity());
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

    @Override
    public void onDestroy() {
        super.onDestroy();

        if (hbcDB != null) {
            if (hbcDB.isOpen()) {
                hbcDB.close();
            }
        }
    }
}