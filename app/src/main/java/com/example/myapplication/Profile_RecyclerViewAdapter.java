package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class Profile_RecyclerViewAdapter
        extends RecyclerView.Adapter<
        Profile_RecyclerViewAdapter.MyViewHolder> {

    Context context;
    ArrayList<profileModel> profileModels;


    public Profile_RecyclerViewAdapter(
            Context context,
            ArrayList<profileModel> profileModels) {

        this.context = context;
        this.profileModels = profileModels;
    }


    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        //inflater turns the xml row layout into a view that can be dynamically displayed by java
        LayoutInflater inflater =
                LayoutInflater.from(context);

        View view = inflater.inflate(
                R.layout.recycler_view_row,
                parent,
                false
        );

        return new MyViewHolder(view);
    }


    @Override
    public void onBindViewHolder(
            @NonNull MyViewHolder holder,
            int position) {

        profileModel profile =
                profileModels.get(position);



        //profile details
        holder.imageView.setImageResource(profile.getImage());

        holder.firstName.setText(context.getString(R.string.profile_first_name, profile.getFirstName()));

        holder.lastName.setText(context.getString(R.string.profile_last_name, profile.getLastName()));


        //dates:
        holder.leaArrestDate.setText(context.getString(R.string.profile_lea_date, profile.getLEAArrestDate()));


        holder.commitmentDate.setText(context.getString(
                R.string.profile_commitment_date, profile.getCommitmentDate()));


        //time remaining
        holder.minTime.setText(context.getString(R.string.profile_min_time, UiText.getDurationText(context, profile.getMinTimeRemaining()), profile.getMinRemainingDays()));

        holder.maxTime.setText(context.getString(R.string.profile_max_time, UiText.getDurationText(context, profile.getMaxTimeRemaining()), profile.getMaxRemainingDays()));


        //suggested action
        holder.suggestedAction.setText(context.getString(R.string.profile_action, UiText.getActionText(context, profile.getSuggestedAction())));



        holder.editEntryButton.setOnClickListener(v ->
                openProfileActivity(holder, editProfileActivity.class));

        holder.viewBreakdownButton.setOnClickListener(v ->
                openProfileActivity(holder, breakdownActivity.class));
    }

    private void openProfileActivity(MyViewHolder holder, Class<?> activityClass) {
        int currentPosition = holder.getBindingAdapterPosition();

        if (currentPosition == RecyclerView.NO_POSITION) {
            return;
        }

        profileModel clickedProfile = profileModels.get(currentPosition);
        Intent intent = new Intent(context, activityClass);
        intent.putExtra("profileID", clickedProfile.getProfileID());
        context.startActivity(intent);
    }


    @Override
    public int getItemCount() {
        return profileModels.size();
    }


    public static class MyViewHolder
            extends RecyclerView.ViewHolder {

        ImageView imageView;

        TextView firstName;
        TextView lastName;

        TextView leaArrestDate;
        TextView commitmentDate;

        TextView minTime;
        TextView maxTime;

        TextView suggestedAction;

        Button editEntryButton;
        Button viewBreakdownButton;


        //holds all the different views for one recycler view row
        public MyViewHolder(
                @NonNull View itemView) {

            super(itemView);


            imageView =
                    itemView.findViewById(
                            R.id.imageView
                    );

            firstName =
                    itemView.findViewById(
                            R.id.firstNameBox
                    );

            lastName =
                    itemView.findViewById(
                            R.id.lastNameBox
                    );

            leaArrestDate =
                    itemView.findViewById(
                            R.id.leaArrestDateBox
                    );

            commitmentDate =
                    itemView.findViewById(
                            R.id.commitmentDateBox
                    );

            minTime =
                    itemView.findViewById(
                            R.id.minTimeBox
                    );

            maxTime =
                    itemView.findViewById(
                            R.id.maxTimeBox
                    );

            suggestedAction =
                    itemView.findViewById(
                            R.id.actionBox
                    );

            editEntryButton =
                    itemView.findViewById(
                            R.id.editEntryButton
                    );

            viewBreakdownButton =
                    itemView.findViewById(
                            R.id.viewBreakdownButton
                    );
        }
    }
}
