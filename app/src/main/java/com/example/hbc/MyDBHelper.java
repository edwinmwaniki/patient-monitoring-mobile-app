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
    public static final String PRESCRIPTIONS_TABLE_NAME = "tbl_prescriptions";
    public static final String FLIGHTS_TABLE_NAME = "tbl_flights";
    public static final String REMINDERS_TABLE_NAME = "tbl_prescription_reminders";

    public static final int DB_VERSION = 3;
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

        db.execSQL("CREATE TABLE " + PRESCRIPTIONS_TABLE_NAME + " (`prescription_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
                " `drug_remedy_name` VARCHAR, `prescription_description` VARCHAR, `prescription_dosage` VARCHAR, " +
                " `prescription_frequency` INT, `prescription_duration` INT, `prescription_date` LONG, " +
                " `server_id` INTEGER, `last_update` LONG, `deleted` int DEFAULT 0)");

        db.execSQL("CREATE TABLE " + FLIGHTS_TABLE_NAME + " (`_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
                " `flight_number` VARCHAR, `seat_number` VARCHAR, `airline` VARCHAR, " +
                " `arrival_date` LONG, `server_id` INTEGER, `date_created` LONG, `last_update` LONG, `synced` int DEFAULT 0, `deleted` int DEFAULT 0)");

        db.execSQL("CREATE TABLE " + REMINDERS_TABLE_NAME + " (`reminder_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
                " `prescription_id` VARCHAR, `reminder_time` LONG, `notification_id` int, `last_update` LONG, " +
                "`deleted` int DEFAULT 0)");

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        switch (oldVersion) {
            case 1:
                db.execSQL("CREATE TABLE IF NOT EXISTS tbl_contacts2 AS SELECT * FROM " + CONTACTS_TABLE_NAME);
                db.execSQL("DROP TABLE IF EXISTS " + CONTACTS_TABLE_NAME);
                db.execSQL("CREATE TABLE IF NOT EXISTS tbl_daily_symptoms2 AS SELECT * FROM " + SYMPTOMS_TABLE_NAME);
                db.execSQL("DROP TABLE IF EXISTS " + SYMPTOMS_TABLE_NAME);

                onCreate(db);

                db.execSQL("INSERT INTO " + CONTACTS_TABLE_NAME + " (_id, contact_name, contact_phone, contact_email, date_of_contact, place_of_contact, date_created, synced, date_synced, deleted)" +
                        " SELECT _id, contact_name, contact_phone, contact_email, date_of_contact, place_of_contact, date_created, synced, date_synced, deleted FROM tbl_contacts2");
                db.execSQL("DROP TABLE IF EXISTS tbl_contacts2");

                db.execSQL("INSERT INTO " + SYMPTOMS_TABLE_NAME + " (_id, morning_temperature_reading, evening_temperature_reading, chills, cough, sore_throat, difficulty_breathing, fatigue, body_aches, headache, loss_of_taste_smell, running_nose, nausea_vomiting, diarrhoea, skin_rash, other_symptoms_presenting, date_captured, synced, date_synced, deleted)" +
                        " SELECT _id, morning_temperature_reading, evening_temperature_reading, chills, cough, sore_throat, difficulty_breathing, fatigue, body_aches, headache, loss_of_taste_smell, running_nose, nausea_vomiting, diarrhoea, skin_rash, other_symptoms_presenting, date_captured, synced, date_synced, deleted FROM tbl_daily_symptoms2");
                db.execSQL("DROP TABLE IF EXISTS tbl_daily_symptoms2");

            case 2: //add prescriptions table
                db.execSQL("CREATE TABLE IF NOT EXISTS tbl_contacts2 AS SELECT * FROM " + CONTACTS_TABLE_NAME);
                db.execSQL("DROP TABLE IF EXISTS " + CONTACTS_TABLE_NAME);
                db.execSQL("CREATE TABLE IF NOT EXISTS tbl_daily_symptoms2 AS SELECT * FROM " + SYMPTOMS_TABLE_NAME);
                db.execSQL("DROP TABLE IF EXISTS " + SYMPTOMS_TABLE_NAME);
                db.execSQL("CREATE TABLE IF NOT EXISTS tbl_prescriptions2 AS SELECT * FROM " + PRESCRIPTIONS_TABLE_NAME);
                db.execSQL("DROP TABLE IF EXISTS " + PRESCRIPTIONS_TABLE_NAME);

                onCreate(db);

                db.execSQL("INSERT INTO " + CONTACTS_TABLE_NAME + " (_id, contact_name, contact_phone, contact_email, date_of_contact, place_of_contact, date_created, synced, date_synced, deleted)" +
                        " SELECT _id, contact_name, contact_phone, contact_email, date_of_contact, place_of_contact, date_created, synced, date_synced, deleted FROM tbl_contacts2");
                db.execSQL("DROP TABLE IF EXISTS tbl_contacts2");

                db.execSQL("INSERT INTO " + SYMPTOMS_TABLE_NAME + " (_id, morning_temperature_reading, evening_temperature_reading, chills, cough, sore_throat, difficulty_breathing, fatigue, body_aches, headache, loss_of_taste_smell, running_nose, nausea_vomiting, diarrhoea, skin_rash, other_symptoms_presenting, date_captured, synced, date_synced, deleted)" +
                        " SELECT _id, morning_temperature_reading, evening_temperature_reading, chills, cough, sore_throat, difficulty_breathing, fatigue, body_aches, headache, loss_of_taste_smell, running_nose, nausea_vomiting, diarrhoea, skin_rash, other_symptoms_presenting, date_captured, synced, date_synced, deleted FROM tbl_daily_symptoms2");
                db.execSQL("DROP TABLE IF EXISTS tbl_daily_symptoms2");

                db.execSQL("INSERT INTO " + PRESCRIPTIONS_TABLE_NAME + " (prescription_id, drug_remedy_name, prescription_description, prescription_dosage, prescription_frequency, prescription_duration, prescription_date, server_id, last_update, deleted)" +
                        " SELECT prescription_id, drug_remedy_name, prescription_description, prescription_dosage, prescription_frequency, prescription_duration, prescription_date, server_id, last_update, deleted FROM tbl_prescriptions2");
                db.execSQL("DROP TABLE IF EXISTS tbl_prescriptions2");

            case 3: //add flights table
                db.execSQL("CREATE TABLE IF NOT EXISTS tbl_contacts2 AS SELECT * FROM " + CONTACTS_TABLE_NAME);
                db.execSQL("DROP TABLE IF EXISTS " + CONTACTS_TABLE_NAME);
                db.execSQL("CREATE TABLE IF NOT EXISTS tbl_daily_symptoms2 AS SELECT * FROM " + SYMPTOMS_TABLE_NAME);
                db.execSQL("DROP TABLE IF EXISTS " + SYMPTOMS_TABLE_NAME);
                db.execSQL("CREATE TABLE IF NOT EXISTS tbl_prescriptions2 AS SELECT * FROM " + PRESCRIPTIONS_TABLE_NAME);
                db.execSQL("DROP TABLE IF EXISTS " + PRESCRIPTIONS_TABLE_NAME);
                db.execSQL("CREATE TABLE IF NOT EXISTS tbl_flights2 AS SELECT * FROM " + FLIGHTS_TABLE_NAME);
                db.execSQL("DROP TABLE IF EXISTS " + FLIGHTS_TABLE_NAME);

                onCreate(db);

                db.execSQL("INSERT INTO " + CONTACTS_TABLE_NAME + " (_id, contact_name, contact_phone, contact_email, date_of_contact, place_of_contact, date_created, synced, date_synced, deleted)" +
                        " SELECT _id, contact_name, contact_phone, contact_email, date_of_contact, place_of_contact, date_created, synced, date_synced, deleted FROM tbl_contacts2");
                db.execSQL("DROP TABLE IF EXISTS tbl_contacts2");

                db.execSQL("INSERT INTO " + SYMPTOMS_TABLE_NAME + " (_id, morning_temperature_reading, evening_temperature_reading, chills, cough, sore_throat, difficulty_breathing, fatigue, body_aches, headache, loss_of_taste_smell, running_nose, nausea_vomiting, diarrhoea, skin_rash, other_symptoms_presenting, date_captured, synced, date_synced, deleted)" +
                        " SELECT _id, morning_temperature_reading, evening_temperature_reading, chills, cough, sore_throat, difficulty_breathing, fatigue, body_aches, headache, loss_of_taste_smell, running_nose, nausea_vomiting, diarrhoea, skin_rash, other_symptoms_presenting, date_captured, synced, date_synced, deleted FROM tbl_daily_symptoms2");
                db.execSQL("DROP TABLE IF EXISTS tbl_daily_symptoms2");

                db.execSQL("INSERT INTO " + PRESCRIPTIONS_TABLE_NAME + " (prescription_id, drug_remedy_name, prescription_description, prescription_dosage, prescription_frequency, prescription_duration, prescription_date, server_id, last_update, deleted)" +
                        " SELECT prescription_id, drug_remedy_name, prescription_description, prescription_dosage, prescription_frequency, prescription_duration, prescription_date, server_id, last_update, deleted FROM tbl_prescriptions2");
                db.execSQL("DROP TABLE IF EXISTS tbl_prescriptions2");

                db.execSQL("INSERT INTO " + FLIGHTS_TABLE_NAME + " (_id, flight_number, seat_number, airline, arrival_date, server_id, date_created, last_update, synced, deleted)" +
                        " SELECT _id, flight_number, seat_number, airline, arrival_date, server_id, date_created, last_update, synced, deleted FROM tbl_flights2");
                db.execSQL("DROP TABLE IF EXISTS tbl_flights2");

                //case 4: //add reminders table
                break;
        }
    }


}

