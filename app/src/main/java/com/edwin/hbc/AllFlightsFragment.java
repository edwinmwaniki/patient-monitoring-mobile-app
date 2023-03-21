package com.edwin.hbc;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link AllFlightsFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class AllFlightsFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private MyDBHelper myDBHelper;
    private SQLiteDatabase hbcDB;

    private FlightListAdapter flightListAdapter;
    private ListView listView;
    private ArrayList<MyFlight> flightArrayList;
    private FloatingActionButton newFlightBtn;
    private SwipeRefreshLayout swipeRefreshLayout;

    private ArrayList<HashMap<String, String>> pending_flights = new ArrayList<>();

    private int ERROR_COUNT = 0;
    private int LOOP_COUNT = 0;

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public AllFlightsFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment FlightsFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static AllFlightsFragment newInstance(String param1, String param2) {
        AllFlightsFragment fragment = new AllFlightsFragment();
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

        if (myDBHelper == null) {
            myDBHelper = new MyDBHelper(getContext());
        }

        if (hbcDB == null) {
            hbcDB = myDBHelper.getWritableDatabase();
        }

        flightArrayList = new ArrayList<>();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_all_flights, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        listView = getView().findViewById(R.id.flights_list);
        TextView emptyList = getView().findViewById(R.id.empty_list);

        listView.setEmptyView(emptyList);

        flightListAdapter = new FlightListAdapter(getContext(), R.layout.contact_list_layout, flightArrayList);
        listView.setAdapter(flightListAdapter);

        newFlightBtn = getView().findViewById(R.id.fab);
        newFlightBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Navigation.findNavController(v).navigate(R.id.action_allFlightsFragment_to_addFlightsFragment);
            }
        });

        swipeRefreshLayout = getView().findViewById(R.id.refresh_flights);
        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                if (!pending_flights.isEmpty()) {
                    post_pending_flights();
                } else {
                    swipeRefreshLayout.setRefreshing(false);
                }
            }
        });

        new LoadFlights().execute();
    }

    public class MyFlight {
        public int getFlight_id() {
            return flight_id;
        }

        public int getServer_id() {
            return server_id;
        }

        public int getDeleted() {
            return deleted;
        }

        public int getSynced() {
            return synced;
        }

        public String getFlight_number() {
            return flight_number;
        }

        public String getSeat_number() {
            return seat_number;
        }

        public String getAirline() {
            return airline;
        }

        public Long getArrival_date() {
            return arrival_date;
        }

        public Long getDate_created() {
            return date_created;
        }

        int flight_id;
        int server_id;
        int deleted;
        int synced;
        String flight_number, seat_number, airline;
        Long arrival_date, date_created;
    }

    private class LoadFlights extends AsyncTask<Void, Void, String[]> {

        @Override
        protected void onPreExecute() {
            flightArrayList.clear();
            pending_flights.clear();
            ERROR_COUNT = 0;
        }

        @Override
        protected String[] doInBackground(Void... voids) {
            Cursor cursor = hbcDB.rawQuery("SELECT * FROM " + MyDBHelper.FLIGHTS_TABLE_NAME + " WHERE deleted = 0 ORDER BY _id DESC", null);

            while (cursor.moveToNext()) {
                MyFlight flight = new MyFlight();

                flight.flight_id = cursor.getInt(cursor.getColumnIndex("_id"));
                flight.flight_number = cursor.getString(cursor.getColumnIndex("flight_number"));
                flight.seat_number = cursor.getString(cursor.getColumnIndex("seat_number"));
                flight.airline = cursor.getString(cursor.getColumnIndex("airline"));
                flight.arrival_date = cursor.getLong(cursor.getColumnIndex("arrival_date"));
                flight.date_created = cursor.getLong(cursor.getColumnIndex("date_created"));
                flight.server_id = cursor.getInt(cursor.getColumnIndex("server_id"));
                flight.synced = cursor.getInt(cursor.getColumnIndex("synced"));
                flight.deleted = cursor.getInt(cursor.getColumnIndex("deleted"));

                if (flight.synced == 0) {
                    HashMap<String, String> hashMap = new HashMap<>();

                    hashMap.put("flight_number", flight.flight_number);
                    hashMap.put("seat_number", flight.seat_number);
                    hashMap.put("airline", flight.airline);
                    hashMap.put("_id", String.valueOf(flight.flight_id));

                    Date date = new Date(flight.arrival_date);
                    SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
                    formatter.setTimeZone(TimeZone.getDefault());
                    String formattedDate = formatter.format(date);

                    hashMap.put("arrival_date", formattedDate);

                    pending_flights.add(hashMap);

                    ERROR_COUNT++;
                }

                flightArrayList.add(flight);
            }

            cursor.close();


            return new String[0];
        }

        @Override
        protected void onPostExecute(String[] strings) {
            flightListAdapter.notifyDataSetChanged();

            if (ERROR_COUNT > 0) {
                post_pending_flights();
            }
        }
    }

    private void post_pending_flights() {

        String url = "https://easycareapp.000webhostapp.com/api/flights";

        Patient myPatient = SharedPreferenceManager.getInstance(getContext()).getPatient();

        url += "/" + myPatient.getPatient_id();

        StringRequest request = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {

                int id = Integer.parseInt((pending_flights.get(LOOP_COUNT)).get("_id"));
                new Mark_synced(id).execute();

                LOOP_COUNT++;

                if (LOOP_COUNT < pending_flights.size() && !pending_flights.isEmpty()) {
                    post_pending_flights();
                } else {
                    swipeRefreshLayout.setRefreshing(false);
                    Toast.makeText(getActivity(), "All flights submitted successfully.", Toast.LENGTH_SHORT).show();

                    ERROR_COUNT = 0;
                    pending_flights.clear();
                    LOOP_COUNT = 0;

                    new LoadFlights().execute();
                }

            }


        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                swipeRefreshLayout.setRefreshing(false);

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

                Toast.makeText(getActivity(), ERROR_COUNT + " flights could not be submitted. Check your internet connection and refresh.", Toast.LENGTH_LONG).show();

                //getActivity().onBackPressed();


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
                return pending_flights.get(LOOP_COUNT);
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(
                0,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        MySingleton.getInstance(getContext()).addToRequestQueue(request);
        swipeRefreshLayout.setRefreshing(true);
    }

    private class Mark_synced extends AsyncTask<Void, Void, String[]> {

        int flight_id;

        public Mark_synced(int flight_id) {
            this.flight_id = flight_id;
        }


        @Override
        protected String[] doInBackground(Void... voids) {
            if (flight_id > 0) {
                if (myDBHelper == null) {
                    myDBHelper = new MyDBHelper(getContext());
                }

                if (hbcDB == null) {
                    hbcDB = myDBHelper.getWritableDatabase();
                }

                ContentValues contentValues = new ContentValues();
                contentValues.put("synced", 1);
                contentValues.put("date_synced", System.currentTimeMillis());

                hbcDB.update(MyDBHelper.FLIGHTS_TABLE_NAME, contentValues, "_id = " + flight_id, null);

            }

            return new String[0];
        }

        @Override
        protected void onPostExecute(String[] strings) {

        }
    }
}