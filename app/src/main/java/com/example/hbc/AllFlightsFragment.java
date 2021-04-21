package com.example.hbc;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.TextView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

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

                flightArrayList.add(flight);
            }

            cursor.close();


            return new String[0];
        }

        @Override
        protected void onPostExecute(String[] strings) {
            flightListAdapter.notifyDataSetChanged();
        }
    }
}