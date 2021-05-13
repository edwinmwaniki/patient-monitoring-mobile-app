package com.edwin.hbc;

public class Patient {
    int patient_id;
    String patient_f_name;
    String patient_l_name;
    String patient_email;
    String patient_phone_code;
    String patient_phone_num;
    String patient_dob;
    String patient_geolocation;

    public String getPatient_fcm_token() {
        return patient_fcm_token;
    }

    String patient_fcm_token;

    public Long getDate_registered() {
        return date_registered;
    }

    Long date_registered;

    public Long getLast_symptom_submit() {
        return last_symptom_submit;
    }

    Long last_symptom_submit;

    public String getCurrent_status() {
        return current_status;
    }

    String current_status;
    int patient_hcw_approved;

    public int getPending() {
        return pending;
    }

    int pending;


    public Patient(int patient_id, String patient_f_name, String patient_l_name, String patient_email,
                   String patient_phone_code, String patient_phone_num, String patient_dob,
                   String patient_geolocation, String current_status, int patient_hcw_approved,
                   long date_registered, String fcm_token, Long last_symptom_submit, int pending) {
        this.patient_id = patient_id;
        this.patient_f_name = patient_f_name;
        this.patient_l_name = patient_l_name;
        this.patient_email = patient_email;
        this.patient_phone_code = patient_phone_code;
        this.patient_phone_num = patient_phone_num;
        this.patient_dob = patient_dob;
        this.patient_geolocation = patient_geolocation;
        this.patient_hcw_approved = patient_hcw_approved;
        this.current_status = current_status;
        this.date_registered = date_registered;
        this.patient_fcm_token = fcm_token;
        this.last_symptom_submit = last_symptom_submit;
        this.pending = pending;
    }

    public int getPatient_id() {
        return patient_id;
    }

    public String getPatient_f_name() {
        return patient_f_name;
    }

    public String getPatient_l_name() {
        return patient_l_name;
    }

    public String getPatient_email() {
        return patient_email;
    }

    public String getPatient_phone_code() {
        return patient_phone_code;
    }

    public String getPatient_phone_num() {
        return patient_phone_num;
    }

    public String getPatient_dob() {
        return patient_dob;
    }

    public String getPatient_geolocation() {
        return patient_geolocation;
    }

    public int getPatient_hcw_approved() {
        return patient_hcw_approved;
    }

}
