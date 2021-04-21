package com.example.hbc;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.PendingIntent;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.os.SystemClock;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link PrescriptionsFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class PrescriptionsFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private ListView listView;
    private TextView emptyList;

    private MyDBHelper myDBHelper;
    private SQLiteDatabase hbcDB;

    private SwipeRefreshLayout swipeRefreshLayout;

    private LinearLayout progress;

    private ArrayList<MyPrescription> myPrescriptionArrayList;
    private PrescriptionListAdapter prescriptionListAdapter;


    public PrescriptionsFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment PrescriptionsFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static PrescriptionsFragment newInstance(String param1, String param2) {
        PrescriptionsFragment fragment = new PrescriptionsFragment();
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

        myPrescriptionArrayList = new ArrayList<>();
        prescriptionListAdapter = new PrescriptionListAdapter(getContext(), R.layout.prescription_list_layout, myPrescriptionArrayList);
        prescriptionListAdapter.notifyDataSetChanged();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_prescriptions, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        progress = getView().findViewById(R.id.progress_container);
        listView = getView().findViewById(R.id.prescriptions_list);
        emptyList = getView().findViewById(R.id.empty_list);
        swipeRefreshLayout = getView().findViewById(R.id.refresh);

        listView.setEmptyView(emptyList);
        listView.setAdapter(prescriptionListAdapter);

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                MyPrescription prescription = myPrescriptionArrayList.get(position);

                PrescriptionsFragmentDirections.ViewPrescriptionAction action = PrescriptionsFragmentDirections.viewPrescriptionAction(prescription.getPrescription_id(), prescription.getDrug_remedy_name());
                Navigation.findNavController(view).navigate(action);
            }
        });

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                get_prescriptions();
            }
        });

        new Load_list().execute();
    }

    private void get_prescriptions() {
        String url = "https://fa9b25fb319b.ngrok.io/api/prescriptions";

        Patient myPatient = SharedPreferenceManager.getInstance(getContext()).getPatient();

        url += "/" + myPatient.getPatient_id();

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {
                stopLoader();

                Log.d("respObj", String.valueOf(response));

                ArrayList<MyPrescription> arrayList = new ArrayList<>();

                for (int i = 0; i < response.length(); i++) {
                    JSONObject jsonobject = null;

                    try {
                        jsonobject = response.getJSONObject(i);
                        MyPrescription prescription = new MyPrescription();

                        prescription.server_id = jsonobject.getInt("prescription_id");
                        prescription.drug_remedy_name = jsonobject.getString("drug_remedy_name");
                        prescription.prescription_description = jsonobject.getString("prescription_description");
                        prescription.prescription_dosage = jsonobject.getString("prescription_dosage");
                        prescription.prescription_duration = jsonobject.getInt("prescription_duration");
                        prescription.prescription_frequency = jsonobject.getInt("prescription_frequency");
                        prescription.server_deleted = jsonobject.getInt("deleted");
                        prescription.prescription_date = sqlDate_to_Long(jsonobject.getString("prescription_date"));

                        arrayList.add(prescription);


                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                }

                new Save_prescriptions(arrayList).execute();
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
                headers.put("Accept", "application/json");
                return headers;
            }

        };

        MySingleton.getInstance(getContext()).addToRequestQueue(request);
        startLoader();
    }

    private void startLoader() {
        //progress.setVisibility(View.VISIBLE);
        swipeRefreshLayout.setRefreshing(true);
    }

    private void stopLoader() {
        //progress.setVisibility(View.GONE);
        swipeRefreshLayout.setRefreshing(false);
    }

    public class MyPrescription {
        public String getDrug_remedy_name() {
            return drug_remedy_name;
        }

        public String getPrescription_description() {
            return prescription_description;
        }

        public String getPrescription_dosage() {
            return prescription_dosage;
        }

        public int getPrescription_frequency() {
            return prescription_frequency;
        }

        public int getPrescription_duration() {
            return prescription_duration;
        }

        public int getServer_id() {
            return server_id;
        }

        public Long getPrescription_date() {
            return prescription_date;
        }

        public Long getLast_update() {
            return last_update;
        }

        String drug_remedy_name, prescription_description, prescription_dosage;
        int prescription_frequency;
        int prescription_duration;
        int server_id;

        public int getServer_deleted() {
            return server_deleted;
        }

        int server_deleted;

        public int getPrescription_id() {
            return prescription_id;
        }

        int prescription_id;
        Long prescription_date, last_update;
    }


    private class Save_prescriptions extends AsyncTask<Void, Void, String[]> {
        private ArrayList<MyPrescription> arrayList;

        public Save_prescriptions(ArrayList<MyPrescription> list) {
            this.arrayList = list;
        }

        @Override
        protected String[] doInBackground(Void... voids) {
            for (MyPrescription prescription : arrayList) {
                ContentValues contentValues = new ContentValues();

                contentValues.put("drug_remedy_name", prescription.getDrug_remedy_name());
                contentValues.put("prescription_description", prescription.getPrescription_description());
                contentValues.put("prescription_dosage", prescription.getPrescription_dosage());
                contentValues.put("prescription_frequency", prescription.getPrescription_frequency());
                contentValues.put("prescription_duration", prescription.getPrescription_duration());
                contentValues.put("server_id", prescription.getServer_id());
                contentValues.put("prescription_date", prescription.getPrescription_date());
                contentValues.put("deleted", prescription.getServer_deleted());

                Date date = Calendar.getInstance().getTime();
                contentValues.put("last_update", date.getTime());

                if (myDBHelper == null) {
                    myDBHelper = new MyDBHelper(getContext());
                }

                if (hbcDB == null) {
                    hbcDB = myDBHelper.getWritableDatabase();
                }

                Cursor cursor_ = hbcDB.rawQuery("SELECT * FROM " + MyDBHelper.PRESCRIPTIONS_TABLE_NAME + " WHERE deleted = 0 AND server_id = " + prescription.getServer_id(), null);
                if (cursor_.moveToFirst()) {
                    int prescription_id = cursor_.getInt(cursor_.getColumnIndex("prescription_id"));
                    hbcDB.update(MyDBHelper.PRESCRIPTIONS_TABLE_NAME, contentValues, "prescription_id = " + prescription_id, null);
                } else {
                    hbcDB.insert(MyDBHelper.PRESCRIPTIONS_TABLE_NAME, null, contentValues);
                }
                cursor_.close();
            }
            return new String[0];
        }

        @Override
        protected void onPostExecute(String[] strings) {
            new Load_list().execute();
        }
    }

    private class Load_list extends AsyncTask<Void, Void, String[]> {

        ArrayList<MyPrescription> myArrayList = new ArrayList<>();

        @Override
        protected void onPreExecute() {

        }

        @Override
        protected String[] doInBackground(Void... voids) {
            if (myDBHelper == null) {
                myDBHelper = new MyDBHelper(getContext());
            }

            if (hbcDB == null) {
                hbcDB = myDBHelper.getWritableDatabase();
            }

            Cursor cursor = hbcDB.rawQuery("SELECT * FROM " + MyDBHelper.PRESCRIPTIONS_TABLE_NAME + " WHERE deleted = 0", null);

            int delay = 10000;
            int i = 0;

            while (cursor.moveToNext()) {
                MyPrescription prescription = new MyPrescription();

                prescription.prescription_id = cursor.getInt(cursor.getColumnIndex("prescription_id"));
                prescription.prescription_date = cursor.getLong(cursor.getColumnIndex("prescription_date"));
                prescription.prescription_frequency = cursor.getInt(cursor.getColumnIndex("prescription_frequency"));
                prescription.prescription_duration = cursor.getInt(cursor.getColumnIndex("prescription_duration"));
                prescription.prescription_dosage = cursor.getString(cursor.getColumnIndex("prescription_dosage"));
                prescription.prescription_description = cursor.getString(cursor.getColumnIndex("prescription_description"));
                prescription.drug_remedy_name = cursor.getString(cursor.getColumnIndex("drug_remedy_name"));

                //myPrescriptionArrayList.add(prescription);
                myArrayList.add(prescription);

                //scheduleNotification(getNotification("Medication Reminder", "Remember to take " + prescription.prescription_dosage + " of " + prescription.drug_remedy_name), delay, ++i);

                delay += 5000;
            }

            cursor.close();

            return new String[0];
        }

        @Override
        protected void onPostExecute(String[] strings) {
            myPrescriptionArrayList.clear();
            myPrescriptionArrayList.addAll(myArrayList);
            prescriptionListAdapter.notifyDataSetChanged();
        }
    }

    public static long sqlDate_to_Long(String dateStr) {
        long timeLong = 0;

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        try {
            Date mDate = sdf.parse(dateStr);
            assert mDate != null;
            timeLong = mDate.getTime();
        } catch (ParseException e) {
            e.printStackTrace();
        }

        return timeLong;
    }


    @Override
    public void onResume() {
        super.onResume();
        new Load_list().execute();
    }
}