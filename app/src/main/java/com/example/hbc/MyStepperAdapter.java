package com.example.hbc;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.IntRange;
import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentManager;

import com.stepstone.stepper.Step;
import com.stepstone.stepper.adapter.AbstractFragmentStepAdapter;
import com.stepstone.stepper.viewmodel.StepViewModel;

public class MyStepperAdapter extends AbstractFragmentStepAdapter {

    private static final String CURRENT_STEP_POSITION_KEY = "curr_step1";

    public MyStepperAdapter(FragmentManager fm, Context context) {
        super(fm, context);
    }

    @Override
    public Step createStep(int position) {
        switch (position) {
            case 0:
                final StatusFragment step1 = new StatusFragment();
                Bundle b = new Bundle();
                b.putInt(CURRENT_STEP_POSITION_KEY, position);
                step1.setArguments(b);
                return step1;
            case 1:
                final BiodataFragment step3 = new BiodataFragment();
                Bundle d = new Bundle();
                d.putInt(CURRENT_STEP_POSITION_KEY, position);
                step3.setArguments(d);
                return step3;
            case 2:
                final FlightFragment step2 = new FlightFragment();
                Bundle c = new Bundle();
                c.putInt(CURRENT_STEP_POSITION_KEY, position);
                step2.setArguments(c);
                return step2;
        }

        return null;
    }

    @Override
    public int getCount() {
        return 3;
    }

    @NonNull
    @Override
    public StepViewModel getViewModel(@IntRange(from = 0) int position) {
        //Override this method to set Step title for the Tabs, not necessary for other stepper types
        StepViewModel.Builder builder = new StepViewModel.Builder(context);
        return builder.create();
    }
}
