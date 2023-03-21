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
 * Use the {@link AllContactsFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class AllContactsFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private MyDBHelper myDBHelper;
    private SQLiteDatabase hbcDB;

    private ArrayList<MyContact> list;
    private ContactListAdapter contactListAdapter;
    private SwipeRefreshLayout swipeRefreshLayout;

    private ArrayList<HashMap<String, String>> pending_contacts = new ArrayList<>();

    private int ERROR_COUNT = 0;
    private int LOOP_COUNT = 0;

    public AllContactsFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment AllContactsFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static AllContactsFragment newInstance(String param1, String param2) {
        AllContactsFragment fragment = new AllContactsFragment();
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
            String mParam1 = getArguments().getString(ARG_PARAM1);
            String mParam2 = getArguments().getString(ARG_PARAM2);
        }

        if (myDBHelper == null) {
            myDBHelper = new MyDBHelper(getContext());
        }

        if (hbcDB == null) {
            hbcDB = myDBHelper.getWritableDatabase();
        }

        list = new ArrayList<>();

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_all_contacts, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ListView listView = getView().findViewById(R.id.contacts_list);
        listView.setEmptyView(getView().findViewById(R.id.empty_list));

        FloatingActionButton newContactBtn = getView().findViewById(R.id.fab);
        newContactBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Navigation.findNavController(v).navigate(R.id.action_allContactsFragment2_to_addContactsFragment);
            }
        });

        contactListAdapter = new ContactListAdapter(getContext(), R.layout.contact_list_layout, list);
        listView.setAdapter(contactListAdapter);

        swipeRefreshLayout = getView().findViewById(R.id.refresh_contacts);
        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {

                if (!pending_contacts.isEmpty()) {
                    post_pending_contacts();
                } else {
                    swipeRefreshLayout.setRefreshing(false);
                }
            }
        });

        new LoadContacts().execute();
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

    @Override
    public void onResume() {
        super.onResume();
        //new LoadContacts().execute();
    }

    public class MyContact {

        int contact_id, synced;

        public int getContact_id() {
            return contact_id;
        }

        public int getSynced() {
            return synced;
        }

        public String getContact_name() {
            return contact_name;
        }

        public String getContact_phone() {
            return contact_phone;
        }

        public String getContact_email() {
            return contact_email;
        }

        public String getPlace_of_contact() {
            return place_of_contact;
        }

        public Long getDate_of_contact() {
            return date_of_contact;
        }

        public Long getDate_created() {
            return date_created;
        }

        String contact_name, contact_phone, contact_email, place_of_contact;
        Long date_of_contact, date_created;
    }

    private class LoadContacts extends AsyncTask<Void, Void, String[]> {

        @Override
        protected void onPreExecute() {
            list.clear();
            pending_contacts.clear();
            ERROR_COUNT = 0;
        }

        @Override
        protected String[] doInBackground(Void... voids) {
            Cursor cursor = hbcDB.rawQuery("SELECT * FROM " + MyDBHelper.CONTACTS_TABLE_NAME + " WHERE deleted = 0 ORDER BY _id DESC", null);

            while (cursor.moveToNext()) {
                MyContact contact = new MyContact();

                contact.contact_email = cursor.getString(cursor.getColumnIndex("contact_email"));
                contact.contact_id = cursor.getInt(cursor.getColumnIndex("_id"));
                contact.contact_name = cursor.getString(cursor.getColumnIndex("contact_name"));
                contact.contact_phone = cursor.getString(cursor.getColumnIndex("contact_phone"));
                contact.date_of_contact = cursor.getLong(cursor.getColumnIndex("date_of_contact"));
                contact.place_of_contact = cursor.getString(cursor.getColumnIndex("place_of_contact"));
                contact.date_created = cursor.getLong(cursor.getColumnIndex("date_created"));
                contact.synced = cursor.getInt(cursor.getColumnIndex("synced"));

                if (contact.synced == 0) {
                    HashMap<String, String> hashMap = new HashMap<>();

                    hashMap.put("contact_name", contact.contact_name);
                    hashMap.put("contact_phone", contact.contact_phone);
                    hashMap.put("place_of_contact", contact.place_of_contact);
                    hashMap.put("contact_email", contact.contact_email);
                    hashMap.put("_id", String.valueOf(contact.contact_id));

                    Date date = new Date(contact.date_of_contact);
                    SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
                    formatter.setTimeZone(TimeZone.getDefault());
                    String formattedDate = formatter.format(date);

                    hashMap.put("date_of_contact", formattedDate);

                    pending_contacts.add(hashMap);

                    ERROR_COUNT++;
                }

                list.add(contact);
            }

            cursor.close();


            return new String[0];
        }

        @Override
        protected void onPostExecute(String[] strings) {
            contactListAdapter.notifyDataSetChanged();

            if (ERROR_COUNT > 0) {
                post_pending_contacts();
            }
        }
    }

    private void post_pending_contacts() {


        String url = "https://easycareapp.000webhostapp.com/api/contacts";

        Patient myPatient = SharedPreferenceManager.getInstance(getContext()).getPatient();

        url += "/" + myPatient.getPatient_id();

        StringRequest request = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {

                int id = Integer.parseInt((pending_contacts.get(LOOP_COUNT)).get("_id"));
                new Mark_synced(id).execute();

                LOOP_COUNT++;

                if (LOOP_COUNT < pending_contacts.size() && !pending_contacts.isEmpty()) {
                    post_pending_contacts();
                } else {
                    swipeRefreshLayout.setRefreshing(false);
                    Toast.makeText(getActivity(), "All contacts submitted successfully.", Toast.LENGTH_SHORT).show();

                    ERROR_COUNT = 0;
                    pending_contacts.clear();
                    LOOP_COUNT = 0;

                    new LoadContacts().execute();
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

                Toast.makeText(getActivity(), ERROR_COUNT + " contacts could not be submitted. Check your internet connection and refresh.", Toast.LENGTH_LONG).show();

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
                return pending_contacts.get(LOOP_COUNT);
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

        int contact_id;

        public Mark_synced(int contact_id) {
            this.contact_id = contact_id;
        }


        @Override
        protected String[] doInBackground(Void... voids) {
            if (contact_id > 0) {
                if (myDBHelper == null) {
                    myDBHelper = new MyDBHelper(getContext());
                }

                if (hbcDB == null) {
                    hbcDB = myDBHelper.getWritableDatabase();
                }

                ContentValues contentValues = new ContentValues();
                contentValues.put("synced", 1);
                contentValues.put("date_synced", System.currentTimeMillis());

                hbcDB.update(MyDBHelper.CONTACTS_TABLE_NAME, contentValues, "_id = " + contact_id, null);

            }

            return new String[0];
        }

        @Override
        protected void onPostExecute(String[] strings) {

        }
    }
}