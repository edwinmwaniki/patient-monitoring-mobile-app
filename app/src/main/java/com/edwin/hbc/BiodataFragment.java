package com.edwin.hbc;

import android.app.DatePickerDialog;
import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;

import com.google.android.material.textfield.TextInputLayout;
import com.hbb20.CountryCodePicker;
import com.stepstone.stepper.BlockingStep;
import com.stepstone.stepper.StepperLayout;
import com.stepstone.stepper.VerificationError;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

import static com.edwin.hbc.FlightFragment.getViewsByTag;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link BiodataFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class BiodataFragment extends Fragment implements BlockingStep {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    EditText dob, fNameTxt, lNameTxt, mNameTxt, emailTxt, estateTxt, plotTxt,
            contactNameTxt, contactPhoneTxt, comorbiditiesTxt;
    Spinner countySpinner;
    RadioGroup genderRadioGroup;
    CountryCodePicker countryPicker, contactPhoneCodePicker;

    ArrayList<View> requiredFields;

    final Calendar myCalendar = Calendar.getInstance();

    DataManager dataManager;

    public BiodataFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment BiodataFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static BiodataFragment newInstance(String param1, String param2) {
        BiodataFragment fragment = new BiodataFragment();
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
        return inflater.inflate(R.layout.fragment_biodata, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        fNameTxt = getView().findViewById(R.id.fname_text);
        lNameTxt = getView().findViewById(R.id.lname_text);
        mNameTxt = getView().findViewById(R.id.mname_text);
        emailTxt = getView().findViewById(R.id.email_text);
        estateTxt = getView().findViewById(R.id.estate_text);
        plotTxt = getView().findViewById(R.id.plot_number_text);
        contactNameTxt = getView().findViewById(R.id.contact_name_text);
        contactPhoneTxt = getView().findViewById(R.id.contact_phone_text);
        comorbiditiesTxt = getView().findViewById(R.id.comorbidities_text);
        countySpinner = getView().findViewById(R.id.county_spinner);

        genderRadioGroup = getView().findViewById(R.id.gender_radio_group);

        countryPicker = getView().findViewById(R.id.country);
        contactPhoneCodePicker = getView().findViewById(R.id.country_code);

        dob = getView().findViewById(R.id.date_of_birth);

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

        dob.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                DatePickerDialog datePickerDialog = new DatePickerDialog(getContext(), date, myCalendar
                        .get(Calendar.YEAR), myCalendar.get(Calendar.MONTH),
                        myCalendar.get(Calendar.DAY_OF_MONTH));

                datePickerDialog.getDatePicker().setMaxDate(new Date().getTime());

                datePickerDialog.show();
            }
        });


        LinearLayout biodata = getView().findViewById(R.id.biodata);
        requiredFields = getViewsByTag((ViewGroup) biodata, "required");
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);

        if(context instanceof DataManager){
            dataManager = (DataManager) context;
        }
    }

    private void updateLabel() {
        String myFormat = "dd/MM/yyyy"; //In which you need put here
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);

        dob.setText(sdf.format(myCalendar.getTime()));
    }

    private boolean validate() {
        boolean formComplete = true;

        for (View myView : requiredFields) {
            if (myView instanceof EditText && TextUtils.isEmpty(((EditText) myView).getText())) {
                ((EditText) myView).setError("This field is required.");
                myView.requestFocus();
                formComplete = false;
            } else if (myView instanceof RadioGroup && ((RadioGroup) myView).getCheckedRadioButtonId() == View.NO_ID) {
                ((RadioButton) ((RadioGroup) myView).getChildAt(1)).setError("Please select one option.");
                myView.requestFocus();
                formComplete = false;
            } else if (myView instanceof Spinner && ((Spinner) myView).getSelectedItemPosition() <= 0) {
                ((TextInputLayout) ((Spinner) myView).getParent()).setError("Please select one option.");
                myView.requestFocus();
                formComplete = false;
            }

        }

        return formComplete;
    }

    @Nullable
    @Override
    public VerificationError verifyStep() {
        if (!validate()) {
            return new VerificationError("Please fill in all the required fields");
        }

        return null;
    }

    @Override
    public void onSelected() {

    }

    @Override
    public void onError(@NonNull VerificationError error) {

    }

    @Override
    public void onNextClicked(StepperLayout.OnNextClickedCallback callback) {
        DateFormat dateFormat2 = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        DateFormat dateFormat3 = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        HashMap<String, String> hashMap = new HashMap<>();

        Date dateOfContact;
        try {
            dateOfContact = dateFormat2.parse(dob.getText().toString() + "T00:00:00Z");
            hashMap.put("patient_dob", dateFormat3.format(dateOfContact));
        } catch (ParseException e) {
            e.printStackTrace();
        }

        hashMap.put("patient_f_name", fNameTxt.getText().toString());
        hashMap.put("patient_l_name", lNameTxt.getText().toString());
        hashMap.put("patient_m_name", mNameTxt.getText().toString());
        hashMap.put("patient_email", emailTxt.getText().toString());
        hashMap.put("patient_gender", genderRadioGroup.getCheckedRadioButtonId() == R.id.male_radio ? "Male" : "Female");
        hashMap.put("patient_nationality", countryPicker.getSelectedCountryEnglishName());
        hashMap.put("patient_county", countySpinner.getSelectedItem().toString());
        hashMap.put("patient_estate_sublocation", estateTxt.getText().toString());
        hashMap.put("patient_precise_location", plotTxt.getText().toString());
        hashMap.put("patient_contact_person", contactNameTxt.getText().toString());
        hashMap.put("patient_contact_phone_code", contactPhoneCodePicker.getSelectedCountryCode());
        hashMap.put("patient_contact_person_phone", contactPhoneTxt.getText().toString());


        dataManager.saveData(hashMap);

        callback.goToNextStep();
    }

    @Override
    public void onCompleteClicked(StepperLayout.OnCompleteClickedCallback callback) {

        callback.complete();
    }

    @Override
    public void onBackClicked(StepperLayout.OnBackClickedCallback callback) {
        callback.goToPrevStep();
    }
}