package com.example.hbc;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.core.app.NotificationCompat;
import androidx.fragment.app.Fragment;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.timepicker.MaterialTimePicker;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class PrescriptionDetailsFragment extends Fragment {

    private MyDBHelper myDBHelper;
    private SQLiteDatabase hbcDB;

    TextView dosageTxt, durationTxt, descriptionTxt, dateTxt, emptyList, progressTxt;
    ListView remindersList;
    ProgressBar progressBar;
    ImageButton addReminderBtn;

    int prescription_id;

    public static final String NOTIFICATION_CHANNEL_ID = "785632";
    private final static String default_notification_channel_id = "default";

    String myPrescriptionName, myPrescriptionDosage;

    public PrescriptionDetailsFragment() {
        // Required empty public constructor
    }

    public static PrescriptionDetailsFragment newInstance() {
        PrescriptionDetailsFragment fragment = new PrescriptionDetailsFragment();
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        if (myDBHelper == null) {
            myDBHelper = new MyDBHelper(getContext());
        }

        if (hbcDB == null) {
            hbcDB = myDBHelper.getWritableDatabase();
        }


        return inflater.inflate(R.layout.fragment_prescription_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        prescription_id = PrescriptionDetailsFragmentArgs.fromBundle(getArguments()).getPrescriptionId();

        dosageTxt = getView().findViewById(R.id.dosage_text);
        durationTxt = getView().findViewById(R.id.duration_text);
        descriptionTxt = getView().findViewById(R.id.description_text);
        dateTxt = getView().findViewById(R.id.prescription_date);

        remindersList = getView().findViewById(R.id.reminders_list);

        emptyList = getView().findViewById(R.id.empty_list);

        progressBar = getView().findViewById(R.id.prescriptionProgressBar);
        progressTxt = getView().findViewById(R.id.prescription_progress_text);

        remindersList.setEmptyView(emptyList);

        addReminderBtn = getView().findViewById(R.id.addReminderBtn);

        final TimePickerDialog.OnTimeSetListener onTimeSetListener = new TimePickerDialog.OnTimeSetListener() {
            @Override
            public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                Calendar calendar = Calendar.getInstance();
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                calendar.set(Calendar.MINUTE, minute);

                String code = prescription_id + "" + hourOfDay + "" + minute;
                int _code = Integer.parseInt(code);

                scheduleNotification(getNotification("Medication Reminder", "Remember to take " + myPrescriptionDosage + " of " + myPrescriptionName), (int) calendar.getTimeInMillis(), _code);
                Toast.makeText(getContext(), "Reminder set", Toast.LENGTH_SHORT).show();
            }
        };

        addReminderBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar calendar = Calendar.getInstance();

                TimePickerDialog timePicker = new TimePickerDialog(
                        getContext(),
                        onTimeSetListener,
                        calendar.get(Calendar.HOUR_OF_DAY),
                        calendar.get(Calendar.MINUTE),
                        false);

                timePicker.show();
            }
        });

        new LoadList().execute();
    }

    private class LoadList extends AsyncTask<Void, Void, String[]> {
        String dosageStr, durationStr, notes, dateStr, daysLeftStr;
        double progress;
        int duration;
        long prescriptionDate;

        @Override
        protected String[] doInBackground(Void... voids) {
            Cursor cursor = hbcDB.rawQuery("SELECT * FROM " + MyDBHelper.PRESCRIPTIONS_TABLE_NAME + " WHERE prescription_id = " + prescription_id + " AND deleted = 0", null);

            if (cursor.moveToFirst()) {
                String dosage = cursor.getString(cursor.getColumnIndex("prescription_dosage"));
                myPrescriptionDosage = dosage;
                int frequency = cursor.getInt(cursor.getColumnIndex("prescription_frequency"));
                duration = cursor.getInt(cursor.getColumnIndex("prescription_duration"));
                notes = cursor.getString(cursor.getColumnIndex("prescription_description"));
                myPrescriptionName = cursor.getString(cursor.getColumnIndex("drug_remedy_name"));
                prescriptionDate = cursor.getLong(cursor.getColumnIndex("prescription_date"));

                dosageStr = "Take " + dosage + ", " + frequency + " times a day";
                durationStr = "Take for " + duration + " days";

                Date prescriptionDate = new Date(this.prescriptionDate);
                String human = (String) DateUtils.getRelativeTimeSpanString(this.prescriptionDate, System.currentTimeMillis(), DateUtils.FORMAT_ABBREV_ALL);
                String plainDate = new SimpleDateFormat("dd-MM-yyyy").format(prescriptionDate);
                dateStr = "Prescribed " + human;
            }

            cursor.close();
            return new String[0];
        }

        @Override
        protected void onPostExecute(String[] strings) {
            dosageTxt.setText(dosageStr);
            durationTxt.setText(durationStr);
            descriptionTxt.setText(notes);
            dateTxt.setText(dateStr);

            Date nowDate = Calendar.getInstance().getTime();
            long days_elapsed = TimeUnit.MILLISECONDS.toDays(nowDate.getTime() - prescriptionDate);
            int days_left = (int) (duration - days_elapsed);

            if (days_left > 0) {
                daysLeftStr = days_left + " days remaining";
                progressTxt.setText(daysLeftStr);

                progress = ((double) days_elapsed / duration) * 100;

                if (progress > 0) {
                    progressBar.setProgress((int) progress);
                } else {
                    progressBar.setProgress(1);
                }
            } else {
                String string = "Completed";
                progressTxt.setText(string);
                progressBar.setProgress(100);
            }

        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

    }

    private void scheduleNotification(Notification notification, int delay, int requestCode) {
        Intent notificationIntent = new Intent(getContext(), MyNotificationPublisher.class);
        notificationIntent.putExtra(MyNotificationPublisher.NOTIFICATION_ID, 1);
        notificationIntent.putExtra(MyNotificationPublisher.NOTIFICATION, notification);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(getContext(), requestCode, notificationIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        long futureInMillis = SystemClock.elapsedRealtime() + delay;
        AlarmManager alarmManager = (AlarmManager) getActivity().getSystemService(Context.ALARM_SERVICE);
        assert alarmManager != null;
        //alarmManager.set(AlarmManager.ELAPSED_REALTIME_WAKEUP, futureInMillis, pendingIntent);
        alarmManager.setRepeating(AlarmManager.ELAPSED_REALTIME_WAKEUP, futureInMillis, AlarmManager.INTERVAL_DAY, pendingIntent);
        //alarmManager.setExact(AlarmManager.ELAPSED_REALTIME_WAKEUP, futureInMillis, );
    }

    private Notification getNotification(String title, String content) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(getContext(), default_notification_channel_id);
        builder.setContentTitle(title);
        builder.setContentText(content);
        builder.setSmallIcon(R.drawable.ic_launcher_foreground);
        builder.setAutoCancel(true);
        builder.setChannelId(NOTIFICATION_CHANNEL_ID);
        return builder.build();
    }
}