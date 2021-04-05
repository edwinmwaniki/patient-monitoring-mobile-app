package com.example.hbc;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Environment;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.channels.FileChannel;

public class MyDBHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "hbc.db";
    public static final String CONTACTS_TABLE_NAME = "tbl_contacts";
    public static final String SYMPTOMS_TABLE_NAME = "tbl_daily_symptoms";

    public static final int DB_VERSION = 1;
    private final Context context;

    public MyDBHelper(Context context) {
        super(context, DATABASE_NAME, null, DB_VERSION);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + CONTACTS_TABLE_NAME + " (_id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "contact_name VARCHAR, contact_phone VARCHAR, contact_email VARCHAR, date_of_contact LONG, " +
                "place_of_contact VARCHAR, date_created LONG, synced INT DEFAULT 0, date_synced LONG, deleted INT DEFAULT 0)");

        db.execSQL("CREATE TABLE " + SYMPTOMS_TABLE_NAME + " (_id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "morning_temperature_reading double, evening_temperature_reading double, chills INT, cough INT, " +
                "sore_throat INT, difficulty_breathing INT, fatigue INT, body_aches INT, headache INT, " +
                "loss_of_taste_smell INT, running_nose INT, nausea_vomiting INT, diarrhoea INT, skin_rash INT, " +
                "other_symptoms_presenting VARCHAR, date_captured LONG, synced INT DEFAULT 0, " +
                "date_synced LONG, deleted INT DEFAULT 0)");

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        switch (oldVersion) {}
    }


}

