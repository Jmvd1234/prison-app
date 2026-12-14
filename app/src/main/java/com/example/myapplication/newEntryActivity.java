package com.example.myapplication;

import android.widget.ArrayAdapter;
import android.widget.Spinner;

import com.google.android.material.materialswitch.MaterialSwitch;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapplication.db.AppDatabase;
import com.example.myapplication.db.Profile;
import com.example.myapplication.db.ProfileDao;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointBackward;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.datepicker.MaterialPickerOnPositiveButtonClickListener;
import com.google.android.material.snackbar.Snackbar;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Locale;

public class newEntryActivity extends LocalizedActivity {

    EditText inputFirstName;
    EditText inputLastName;

    EditText inputLEADate;
    EditText inputCommitmentDate;

    EditText inputMinYears;
    EditText inputMinMonths;
    EditText inputMinDays;

    EditText inputMaxYears;
    EditText inputMaxMonths;
    EditText inputMaxDays;

    EditText inputDeductionRaw;

    Spinner inputSTAL;

    MaterialSwitch disqualifiedTASwitch;


    Button saveEntryButton;
    Button deleteEntryButton;

    SharedPreferences sp;

    AppDatabase db;
    ProfileDao profileDao;
    ConstraintLayout layout;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_new_entry);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        inputFirstName = findViewById(R.id.inputFirstName);
        inputLastName = findViewById(R.id.inputLastName);

        inputLEADate = findViewById(R.id.inputLEADate);
        inputCommitmentDate = findViewById(R.id.inputCommitmentDate);

        inputMinYears = findViewById(R.id.inputMinYears);
        inputMinMonths = findViewById(R.id.inputMinMonths);
        inputMinDays = findViewById(R.id.inputMinDays);

        inputMaxYears = findViewById(R.id.inputMaxYears);
        inputMaxMonths = findViewById(R.id.inputMaxMonths);
        inputMaxDays = findViewById(R.id.inputMaxDays);

        inputDeductionRaw = findViewById(R.id.inputDeductionRaw);

        inputSTAL = findViewById(R.id.inputSTAL);

        disqualifiedTASwitch = findViewById(R.id.disqualifiedTASwitch);


        //Onclick listeners to input/edit the different  dates.
        inputLEADate.setOnClickListener(v -> {
            showDatePickerDialog(
                    inputLEADate,
                    getString(R.string.select_lea_date)
            );
        });

        inputCommitmentDate.setOnClickListener(v -> {
            showDatePickerDialog(
                    inputCommitmentDate,
                    getString(R.string.commitment_date)
            );
        });

        saveEntryButton = findViewById(R.id.saveEntryButton);
        saveEntryButton.setOnClickListener(v -> {
            saveProfile();
        });

        deleteEntryButton = findViewById(R.id.deleteEntryButton);
        deleteEntryButton.setOnClickListener(v -> {
            finish();
        });

        sp = getSharedPreferences("user_session", Context.MODE_PRIVATE);

        db = AppDatabase.getInstance(this.getApplicationContext());
        profileDao = db.ProfileDao();

        layout = findViewById(R.id.main);

        //STAL is a special type of deduction
        //Basically removes a percentage of an inmate's deduction based on different scenarios
        //which are presented here
        String[] stalOptions = {
                getString(R.string.stal_none),
                getString(R.string.stal_returned),
                getString(R.string.stal_did_not_leave)
        };

        ArrayAdapter<String> stalAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                stalOptions
        );

        stalAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        inputSTAL.setAdapter(stalAdapter);

        //Along with subtracting the other time allowances
        //This function means that it should also not accept inputs
        //from the STAL dropdown
        //Value preserved BUT does not mean it will be used in the calculations
        disqualifiedTASwitch.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {

                    inputSTAL.setEnabled(!isChecked);

                }
        );

    }

    //two inputs: the id of the field being edited, and the title of the date picker
    private void showDatePickerDialog(EditText target, String title) {

        MaterialDatePicker<Long> materialDatePicker =
                MaterialDatePicker.Builder.datePicker()
                        .setTitleText(title)
                        .setSelection(
                                MaterialDatePicker.todayInUtcMilliseconds()
                        )
                        .build();

        materialDatePicker.addOnPositiveButtonClickListener(selection -> {
            // Use the same stored date format as Edit Profile and Dashboard.
            LocalDate selected = Instant.ofEpochMilli(selection)
                    .atZone(ZoneOffset.UTC)
                    .toLocalDate();
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMM d, uuuu", Locale.US);
            target.setText(selected.format(dateFormatter));
        });

        materialDatePicker.show(
                getSupportFragmentManager(),
                "DATE_PICKER"
        );
    }

    private int getIntOrZero(EditText input) {
        //For the input years, because some of their inputs are optional and should just return zero
        //therefore will just save 0 if they are empty

        if (input.getText().toString().isEmpty()) {
            return 0;
        }

        return Integer.parseInt(
                input.getText().toString()
        );
    }

    private void saveProfile() {

        Profile profile = new Profile();

        profile.userID =
                sp.getLong("currentUserID", -1);



        //saving + validating first name
        if (inputFirstName.getText().toString().trim().isEmpty()) {

            Snackbar.make(
                    layout,
                    getString(R.string.first_name_required),
                    Snackbar.LENGTH_LONG
            ).show();

            return;
        }

        profile.firstName =
                inputFirstName.getText().toString().trim();


        //saving + validating last name
        if (inputLastName.getText().toString().trim().isEmpty()) {

            Snackbar.make(
                    layout,
                    getString(R.string.last_name_required),
                    Snackbar.LENGTH_LONG
            ).show();

            return;
        }

        profile.lastName =
                inputLastName.getText().toString().trim();


        //Validating all dates
        if (inputLEADate.getText().toString().isEmpty()) {

            Snackbar.make(
                    layout,
                    getString(R.string.lea_required),
                    Snackbar.LENGTH_LONG
            ).show();

            return;
        }

        if (inputCommitmentDate.getText().toString().isEmpty()) {

            Snackbar.make(
                    layout,
                    getString(R.string.commitment_required),
                    Snackbar.LENGTH_LONG
            ).show();

            return;
        }


        profile.leaArrestDate =
                inputLEADate.getText().toString();

        profile.commitmentDate =
                inputCommitmentDate.getText().toString();


        //getting minimum penalty times
        profile.minYears =
                getIntOrZero(inputMinYears);

        profile.minMonths =
                getIntOrZero(inputMinMonths);

        profile.minDays =
                getIntOrZero(inputMinDays);


        if (profile.minYears
                + profile.minMonths
                + profile.minDays == 0) {

            Snackbar.make(
                    layout,
                    getString(R.string.min_penalty_required),
                    Snackbar.LENGTH_LONG
            ).show();

            return;
        }



        //getting maximum penalty times
        profile.maxYears =
                getIntOrZero(inputMaxYears);

        profile.maxMonths =
                getIntOrZero(inputMaxMonths);

        profile.maxDays =
                getIntOrZero(inputMaxDays);


        if (profile.maxYears
                + profile.maxMonths
                + profile.maxDays == 0) {

            Snackbar.make(
                    layout,
                    getString(R.string.max_penalty_required),
                    Snackbar.LENGTH_LONG
            ).show();

            return;
        }

        String error = ProfileValidator.validateProfile(profile);

        if (error != null) {
            //if an error was returned by the validation method
            Snackbar.make(layout, UiText.getValidationText(this, error), Snackbar.LENGTH_LONG).show();
            //shows the specific error message from the validation method
            return;
        }

        //saving how the switches are triggered
        profile.disqualifiedForTimeAllowances =
                disqualifiedTASwitch.isChecked();



        //Because inputSTAL uses an array for a dropdown
        //can use a switch-case statement for different outcomes
        //Based on the current part of the array selected by the dropdown
        switch (inputSTAL.getSelectedItemPosition()) {

            case 0:
                profile.stalPercent = 0;
                break;

            case 1:
                profile.stalPercent = 20;
                break;

            case 2:
                profile.stalPercent = 40;
                break;
        }



        //storing extra adjustments
        //TODO: Make sense of these
        profile.deductionDays =
                getIntOrZero(inputDeductionRaw);


        profile.image_path = "";



        //Saving everything to Room
        new Thread(() -> {

            profileDao.insertProfile(profile);

            runOnUiThread(() -> finish());

        }).start();
    }

    public void goHomeNE(View v){
        finish();
    }
    //tooltip method
    public void showHelp(View v) {
        new AlertDialog.Builder(this)
                //gets relevant string based on the tooltip pressed
                .setMessage(v.getTag().toString())
                //exit tooltip
                .setPositiveButton(R.string.ok, null)
                .show();
    }
}
