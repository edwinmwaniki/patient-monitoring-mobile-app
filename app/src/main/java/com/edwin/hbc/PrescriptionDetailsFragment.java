package com.edwin.hbc;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.format.DateUtils;
import android.util.Log;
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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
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

    ReminderListAdapter reminderListAdapter;
    ArrayList<MyReminder> reminderArrayList;

    int prescription_id;
    int days_left;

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

        reminderArrayList = new ArrayList<>();
        reminderListAdapter = new ReminderListAdapter(getContext(), R.layout.reminders_list_layout, reminderArrayList);
        remindersList.setAdapter(reminderListAdapter);

        addReminderBtn = getView().findViewById(R.id.addReminderBtn);

        final TimePickerDialog.OnTimeSetListener onTimeSetListener = new TimePickerDialog.OnTimeSetListener() {
            @Override
            public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                Calendar calendar = Calendar.getInstance();
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                calendar.set(Calendar.MINUTE, minute);

                scheduleNotification(getContext(), getNotification("Medication Reminder", "Remember to take " + myPrescriptionDosage + " of " + myPrescriptionName, getContext()), calendar, days_left);
                Toast.makeText(getActivity(), "Reminder set", Toast.LENGTH_SHORT).show();
            }
        };

        addReminderBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (days_left > 0) {
                    Calendar calendar = Calendar.getInstance();

                    TimePickerDialog timePicker = new TimePickerDialog(
                            getContext(),
                            android.R.style.Theme_Holo_Dialog_NoActionBar,
                            onTimeSetListener,
                            calendar.get(Calendar.HOUR_OF_DAY),
                            calendar.get(Calendar.MINUTE),
                            false);

                    timePicker.show();
                } else {
                    Toast.makeText(getActivity(), "Prescription is already completed.", Toast.LENGTH_SHORT).show();
                }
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
            days_left = (int) (duration - days_elapsed);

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

            new GetReminders().execute();

        }
    }

    private class GetReminders extends AsyncTask<Void, Void, String[]> {

        @Override
        protected String[] doInBackground(Void... voids) {
            Cursor cursor = hbcDB.rawQuery("SELECT * FROM " + MyDBHelper.REMINDERS_TABLE_NAME + " WHERE prescription_id = " + prescription_id + " AND deleted = 0 AND parent_notification_id = 0 ORDER BY reminder_time ASC", null);

            reminderArrayList.clear();

            while (cursor.moveToNext()) {
                MyReminder reminder = new MyReminder();

                reminder.daysLeft = days_left;
                reminder.dbID = cursor.getInt(cursor.getColumnIndex("reminder_id"));
                reminder.reminderTime = cursor.getLong(cursor.getColumnIndex("reminder_time"));
                reminderArrayList.add(reminder);
            }

            cursor.close();
            return new String[0];
        }

        @Override
        protected void onPostExecute(String[] strings) {
            reminderListAdapter.notifyDataSetChanged();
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

    private void scheduleNotification(Context context, Notification notification, Calendar time, int daysLeft) {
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

                save_notification(reminderDateTimeInMilliseconds, _code, parent_notification_id);

                if (parent_counter == 0) {
                    parent_notification_id = _code;
                }

                parent_counter++;
            }

        }
    }

    private void save_notification(Long time, int ID, int parent_notification_id) {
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
        new GetReminders().execute();
    }

    public static Notification getNotification(String title, String content, Context context) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, default_notification_channel_id);
        builder.setContentTitle(title);
        builder.setContentText(content);
        builder.setSmallIcon(R.drawable.ic_launcher_foreground);
        builder.setAutoCancel(true);
        builder.setChannelId(NOTIFICATION_CHANNEL_ID);
        return builder.build();
    }

    public class MyReminder {
        public long getReminderTime() {
            return reminderTime;
        }

        public int getDbID() {
            return dbID;
        }

        public int getDaysLeft() {
            return daysLeft;
        }

        long reminderTime;
        int dbID, daysLeft;


    }

}