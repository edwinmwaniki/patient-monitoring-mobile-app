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

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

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

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private MyDBHelper myDBHelper;
    private SQLiteDatabase hbcDB;

    private ListView listView;
    private ArrayList<MyContact> list;
    private ContactListAdapter contactListAdapter;
    private FloatingActionButton newContactBtn;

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
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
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

        listView = getView().findViewById(R.id.contacts_list);
        listView.setEmptyView(getView().findViewById(R.id.empty_list));

        newContactBtn = getView().findViewById(R.id.fab);
        newContactBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Navigation.findNavController(v).navigate(R.id.action_allContactsFragment2_to_addContactsFragment);
            }
        });

        contactListAdapter = new ContactListAdapter(getContext(), R.layout.contact_list_layout, list);
        listView.setAdapter(contactListAdapter);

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
        new LoadContacts().execute();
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

    private class LoadContacts extends AsyncTask<Void, Void, String[]>{

        @Override
        protected String[] doInBackground(Void... voids) {
            Cursor cursor = hbcDB.rawQuery("SELECT * FROM " + MyDBHelper.CONTACTS_TABLE_NAME + " WHERE deleted = 0 ORDER BY _id DESC", null);

            while (cursor.moveToNext()){
                MyContact contact = new MyContact();

                contact.contact_email = cursor.getString(cursor.getColumnIndex("contact_email"));
                contact.contact_id = cursor.getInt(cursor.getColumnIndex("_id"));
                contact.contact_name = cursor.getString(cursor.getColumnIndex("contact_name"));
                contact.contact_phone = cursor.getString(cursor.getColumnIndex("contact_phone"));
                contact.date_of_contact = cursor.getLong(cursor.getColumnIndex("date_of_contact"));
                contact.place_of_contact = cursor.getString(cursor.getColumnIndex("place_of_contact"));
                contact.date_created = cursor.getLong(cursor.getColumnIndex("date_created"));
                contact.synced = cursor.getInt(cursor.getColumnIndex("synced"));

                list.add(contact);
            }

            cursor.close();


            return new String[0];
        }

        @Override
        protected void onPostExecute(String[] strings) {
            contactListAdapter.notifyDataSetChanged();
        }
    }
}