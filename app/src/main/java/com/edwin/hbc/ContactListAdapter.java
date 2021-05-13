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

public class ContactListAdapter extends ArrayAdapter<AllContactsFragment.MyContact> {
    private final Context context;
    private final ArrayList<AllContactsFragment.MyContact> data;
    private final int layoutResourceId;

    public ContactListAdapter(Context context, int layoutResourceId, ArrayList<AllContactsFragment.MyContact> data) {
        super(context, layoutResourceId, data);
        this.context = context;
        this.data = data;
        this.layoutResourceId = layoutResourceId;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View row = convertView;
        ContactListAdapter.ViewHolder holder = null;


        if (row == null) {
            row = LayoutInflater.from(this.context).inflate(layoutResourceId, parent, false);

            holder = new ViewHolder();
            holder.nameTxt = row.findViewById(R.id.contact_name);
            holder.phoneTxt = row.findViewById(R.id.contact_phone);
            holder.dateTxt = row.findViewById(R.id.date_of_contact);
            holder.placeTxt = row.findViewById(R.id.place_of_contact);
            holder.errorIcon = row.findViewById(R.id.sync_error);

            row.setTag(holder);
        } else {
            holder = (ViewHolder) row.getTag();
        }

        final AllContactsFragment.MyContact myContact = data.get(position);

        holder.nameTxt.setText(myContact.getContact_name());
        holder.phoneTxt.setText(myContact.getContact_phone());
        holder.placeTxt.setText(myContact.getPlace_of_contact());

        String dateString = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date(myContact.getDate_of_contact()));
        dateString = "on " + dateString;

        holder.dateTxt.setText(dateString);

        if (myContact.getSynced() == 0) {
            holder.errorIcon.setVisibility(View.VISIBLE);
        } else {
            holder.errorIcon.setVisibility(View.GONE);
        }

        return row;
    }

    static class ViewHolder {
        TextView nameTxt, phoneTxt, placeTxt, dateTxt;
        RelativeLayout errorIcon;
    }
}
