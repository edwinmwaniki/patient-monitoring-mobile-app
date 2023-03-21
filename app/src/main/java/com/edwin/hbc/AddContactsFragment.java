package com.edwin.hbc;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;

import android.os.SystemClock;
import android.provider.ContactsContract;
import android.telephony.PhoneNumberUtils;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Spinner;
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
import com.getkeepsafe.taptargetview.TapTarget;
import com.getkeepsafe.taptargetview.TapTargetView;
import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber;
import com.hbb20.CountryCodePicker;
import com.orhanobut.dialogplus.DialogPlus;
import com.orhanobut.dialogplus.OnClickListener;
import com.orhanobut.dialogplus.ViewHolder;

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

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link AddContactsFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class AddContactsFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private ArrayList<View> requiredFields;
    private ArrayList<View> optionalFields;

    private Button submitBtn;

    private HashMap<String, String> contact_details = new HashMap<>();
    ContentValues myContentValues = new ContentValues();

    private LinearLayout progress;

    private EditText date_of_contact;
    private EditText contact_phone;
    private CountryCodePicker countryCodePicker;

    final Calendar myCalendar = Calendar.getInstance();

    SQLiteDatabase hbcDB;
    MyDBHelper myDBHelper;

    Toolbar toolbar;

    private static final int REQUEST_CONTACT = 7679;
    private static final int CONTACT_PICKER = 7654;
    private int CONTACT_ID = 0;

    public AddContactsFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment AddContactsFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static AddContactsFragment newInstance(String param1, String param2) {
        AddContactsFragment fragment = new AddContactsFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);

        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_contacts, container, false);
        //toolbar = (Toolbar) view.findViewById(R.id.my_toolbar);
        toolbar = getActivity().findViewById(R.id.my_toolbar);

        toolbar.inflateMenu(R.menu.action_help);

        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_add_contacts, container, false);
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        LinearLayout contacts = getView().findViewById(R.id.contacts_form);

        requiredFields = getViewsByTag(contacts, "required");
        optionalFields = getViewsByTag(contacts, "optional");

        date_of_contact = getView().findViewById(R.id.date_of_contact);
        progress = getView().findViewById(R.id.progress_container);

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

        date_of_contact.setOnClickListener(new View.OnClickListener() {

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

        contact_phone = getView().findViewById(R.id.contact_phone);

        contact_phone.setOnTouchListener(new View.OnTouchListener() {
            @SuppressLint("ClickableViewAccessibility")
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                final int DRAWABLE_LEFT = 0;
                final int DRAWABLE_TOP = 1;
                final int DRAWABLE_RIGHT = 2;
                final int DRAWABLE_BOTTOM = 3;

                if (event.getAction() == MotionEvent.ACTION_UP) {
                    if (event.getRawX() >= (contact_phone.getRight() - contact_phone.getCompoundDrawables()[DRAWABLE_RIGHT].getBounds().width())) {

                        if (checkPermission(Manifest.permission.READ_CONTACTS, REQUEST_CONTACT)) {
                            my_contact_picker();
                        }
                        return true;
                    }
                }
                return false;
            }

        });

        countryCodePicker = getView().findViewById(R.id.contact_phone_code);
        countryCodePicker.registerCarrierNumberEditText(contact_phone);

        submitBtn = getView().findViewById(R.id.submit_btn);
        submitBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validate_form()) {
                    get_form_data();
                } else {
                    Toast.makeText(getActivity(), "Please complete all the required fields.", Toast.LENGTH_SHORT).show();
                }
            }
        });


        TapTargetView.showFor(getActivity(), TapTarget.forToolbarMenuItem(toolbar, R.id.helpText, "Who is a contact?", "Click here to find out who qualifies to be a contact, eligible for contact tracing.")
                        .cancelable(false),
                new TapTargetView.Listener() {
                    @Override
                    public void onTargetClick(TapTargetView view) {
                        super.onTargetClick(view);
                        String contentTxt = "A contact is someone with whom you had face-to-face contact within one meter for more than 15 minutes, or had direct physical contact. This only applies within the last 14 days.";
                        info_dialog(getContext(), R.layout.general_dialog, "Who is a contact?", contentTxt, R.drawable.ic_help_outline_black_24dp, true);
                    }
                });

    }

    private boolean validate_form() {
        boolean formComplete = true;

        for (View myView : requiredFields) {
            if (myView instanceof EditText && TextUtils.isEmpty(((EditText) myView).getText())) {
                ((EditText) myView).setError("This field is required");
                myView.requestFocus();
                formComplete = false;
            } else if (myView instanceof EditText && myView.getId() == R.id.contact_phone && !validate_phone_number(((EditText) myView).getText().toString())) {
                ((EditText) myView).setError("Please enter a valid phone number");
                myView.requestFocus();
                formComplete = false;
            }
        }

        return formComplete;
    }

    private void get_form_data() {
        ArrayList<View> allFields = new ArrayList<>();
        allFields.addAll(requiredFields);
        allFields.addAll(optionalFields);

        for (View myView : allFields) {
            if (myView instanceof EditText) {
                contact_details.put(myView.getResources().getResourceEntryName(myView.getId()), ((EditText) myView).getText().toString());
                myContentValues.put(myView.getResources().getResourceEntryName(myView.getId()), ((EditText) myView).getText().toString());

            } else if (myView instanceof Spinner) {
                contact_details.put(myView.getResources().getResourceEntryName(myView.getId()), String.valueOf((((Spinner) myView).getSelectedItemPosition()) - 1));
                myContentValues.put(myView.getResources().getResourceEntryName(myView.getId()), String.valueOf((((Spinner) myView).getSelectedItemPosition()) - 1));

            } else if (myView instanceof CountryCodePicker) {
                contact_details.put(myView.getResources().getResourceEntryName(myView.getId()), String.valueOf(((CountryCodePicker) myView).getSelectedCountryCode()));
                myContentValues.put(myView.getResources().getResourceEntryName(myView.getId()), String.valueOf(((CountryCodePicker) myView).getSelectedCountryCode()));
            }
        }

        Date date = Calendar.getInstance().getTime();
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String strDate = dateFormat.format(date);

        contact_details.put("date_created", strDate);
        myContentValues.put("date_created", date.getTime());

        DateFormat dateFormat2 = new SimpleDateFormat("dd/MM/yyyy");
        DateFormat dateFormat3 = new SimpleDateFormat("yyyy-MM-dd");
        Date dateOfContact;
        try {
            dateOfContact = dateFormat2.parse(contact_details.get("date_of_contact") + "T00:00:00Z");
            contact_details.put("date_of_contact", dateFormat3.format(dateOfContact));
            myContentValues.put("date_of_contact", dateOfContact.getTime());
        } catch (ParseException e) {
            e.printStackTrace();
        }


        new Save_to_DB().execute();

    }

    private void post_contact() {

        String url = "https://easycareapp.000webhostapp.com/api/contacts";

        Patient myPatient = SharedPreferenceManager.getInstance(getContext()).getPatient();

        url += "/" + myPatient.getPatient_id();

        StringRequest request = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                stopLoader();

                Log.d("response__", String.valueOf(response));
                Toast.makeText(getActivity(), "Contact posted successfully.", Toast.LENGTH_SHORT).show();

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
                Log.d("reqObj", String.valueOf(contact_details));
                return contact_details;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(
                0,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        MySingleton.getInstance(getContext()).addToRequestQueue(request);
        startLoader();
    }

    private class Save_to_DB extends AsyncTask<Void, Void, String[]> {

        @Override
        protected String[] doInBackground(Void... voids) {
            if (CONTACT_ID <= 0) {
                if (myDBHelper == null) {
                    myDBHelper = new MyDBHelper(getContext());
                }

                if (hbcDB == null) {
                    hbcDB = myDBHelper.getWritableDatabase();
                }

                hbcDB.insert(MyDBHelper.CONTACTS_TABLE_NAME, null, myContentValues);

                Cursor tmp_cursor = hbcDB.rawQuery("SELECT * FROM " + MyDBHelper.CONTACTS_TABLE_NAME + " WHERE deleted = 0", null);
                tmp_cursor.moveToLast();
                CONTACT_ID = tmp_cursor.getInt(tmp_cursor.getColumnIndex("_id"));
                tmp_cursor.close();
            }

            return new String[0];
        }

        @Override
        protected void onPostExecute(String[] strings) {
            post_contact();
        }
    }

    private class Mark_synced extends AsyncTask<Void, Void, String[]> {

        @Override
        protected String[] doInBackground(Void... voids) {
            if (CONTACT_ID > 0) {
                if (myDBHelper == null) {
                    myDBHelper = new MyDBHelper(getContext());
                }

                if (hbcDB == null) {
                    hbcDB = myDBHelper.getWritableDatabase();
                }

                ContentValues contentValues = new ContentValues();
                contentValues.put("synced", 1);
                contentValues.put("date_synced", System.currentTimeMillis());

                hbcDB.update(MyDBHelper.CONTACTS_TABLE_NAME, contentValues, "_id = " + CONTACT_ID, null);

            }

            return new String[0];
        }

        @Override
        protected void onPostExecute(String[] strings) {
            getActivity().onBackPressed();
        }
    }

    private void updateLabel() {
        String myFormat = "dd/MM/yyyy"; //In which you need put here
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);

        date_of_contact.setText(sdf.format(myCalendar.getTime()));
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

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        switch (requestCode) {
            case REQUEST_CONTACT:
                // If request is cancelled, the result arrays are empty.
                if (grantResults.length > 0
                        && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // permission was granted! Do the
                    // task you need to do.
                    my_contact_picker();


                } else {
                    // permission denied! Disable the
                    // functionality that depends on this permission.

                }
                break;


            // other 'case' lines to check for other
            // permissions this app might request.
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == CONTACT_PICKER && resultCode == Activity.RESULT_OK && data.getData() != null) {
            String phoneNo = null;
            String name = null;

            Uri uri = data.getData();
            Cursor cursor = getActivity().getContentResolver().query(uri, null, null, null, null);

            if (cursor.moveToFirst()) {
                int phoneIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER);
                int nameIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME);

                phoneNo = cursor.getString(phoneIndex);
                name = cursor.getString(nameIndex);

                PhoneNumberUtil phoneNumberUtil = PhoneNumberUtil.getInstance();

                try {
                    Phonenumber.PhoneNumber parsed_phone = phoneNumberUtil.parse(phoneNo, "");

                    if (parsed_phone.hasCountryCode()) {
                        int countryCode = parsed_phone.getCountryCode();
                        long national_number = parsed_phone.getNationalNumber();

                        countryCodePicker.setCountryForPhoneCode(countryCode);
                        contact_phone.setText(String.valueOf(national_number));
                    } else {
                        contact_phone.setText(phoneNo);
                    }

                } catch (NumberParseException e) {
                    e.printStackTrace();
                    contact_phone.setText(phoneNo);
                }

            }

        }
    }

    public void my_contact_picker() {
        Intent intent = new Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI);
        intent.setDataAndType(ContactsContract.Contacts.CONTENT_URI, ContactsContract.CommonDataKinds.Phone.CONTENT_TYPE);
        startActivityForResult(intent, CONTACT_PICKER);
    }

    public static boolean validate_phone_number(String phone) {
        PhoneNumberUtil phoneNumberUtil = PhoneNumberUtil.getInstance();
        phone = (phone.replaceAll("\\s+", "")).trim();


        return PhoneNumberUtils.isGlobalPhoneNumber(phone);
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

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        inflater.inflate(R.menu.action_help, menu);

    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()) {
            case R.id.helpText:
                String contentTxt = "A contact is someone with whom you had face-to-face contact within one meter for more than 15 minutes, or had direct physical contact. This only applies within the last 14 days.";
                info_dialog(getContext(), R.layout.general_dialog, "Who is a contact?", contentTxt, R.drawable.ic_help_outline_black_24dp, true);
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void info_dialog(final Context context, int layout, String title, String content, int icon, Boolean cancellable) {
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
}