package com.edwin.hbc;

import android.content.Context;
import android.content.SharedPreferences;

public class SharedPreferenceManager {
    public static final String SHARED_PREF_NAME = "hbcpref";
    public static final String KEY_PATIENT_ID = "keypatientid";
    private static final String KEY_PATIENT_F_NAME = "keypatientfname";
    private static final String KEY_PATIENT_L_NAME = "keypatientlname";
    private static final String KEY_PATIENT_PHONE_CODE = "keypatientphonecode";
    private static final String KEY_PATIENT_PHONE = "keypatientphone";
    private static final String KEY_PATIENT_EMAIL = "keypatientemail";
    private static final String KEY_PATIENT_DOB = "keypatientdob";
    private static final String KEY_PATIENT_GEOLOCATION = "keypatientgeo";
    private static final String KEY_PATIENT_APPROVED = "keypatientapproved";
    private static final String KEY_PATIENT_CURRENT_STATUS = "keycurrentstatus";
    private static final String KEY_PATIENT_REGISTRATION_DATE = "keyregistrationdate";
    public static final String KEY_PATIENT_FCM_TOKEN = "keyfcmtoken";
    public static final String KEY_PATIENT_LAST_SYMPTOM_SUBMIT_DATE = "keylastsubmit";
    public static final String KEY_PATIENT_PENDING = "keypending";

    private static SharedPreferenceManager mInstance;
    private static Context mCtx;

    private SharedPreferenceManager(Context context) {
        mCtx = context;
    }

    public static synchronized SharedPreferenceManager getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new SharedPreferenceManager(context);
        }
        return mInstance;
    }

    //method to let the user login
    //this method will store the user data in shared preferences
    public void userLogin(Patient patient) {
        SharedPreferences sharedPreferences = mCtx.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt(KEY_PATIENT_ID, patient.getPatient_id());
        editor.putString(KEY_PATIENT_F_NAME, patient.getPatient_f_name());
        editor.putString(KEY_PATIENT_L_NAME, patient.getPatient_l_name());
        editor.putString(KEY_PATIENT_PHONE_CODE, patient.getPatient_phone_code());
        editor.putString(KEY_PATIENT_PHONE, patient.getPatient_phone_num());
        editor.putString(KEY_PATIENT_EMAIL, patient.getPatient_email());
        editor.putString(KEY_PATIENT_DOB, patient.getPatient_dob());
        editor.putString(KEY_PATIENT_GEOLOCATION, patient.getPatient_geolocation());
        editor.putInt(KEY_PATIENT_APPROVED, patient.getPatient_hcw_approved());
        editor.putString(KEY_PATIENT_CURRENT_STATUS, patient.getCurrent_status());
        editor.putLong(KEY_PATIENT_REGISTRATION_DATE, patient.getDate_registered());
        editor.putString(KEY_PATIENT_FCM_TOKEN, patient.getPatient_fcm_token());
        editor.putInt(KEY_PATIENT_PENDING, patient.getPending());
        editor.apply();
    }

    public void updateCurrentStatus(String current_status) {
        SharedPreferences sharedPreferences = mCtx.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_PATIENT_CURRENT_STATUS, current_status);
        editor.apply();
    }

    public void updateGeolocation(String location) {
        SharedPreferences sharedPreferences = mCtx.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_PATIENT_GEOLOCATION, location);
        editor.apply();
    }

    public void updateFCMtoken(String fcmtoken) {
        SharedPreferences sharedPreferences = mCtx.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_PATIENT_FCM_TOKEN, fcmtoken);
        editor.apply();
    }

    public void updateLastSubmitDate(Long date) {
        SharedPreferences sharedPreferences = mCtx.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putLong(KEY_PATIENT_LAST_SYMPTOM_SUBMIT_DATE, date);
        editor.apply();
    }


    //this method will checker whether user is already logged in or not
    public boolean isLoggedIn() {
        SharedPreferences sharedPreferences = mCtx.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        return sharedPreferences.getInt(KEY_PATIENT_ID, 0) > 0;
    }

    //this method will give the logged in user
    public Patient getPatient() {
        SharedPreferences sharedPreferences = mCtx.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        return new Patient(
                sharedPreferences.getInt(KEY_PATIENT_ID, 0),
                sharedPreferences.getString(KEY_PATIENT_F_NAME, null),
                sharedPreferences.getString(KEY_PATIENT_L_NAME, null),
                sharedPreferences.getString(KEY_PATIENT_EMAIL, null),
                sharedPreferences.getString(KEY_PATIENT_PHONE_CODE, null),
                sharedPreferences.getString(KEY_PATIENT_PHONE, null),
                sharedPreferences.getString(KEY_PATIENT_DOB, null),
                sharedPreferences.getString(KEY_PATIENT_GEOLOCATION, null),
                sharedPreferences.getString(KEY_PATIENT_CURRENT_STATUS, null),
                sharedPreferences.getInt(KEY_PATIENT_APPROVED, -1),
                sharedPreferences.getLong(KEY_PATIENT_REGISTRATION_DATE, 0),
                sharedPreferences.getString(KEY_PATIENT_FCM_TOKEN, null),
                sharedPreferences.getLong(KEY_PATIENT_LAST_SYMPTOM_SUBMIT_DATE, 0),
                sharedPreferences.getInt(KEY_PATIENT_PENDING, -1)
        );
    }

    //this method will logout the user
    public void logout() {
        SharedPreferences sharedPreferences = mCtx.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove(KEY_PATIENT_ID);
        //editor.clear();
        editor.commit();
        /*Intent intent = new Intent(mCtx, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        mCtx.startActivity(intent);*/
    }
}
