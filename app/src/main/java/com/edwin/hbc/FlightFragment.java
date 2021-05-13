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
import android.widget.RadioGroup;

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

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link FlightFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class FlightFragment extends Fragment implements BlockingStep {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private LinearLayout flightDetailsGroup;
    private RadioGroup flightRadio;
    private EditText airlineText;
    private EditText flightText;
    private EditText seatText;
    private EditText arrivalDate;
    ArrayList<View> requiredFields;

    DataManager dataManager;

    final Calendar myCalendar = Calendar.getInstance();


    public FlightFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment FlightFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static FlightFragment newInstance(String param1, String param2) {
        FlightFragment fragment = new FlightFragment();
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
        return inflater.inflate(R.layout.fragment_flight, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        flightDetailsGroup = getView().findViewById(R.id.flight_details);
        flightRadio = getView().findViewById(R.id.flight_radio_group);
        airlineText = getView().findViewById(R.id.airline_text);
        flightText = getView().findViewById(R.id.flight_text);
        seatText = getView().findViewById(R.id.seat_text);
        arrivalDate = getView().findViewById(R.id.arrival_date);

        requiredFields = getViewsByTag((ViewGroup) flightDetailsGroup, "required");

        flightDetailsGroup.setVisibility(View.GONE);

        flightRadio.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if(checkedId == R.id.yes_radio){
                    flightDetailsGroup.setVisibility(View.VISIBLE);
                }else{
                    flightDetailsGroup.setVisibility(View.GONE);
                }
            }
        });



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

        arrivalDate.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                Calendar calendar = Calendar.getInstance();
                calendar.add(Calendar.DAY_OF_YEAR, -14);

                // TODO Auto-generated method stub
                DatePickerDialog datePickerDialog = new DatePickerDialog(getContext(), date, myCalendar
                        .get(Calendar.YEAR), myCalendar.get(Calendar.MONTH),
                        myCalendar.get(Calendar.DAY_OF_MONTH));

                datePickerDialog.getDatePicker().setMaxDate(new Date().getTime());
                datePickerDialog.getDatePicker().setMinDate(calendar.getTimeInMillis());

                datePickerDialog.show();
            }
        });
    }

    private void updateLabel() {
        String myFormat = "dd/MM/yyyy"; //In which you need put here
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);

        arrivalDate.setText(sdf.format(myCalendar.getTime()));
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);

        if(context instanceof DataManager){
            dataManager = (DataManager) context;
        }
    }

    @Nullable
    @Override
    public VerificationError verifyStep() {
        if (flightRadio.getCheckedRadioButtonId() == View.NO_ID) {
            return new VerificationError("Please answer the given question.");
        } else if (flightRadio.getCheckedRadioButtonId() == R.id.yes_radio && (!validate() || !validate_seat_number())) {
            return new VerificationError("Please fill in all the required fields correctly");
        }

        return null;
    }

    @Override
    public void onSelected() {

    }

    @Override
    public void onError(@NonNull VerificationError error) {
        new StatusFragment.Tools().exceptionToast(getContext(), error.getErrorMessage());
    }

    public static ArrayList<View> getViewsByTag(ViewGroup root, String tag) {
        ArrayList<View> views = new ArrayList<View>();
        final int childCount = root.getChildCount();

        for (int i = 0; i < childCount; i++) {
            final View child = root.getChildAt(i);
            if (child instanceof ViewGroup) {
                views.addAll(getViewsByTag((ViewGroup) child, tag));
            }

            final Object tagObj = child.getTag();
            if (tagObj != null && tagObj.equals(tag)) {
                views.add(child);
            }

        }
        return views;
    }

    private boolean validate(){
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

        String seat_number = seatText.getText().toString();

        if (!seat_number.substring(seat_number.length() - 1).matches("[A-Za-z]+") || !isNumeric(seat_number.substring(0, (seat_number.length() - 1)))) {
            seatText.setError("Please enter a valid seat number e.g. 19C");
            seatText.requestFocus();
            formComplete = false;
        } else {
            seatText.setError("");
        }

        return formComplete;
    }

    @Override
    public void onNextClicked(StepperLayout.OnNextClickedCallback callback) {
        callback.goToNextStep();
    }

    @Override
    public void onCompleteClicked(StepperLayout.OnCompleteClickedCallback callback) {
        DateFormat dateFormat2 = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        DateFormat dateFormat3 = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        HashMap<String, String> hashMap = new HashMap<>();

        Date dateOfArrival;
        try {
            dateOfArrival = dateFormat2.parse(arrivalDate.getText().toString() + "T00:00:00Z");
            hashMap.put("arrival_date", dateFormat3.format(dateOfArrival));
        } catch (ParseException e) {
            e.printStackTrace();
        }

        hashMap.put("flightRadio", flightRadio.getCheckedRadioButtonId() == R.id.yes_radio ? "Yes" : "No");

        hashMap.put("airline", airlineText.getText().toString());

        hashMap.put("flight_number", (flightText.getText().toString().trim()).replaceAll("\\s+", ""));

        hashMap.put("seat_number", seatText.getText().toString());

        dataManager.saveData(hashMap);

        callback.complete();
    }

    @Override
    public void onBackClicked(StepperLayout.OnBackClickedCallback callback) {
        callback.goToPrevStep();
    }

    public static boolean isNumeric(String str) {
        try {
            Integer.parseInt(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}