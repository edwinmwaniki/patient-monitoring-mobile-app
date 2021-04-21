package com.example.hbc;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class PrescriptionListAdapter extends ArrayAdapter<PrescriptionsFragment.MyPrescription> {
    private final Context context;
    private final ArrayList<PrescriptionsFragment.MyPrescription> data;
    private final int layoutResourceId;

    public PrescriptionListAdapter(Context context, int layoutResourceId, ArrayList<PrescriptionsFragment.MyPrescription> data) {
        super(context, layoutResourceId, data);
        this.context = context;
        this.data = data;
        this.layoutResourceId = layoutResourceId;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View row = convertView;
        PrescriptionListAdapter.ViewHolder holder = null;


        if (row == null) {
            row = LayoutInflater.from(this.context).inflate(layoutResourceId, parent, false);

            holder = new ViewHolder();
            holder.drug_remedy_nameTxt = row.findViewById(R.id.prescription_name);
            holder.prescription_descriptionTxt = row.findViewById(R.id.prescription_description);
            holder.prescription_dosageTxt = row.findViewById(R.id.prescription_dosage);
            holder.prescription_idTxt = row.findViewById(R.id.prescription_id);
            holder.prescription_progressBar = row.findViewById(R.id.prescriptionProgressBar);
            holder.prescription_progressTxt = row.findViewById(R.id.prescription_progress_text);
            holder.prescription_durationTxt = row.findViewById(R.id.prescription_duration);

            row.setTag(holder);
        } else {
            holder = (ViewHolder) row.getTag();
        }

        final PrescriptionsFragment.MyPrescription myPrescription = data.get(position);

        holder.drug_remedy_nameTxt.setText(myPrescription.getDrug_remedy_name());
        holder.prescription_descriptionTxt.setText(myPrescription.getPrescription_description());
        //holder.prescription_idTxt.setText(myPrescription.getPrescription_id());

        String dosage = myPrescription.getPrescription_dosage() + ", " + myPrescription.getPrescription_frequency() + " times a day";
        holder.prescription_dosageTxt.setText(dosage);

        String duration = "Take for " + myPrescription.getPrescription_duration() + " days";
        holder.prescription_durationTxt.setText(duration);

        Date date = Calendar.getInstance().getTime();
        long days_elapsed = TimeUnit.MILLISECONDS.toDays(date.getTime() - myPrescription.getPrescription_date());
        int days_left = (int) (myPrescription.getPrescription_duration() - days_elapsed);

        if (days_left > 0) {
            String string = days_left + " days remaining";
            holder.prescription_progressTxt.setText(string);
            double progress = ((double) days_elapsed / myPrescription.getPrescription_duration()) * 100;

            if (progress > 0) {
                holder.prescription_progressBar.setProgress((int) progress);
            } else {
                holder.prescription_progressBar.setProgress(1);
            }
        } else {
            String string = "Completed";
            holder.prescription_progressTxt.setText(string);
            holder.prescription_progressBar.setProgress(100);
        }

        return row;
    }

    static class ViewHolder {
        TextView drug_remedy_nameTxt, prescription_descriptionTxt, prescription_dosageTxt, prescription_idTxt, prescription_progressTxt, prescription_durationTxt;
        ProgressBar prescription_progressBar;
    }
}
