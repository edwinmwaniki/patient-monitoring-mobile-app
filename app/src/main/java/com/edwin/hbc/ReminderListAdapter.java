package com.edwin.hbc;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.PendingIntent;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

import static com.edwin.hbc.PrescriptionDetailsFragment.getNotification;

public class ReminderListAdapter extends ArrayAdapter<PrescriptionDetailsFragment.MyReminder> {
    private final Context context;
    private final ArrayList<PrescriptionDetailsFragment.MyReminder> data;
    private final int layoutResourceId;

    MyDBHelper myDBHelper;
    SQLiteDatabase hbcDB;

    public ReminderListAdapter(Context context, int layoutResourceId, ArrayList<PrescriptionDetailsFragment.MyReminder> data) {
        super(context, layoutResourceId, data);
        this.context = context;
        this.data = data;
        this.layoutResourceId = layoutResourceId;
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        View row = convertView;
        ReminderListAdapter.ViewHolder holder = null;


        if (row == null) {
            row = LayoutInflater.from(this.context).inflate(layoutResourceId, parent, false);

            holder = new ReminderListAdapter.ViewHolder();
            holder.timeTxt = row.findViewById(R.id.timeTxt);
            holder.durationTxt = row.findViewById(R.id.durationTxt);
            holder.deleteBtn = row.findViewById(R.id.deleteReminderBtn);

            row.setTag(holder);
        } else {
            holder = (ReminderListAdapter.ViewHolder) row.getTag();
        }

        final PrescriptionDetailsFragment.MyReminder myReminder = data.get(position);

        Date date = new Date(myReminder.getReminderTime());
        SimpleDateFormat formatter = new SimpleDateFormat("h:mm a", Locale.getDefault());

        String time = formatter.format(date);
        holder.timeTxt.setText(time);

        String duration;

        if (myReminder.getDaysLeft() > 0) {
            duration = "Every day for " + myReminder.getDaysLeft() + " days";
        } else {
            duration = "Completed";
        }

        holder.durationTxt.setText(duration);

        holder.deleteBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteReminder(myReminder.getDbID(), position);
            }
        });

        return row;
    }

    static class ViewHolder {
        TextView timeTxt, durationTxt;
        ImageButton deleteBtn;
    }

    private void deleteReminder(int db_id, int pos) {
        if (myDBHelper == null) {
            myDBHelper = new MyDBHelper(context);
        }

        if (hbcDB == null) {
            hbcDB = myDBHelper.getWritableDatabase();
        }

        //delete scheduled notification
        Cursor cursor = hbcDB.rawQuery("SELECT * FROM " + MyDBHelper.REMINDERS_TABLE_NAME + " WHERE reminder_id = " + db_id, null);
        cursor.moveToFirst();
        int notification_id = cursor.getInt(cursor.getColumnIndex("notification_id"));
        cursor.close();

        Cursor cursorOne = hbcDB.rawQuery("SELECT * FROM " + MyDBHelper.REMINDERS_TABLE_NAME + " WHERE parent_notification_id = " + notification_id + " AND deleted = 0", null);

        while (cursorOne.moveToNext()) {
            int curr_notification_id = cursorOne.getInt(cursorOne.getColumnIndex("notification_id"));

            Notification notification = getNotification("", "", context);

            Intent myIntent = new Intent(context, MyNotificationPublisher.class);
            myIntent.putExtra(MyNotificationPublisher.NOTIFICATION_ID, 1);
            myIntent.putExtra(MyNotificationPublisher.NOTIFICATION, notification);
            PendingIntent pendingIntent = PendingIntent.getBroadcast(context, curr_notification_id, myIntent, PendingIntent.FLAG_UPDATE_CURRENT);

            AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            alarmManager.cancel(pendingIntent);
        }

        ContentValues contentValues = new ContentValues();
        contentValues.put("deleted", 1);
        hbcDB.update(MyDBHelper.REMINDERS_TABLE_NAME, contentValues, "notification_id = " + notification_id + " OR parent_notification_id = " + notification_id, null);

        cursorOne.close();

        data.remove(pos);
        notifyDataSetChanged();
    }
}
