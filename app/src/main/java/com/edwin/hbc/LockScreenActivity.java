package com.edwin.hbc;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.amirarcane.lockscreen.activity.EnterPinActivity;
import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.orhanobut.dialogplus.DialogPlus;
import com.orhanobut.dialogplus.OnClickListener;
import com.orhanobut.dialogplus.OnDismissListener;
import com.orhanobut.dialogplus.ViewHolder;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

public class LockScreenActivity extends AppCompatActivity {

    private static final int REQUEST_CODE = 7868;
    private Patient myPatient;
    private boolean reset = false; //TODO: change back to false

    private LinearLayout progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lock_screen);

        progress = findViewById(R.id.progress_container);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            reset = extras.getBoolean("reset");
        }

        myPatient = SharedPreferenceManager.getInstance(getApplicationContext()).getPatient();

        if (!reset) {
            Intent intent = new Intent(this, EnterPinActivity.class);
            startActivityForResult(intent, REQUEST_CODE);
        } else {
            Intent intent = EnterPinActivity.getIntent(getApplicationContext(), reset);
            startActivityForResult(intent, REQUEST_CODE);
            Toast.makeText(LockScreenActivity.this, "Create a new PIN", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {

        switch (requestCode) {
            case REQUEST_CODE:
                Log.d("result_code", String.valueOf(resultCode));
                if (resultCode == EnterPinActivity.RESULT_BACK_PRESSED) {
                    exit_dialog(LockScreenActivity.this, R.layout.lock_screen_dialog, false);

                } else if (resultCode == EnterPinActivity.RESULT_OK) {
                    if (reset) {
                        Toast.makeText(LockScreenActivity.this, "New PIN created successfully", Toast.LENGTH_LONG).show();
                    }

                    finish();
                    Intent intent = new Intent(this, HomeActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                }
                break;
            default:
                super.onActivityResult(requestCode, resultCode, data);

        }
    }

    public void exit_dialog(final Context context, int layout, Boolean cancellable) {
        final Boolean listener = true;
        ViewHolder viewHolder = new ViewHolder(layout);

        final DialogPlus dialog = DialogPlus.newDialog(context)
                .setExpanded(false)  // This will enable the expand feature, (similar to android L share dialog)
                .setGravity(Gravity.CENTER)
                .setContentHolder(viewHolder)
                .setCancelable(cancellable)
                .setFooter(R.layout.dialog_footer)
                .setOnClickListener(new OnClickListener() {
                    @Override
                    public void onClick(DialogPlus dialog, View view) {
                        if (view.getId() == R.id.footer_close_button) {
                            dialog.dismiss();
                            Intent intent = new Intent(getApplicationContext(), EnterPinActivity.class);
                            startActivityForResult(intent, REQUEST_CODE);

                        } else if (view.getId() == R.id.forgotBtn) {
                            dialog.dismiss();
                            //warning_dialog(LockScreenActivity.this, R.layout.general_dialog, "Reset your PIN", "We will send a verification code to " + myPatient.getPatient_email(), R.drawable.ic_error_black_24dp, true);

                            send_reset_request();

                        } else if (view.getId() == R.id.exitBtn) {
                            finish();
                        }
                    }
                })
                .create();


        Button closeButton = dialog.getFooterView().findViewById(R.id.footer_close_button);
        closeButton.setText("Cancel");

        Button confirmButton = dialog.getFooterView().findViewById(R.id.footer_confirm_button);
        confirmButton.setVisibility(View.GONE);

        dialog.show();
    }

    private void send_reset_request() {

        String url = "https://easycareapp.000webhostapp.com/api/reset_pin/";

        url += myPatient.getPatient_id();


        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {
                stopLoader();
                finish();
                Intent intent = new Intent(getApplicationContext(), ResetVerificationActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);

            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                stopLoader();

                String errMsg = "Unknown error.";


                if (error instanceof NetworkError) {
                    Toast.makeText(LockScreenActivity.this, "No internet connection. Will retry once a connection is established.", Toast.LENGTH_LONG).show();

                } else if (error instanceof TimeoutError) {
                    //new patient

                } else {
                    NetworkResponse response = error.networkResponse;


                    if (response != null) {
                        int statusCode = response.statusCode;

                        switch (statusCode) {
                            case 404:
                                Toast.makeText(LockScreenActivity.this, "Server not found", Toast.LENGTH_SHORT).show();
                                break;
                            case 204: //new patient

                                break;
                            default:
                                Toast.makeText(LockScreenActivity.this, "Unknown error", Toast.LENGTH_SHORT).show();
                                break;
                        }
                    }
                }

                Intent intent = new Intent(getApplicationContext(), EnterPinActivity.class);
                startActivityForResult(intent, REQUEST_CODE);
            }
        }) {

            /**
             * Passing some request headers
             */
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<String, String>();
                //headers.put("Content-Type", "application/json");
                headers.put("Accept", "application/json");
                return headers;
            }

        };

        request.setRetryPolicy(new DefaultRetryPolicy(
                0,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        MySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
        startLoader();
    }

    public void warning_dialog(final Context context, int layout, String title, String content, int icon, Boolean cancellable) {
        Boolean returnValue = false;
        ViewHolder viewHolder = new ViewHolder(layout);

        final DialogPlus dialog = DialogPlus.newDialog(context)
                .setExpanded(false)  // This will enable the expand feature, (similar to android L share dialog)
                .setGravity(Gravity.CENTER)
                .setContentHolder(viewHolder)
                .setCancelable(cancellable)
                .setHeader(R.layout.dialog_header)
                .setFooter(R.layout.dialog_footer)
                .setOnClickListener(new OnClickListener() {
                    @Override
                    public void onClick(DialogPlus dialog, View view) {
                        if (view.getId() == R.id.footer_close_button) {
                            dialog.dismiss();
                        } else if (view.getId() == R.id.footer_confirm_button) {

                            send_reset_request();

                            dialog.dismiss();
                        }
                    }
                })
                .create();


        //set title

        ViewHolder headerHolder = new ViewHolder(R.layout.dialog_header);
        TextView titleView = dialog.getHeaderView().findViewById(R.id.dialog_header_title);
        titleView.setText(title);

        Button closeButton = dialog.getFooterView().findViewById(R.id.footer_close_button);
        closeButton.setText("Cancel");

        Button confirmButton = dialog.getFooterView().findViewById(R.id.footer_confirm_button);
        confirmButton.setText("Continue");

        //set text
        TextView contentText = dialog.getHolderView().findViewById(R.id.dialog_content_text);
        if (content != null) {
            contentText.setText(content);
        }

        //set icon
        if (icon > 0) {
            RelativeLayout dialog_icon = dialog.getHolderView().findViewById(R.id.dialog_icon);
            dialog_icon.setBackground(ResourcesCompat.getDrawable(getResources(), icon, context.getTheme()));
        }

        dialog.show();
    }

    private void startLoader() {
        progress.setVisibility(View.VISIBLE);
    }

    private void stopLoader() {
        progress.setVisibility(View.GONE);
    }
}