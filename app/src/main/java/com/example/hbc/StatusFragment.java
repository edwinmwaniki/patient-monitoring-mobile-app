package com.example.hbc;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.stepstone.stepper.BlockingStep;
import com.stepstone.stepper.StepperLayout;
import com.stepstone.stepper.VerificationError;

import java.util.HashMap;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link StatusFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class StatusFragment extends Fragment implements BlockingStep {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private RadioGroup statusRadio;

    private String phone;
    private int patient_id;
    private int patient_approved;

    private DataManager dataManager = null;

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public StatusFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment StepFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static StatusFragment newInstance(String param1, String param2) {
        StatusFragment fragment = new StatusFragment();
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
        phone = getArguments().getString("phone");
        patient_id = getArguments().getInt("patientID");
        patient_approved = getArguments().getInt("patientApproved");

        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_status, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        statusRadio = getView().findViewById(R.id.status_radio_group);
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
        //return null if the user can go to the next step, create a new VerificationError instance otherwise

        if (statusRadio.getCheckedRadioButtonId() == View.NO_ID) {
            return new VerificationError("Please answer the given question.");
        }
        return null;
    }

    @Override
    public void onSelected() {
        //update UI when selected
    }

    @Override
    public void onError(@NonNull VerificationError error) {
        //handle error inside of the fragment, e.g. show error on EditText
        new Tools().exceptionToast(getContext(), error.getErrorMessage());
    }

    @Override
    public void onNextClicked(StepperLayout.OnNextClickedCallback callback) {
        if (statusRadio.getCheckedRadioButtonId() == R.id.yes_radio && patient_approved != 1) {
            new Tools().exceptionToast(getContext(), "You have not yet been approved to begin home based care. Please visit a health facility near you for further guidance.");
        } else {
            String[] split_phone = phone.split(">>");
            Log.d("_.phone", phone);

            HashMap<String, String> hashMap = new HashMap<>();
            hashMap.put("statusRadio", statusRadio.getCheckedRadioButtonId() == R.id.yes_radio?"Yes":"No");
            hashMap.put("patient_phone_code", split_phone[0]);
            hashMap.put("patient_phone_num", split_phone[1]);
            dataManager.saveData(hashMap);

            callback.goToNextStep();
        }


    }

    @Override
    public void onCompleteClicked(StepperLayout.OnCompleteClickedCallback callback) {
        callback.complete();
    }

    @Override
    public void onBackClicked(StepperLayout.OnBackClickedCallback callback) {
        callback.goToPrevStep();
    }


    public void pass_data(String _phone, int _patient_id, int _patient_approval) {
        if (_phone != null) {
            phone = _phone;
        }

        if (_patient_id > 0) {
            patient_id = _patient_id;
        }

        if (_patient_approval > -1) {
            patient_approved = _patient_approval;
        }

    }

    public static class Tools {
        public void exceptionToast(Context context, String message) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
        }
    }
}