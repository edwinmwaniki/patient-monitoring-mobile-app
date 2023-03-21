package com.edwin.hbc;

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

import com.android.volley.NetworkError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;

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
import java.util.concurrent.TimeUnit;

import static com.edwin.hbc.PrescriptionDetailsFragment.getNotification;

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

        //new Load_list().execute();
        get_prescriptions();
    }

    private void get_prescriptions() {
        String url = "https://easycareapp.000webhostapp.com/api/prescriptions";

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

                new Load_list().execute();


            }
        }) {

            /**
             * Passing some request headers
             */
            @Override
            public Map<String, String> getHeaders() {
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

                int prescription_id = 0;
                boolean initial_reminder_set = false;

                Cursor cursor_ = hbcDB.rawQuery("SELECT * FROM " + MyDBHelper.PRESCRIPTIONS_TABLE_NAME + " WHERE deleted = 0 AND server_id = " + prescription.getServer_id(), null);

                if (cursor_.moveToFirst()) {
                    prescription_id = cursor_.getInt(cursor_.getColumnIndex("prescription_id"));
                    hbcDB.update(MyDBHelper.PRESCRIPTIONS_TABLE_NAME, contentValues, "prescription_id = " + prescription_id, null);
                    initial_reminder_set = true;
                } else {
                    hbcDB.insert(MyDBHelper.PRESCRIPTIONS_TABLE_NAME, null, contentValues);

                    Cursor tmp_cursor = hbcDB.rawQuery("SELECT * FROM " + MyDBHelper.PRESCRIPTIONS_TABLE_NAME + " WHERE deleted = 0", null);
                    tmp_cursor.moveToLast();
                    prescription_id = tmp_cursor.getInt(tmp_cursor.getColumnIndex("prescription_id"));
                    tmp_cursor.close();
                }
                cursor_.close();

                if (!initial_reminder_set) {
                    //create default notifications
                    Calendar calendar = Calendar.getInstance();
                    calendar.set(Calendar.HOUR_OF_DAY, 8);
                    calendar.set(Calendar.MINUTE, 0);


                    Date nowDate = Calendar.getInstance().getTime();
                    long days_elapsed = TimeUnit.MILLISECONDS.toDays(nowDate.getTime() - prescription.getPrescription_date());
                    int days_left = (int) (prescription.getPrescription_duration() - days_elapsed);

                    scheduleNotification(getContext(), getNotification("Medication Reminder",
                            "Remember to take " + prescription.getPrescription_dosage() + " of "
                                    + prescription.getDrug_remedy_name(), getContext()), calendar, days_left, prescription_id);


                    if (prescription.getPrescription_frequency() == 2 || prescription.getPrescription_frequency() == 3) {
                        calendar.set(Calendar.HOUR_OF_DAY, 20);
                        calendar.set(Calendar.MINUTE, 0);

                        scheduleNotification(getContext(), getNotification("Medication Reminder",
                                "Remember to take " + prescription.getPrescription_dosage() + " of "
                                        + prescription.getDrug_remedy_name(), getContext()), calendar, days_left, prescription_id);

                        if (prescription.getPrescription_frequency() == 3) {
                            calendar.set(Calendar.HOUR_OF_DAY, 14);
                            calendar.set(Calendar.MINUTE, 0);

                            scheduleNotification(getContext(), getNotification("Medication Reminder",
                                    "Remember to take " + prescription.getPrescription_dosage() + " of "
                                            + prescription.getDrug_remedy_name(), getContext()), calendar, days_left, prescription_id);
                        }
                    }
                }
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

    private void scheduleNotification(Context context, Notification notification, Calendar time, int daysLeft, int prescription_id) {
        Intent notificationIntent = new Intent(context, MyNotificationPublisher.class);
        notificationIntent.putExtra(MyNotificationPublisher.NOTIFICATION_ID, 1);
        notificationIntent.putExtra(MyNotificationPublisher.NOTIFICATION, notification);
        PendingIntent pendingIntent;

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        assert alarmManager != null;

        Calendar calendarToSchedule = Calendar.getInstance();
        Calendar currentCalendar = Calendar.getInstance();
        calendarToSchedule.setTimeInMillis(System.currentTimeMillis());
        calendarToSchedule.clear();

        int parent_notification_id = 0;
        int parent_counter = 0;

        for (int c = 0; c < daysLeft; c++) {
            currentCalendar.add(Calendar.DATE, c);

            //.Set(Year, Month, Day, Hour, Minutes, Seconds);
            calendarToSchedule.set(currentCalendar.get(Calendar.YEAR), currentCalendar.get(Calendar.MONTH),
                    currentCalendar.get(Calendar.DAY_OF_MONTH), time.get(Calendar.HOUR_OF_DAY),
                    time.get(Calendar.MINUTE), 0);

            String code = prescription_id + "" + calendarToSchedule.get(Calendar.DAY_OF_YEAR) + ""
                    + "" + calendarToSchedule.get(Calendar.HOUR_OF_DAY) + "" + calendarToSchedule.get(Calendar.MINUTE);
            int _code = Integer.parseInt(code);
            pendingIntent = PendingIntent.getBroadcast(context, _code, notificationIntent, PendingIntent.FLAG_UPDATE_CURRENT);

            Long reminderDateTimeInMilliseconds = calendarToSchedule.getTimeInMillis();
            Log.d("time_millis", String.valueOf(reminderDateTimeInMilliseconds));
            Log.d("curr_time_millis", String.valueOf(System.currentTimeMillis()));

            if (System.currentTimeMillis() < reminderDateTimeInMilliseconds) {

                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {

                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminderDateTimeInMilliseconds, pendingIntent);
                } else {

                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, reminderDateTimeInMilliseconds, pendingIntent);
                }

                save_notification(reminderDateTimeInMilliseconds, _code, prescription_id, parent_notification_id);

                if (parent_counter == 0) {
                    parent_notification_id = _code;
                }

                parent_counter++;
            }
        }
    }

    private void save_notification(Long time, int ID, int prescription_id, int parent_notification_id) {
        Calendar calendar = Calendar.getInstance();

        ContentValues contentValuesOne = new ContentValues();
        contentValuesOne.put("prescription_id", prescription_id);
        contentValuesOne.put("reminder_time", time);
        contentValuesOne.put("notification_id", ID);
        contentValuesOne.put("parent_notification_id", parent_notification_id);
        contentValuesOne.put("last_update", calendar.getTimeInMillis());

        if (myDBHelper == null) {
            myDBHelper = new MyDBHelper(getContext());
        }

        if (hbcDB == null) {
            hbcDB = myDBHelper.getWritableDatabase();
        }

        hbcDB.insert(MyDBHelper.REMINDERS_TABLE_NAME, null, contentValuesOne);
    }


    @Override
    public void onResume() {
        super.onResume();
        //new Load_list().execute();
        get_prescriptions();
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