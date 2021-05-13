package com.edwin.hbc;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.RelativeLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class FlightListAdapter extends ArrayAdapter<AllFlightsFragment.MyFlight> {
    private final Context context;
    private final ArrayList<AllFlightsFragment.MyFlight> data;
    private final int layoutResourceId;

    public FlightListAdapter(Context context, int layoutResourceId, ArrayList<AllFlightsFragment.MyFlight> data) {
        super(context, layoutResourceId, data);
        this.context = context;
        this.data = data;
        this.layoutResourceId = layoutResourceId;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View row = convertView;
        FlightListAdapter.ViewHolder holder = null;


        if (row == null) {
            row = LayoutInflater.from(this.context).inflate(layoutResourceId, parent, false);

            holder = new ViewHolder();
            holder.flightNumTxt = row.findViewById(R.id.contact_name);
            holder.seatNumTxt = row.findViewById(R.id.contact_phone);
            holder.arrivalDateTxt = row.findViewById(R.id.date_of_contact);
            holder.airlineTxt = row.findViewById(R.id.place_of_contact);
            holder.errorIcon = row.findViewById(R.id.sync_error);

            row.setTag(holder);
        } else {
            holder = (ViewHolder) row.getTag();
        }

        final AllFlightsFragment.MyFlight myFlight = data.get(position);

        holder.flightNumTxt.setText(myFlight.getFlight_number());
        holder.seatNumTxt.setText(myFlight.getSeat_number());
        holder.airlineTxt.setText(myFlight.getAirline());

        String dateString = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date(myFlight.getArrival_date()));
        dateString = "on " + dateString;

        holder.arrivalDateTxt.setText(dateString);

        if (myFlight.getSynced() == 0) {
            holder.errorIcon.setVisibility(View.VISIBLE);
        } else {
            holder.errorIcon.setVisibility(View.GONE);
        }

        return row;
    }

    static class ViewHolder {
        TextView flightNumTxt, seatNumTxt, arrivalDateTxt, airlineTxt;
        RelativeLayout errorIcon;
    }
}
