package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapplication.db.AppDatabase;
import com.example.myapplication.db.Profile;
import com.example.myapplication.db.ProfileDao;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.snackbar.Snackbar;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public class editProfileActivity extends LocalizedActivity {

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

    AppDatabase db;
    ProfileDao profileDao;

    ConstraintLayout layout;

    int profileID;
    Profile profile;

    DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern(
                    "MMM d, uuuu",
                    Locale.US
            );


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_profile);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        profileID = getIntent().getIntExtra("profileID", -1);
        //storing the profileID transferred from the recyclerview

        if (profileID == -1) {
            finish();
            return;
        }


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


        saveEntryButton = findViewById(R.id.saveEntryButton);
        deleteEntryButton = findViewById(R.id.deleteEntryButton);

        layout = findViewById(R.id.main);


        db = AppDatabase.getInstance(this.getApplicationContext());
        profileDao = db.ProfileDao();

        profile = profileDao.getProfileByProfileID(profileID);

        if (profile == null) {
            Snackbar.make(layout, getString(R.string.profile_not_found), Snackbar.LENGTH_LONG)
                    .show();

            finish();
            return;
        }


        //setting up the STAL dropdown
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



        //if disqualified, STAL is not considered in the calculations
        disqualifiedTASwitch.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {
                    inputSTAL.setEnabled(!isChecked);
                }
        );


        //Setting initial field values
        if (savedInstanceState == null) {
            populateFields();
        }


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


        saveEntryButton.setOnClickListener(v -> {
            saveProfile();
        });

        deleteEntryButton.setOnClickListener(v -> {
            deleteProfile();
        });
    }


    private void populateFields() {

        inputFirstName.setText(profile.firstName);
        inputLastName.setText(profile.lastName);

        inputLEADate.setText(profile.leaArrestDate);
        inputCommitmentDate.setText(profile.commitmentDate);

        inputMinYears.setText(String.valueOf(profile.minYears));
        inputMinMonths.setText(String.valueOf(profile.minMonths));
        inputMinDays.setText(String.valueOf(profile.minDays));

        inputMaxYears.setText(String.valueOf(profile.maxYears));
        inputMaxMonths.setText(String.valueOf(profile.maxMonths));
        inputMaxDays.setText(String.valueOf(profile.maxDays));

        inputDeductionRaw.setText(String.valueOf(profile.deductionDays));


        //Setting initial toggle values
        disqualifiedTASwitch.setChecked(profile.disqualifiedForTimeAllowances);


        inputSTAL.setEnabled(
                !profile.disqualifiedForTimeAllowances
        );


        //Setting initial STAL dropdown value
        if (profile.stalPercent == 20) {
            inputSTAL.setSelection(1);
        }
        else if (profile.stalPercent == 40) {
            inputSTAL.setSelection(2);
        }
        else {
            inputSTAL.setSelection(0);
        }
    }


    private void showDatePickerDialog(EditText target, String title) {

        //by default opens on today's date
        long selectedDate =
                MaterialDatePicker.todayInUtcMilliseconds();


        //if editing an existing date, opens the picker on that date instead
        try {
            LocalDate currentDate =
                    LocalDate.parse(
                            target.getText().toString(),
                            dateFormatter
                    );

            selectedDate =
                    currentDate
                            .atStartOfDay(ZoneOffset.UTC)
                            .toInstant()
                            .toEpochMilli();
        }
        catch (DateTimeParseException ignored) {
        }


        MaterialDatePicker<Long> materialDatePicker =
                MaterialDatePicker.Builder.datePicker()
                        .setTitleText(title)
                        .setSelection(selectedDate)
                        .build();


        materialDatePicker.addOnPositiveButtonClickListener(selection -> {

            LocalDate selected =
                    Instant.ofEpochMilli(selection)
                            .atZone(ZoneOffset.UTC)
                            .toLocalDate();

            target.setText(
                    selected.format(dateFormatter)
            );
        });


        materialDatePicker.show(
                getSupportFragmentManager(),
                "DATE_PICKER"
        );
    }


    private void deleteProfile() {

        new Thread(() -> {

            profileDao.deleteUser(profile);

            runOnUiThread(() -> finish());

        }).start();
    }


    private void saveProfile() {
        /// Note: Need to add more validation. Check valid date order/ranges etc

        if (inputFirstName.getText().toString().trim().isEmpty()) {

            Snackbar.make(layout, getString(R.string.first_name_required), Snackbar.LENGTH_LONG)
                    .setAction(R.string.close, view -> {})
                    .show();

            return;
        }

        profile.firstName =
                inputFirstName.getText().toString().trim();


        if (inputLastName.getText().toString().trim().isEmpty()) {

            Snackbar.make(layout, getString(R.string.last_name_required), Snackbar.LENGTH_LONG)
                    .setAction(R.string.close, view -> {})
                    .show();

            return;
        }

        profile.lastName =
                inputLastName.getText().toString().trim();



        if (inputLEADate.getText().toString().isEmpty()) {

            Snackbar.make(layout, getString(R.string.lea_required), Snackbar.LENGTH_LONG)
                    .setAction(R.string.close, view -> {})
                    .show();

            return;
        }


        if (inputCommitmentDate.getText().toString().isEmpty()) {

            Snackbar.make(layout, getString(R.string.commitment_required), Snackbar.LENGTH_LONG)
                    .setAction(R.string.close, view -> {})
                    .show();

            return;
        }


        profile.leaArrestDate =
                inputLEADate.getText().toString();

        profile.commitmentDate =
                inputCommitmentDate.getText().toString();


        //Default inputs of 0 for the integer inputs
        profile.minYears = getIntOrZero(inputMinYears);
        profile.minMonths = getIntOrZero(inputMinMonths);
        profile.minDays = getIntOrZero(inputMinDays);


        if (profile.minYears
                + profile.minMonths
                + profile.minDays == 0) {

            Snackbar.make(layout, getString(R.string.min_penalty_required), Snackbar.LENGTH_LONG)
                    .setAction(R.string.close, view -> {})
                    .show();

            return;
        }


        profile.maxYears = getIntOrZero(inputMaxYears);
        profile.maxMonths = getIntOrZero(inputMaxMonths);
        profile.maxDays = getIntOrZero(inputMaxDays);


        if (profile.maxYears
                + profile.maxMonths
                + profile.maxDays == 0) {

            Snackbar.make(layout, getString(R.string.max_penalty_required), Snackbar.LENGTH_LONG)
                    .setAction(R.string.close, view -> {})
                    .show();

            return;
        }

        String error = ProfileValidator.validateProfile(profile);

        if (error != null) {
            Snackbar.make(layout, UiText.getValidationText(this, error), Snackbar.LENGTH_LONG).show();
            return;
        }


        profile.disqualifiedForTimeAllowances =
                disqualifiedTASwitch.isChecked();


        //saving the actual STAL percentage rather than dropdown position
        switch (inputSTAL.getSelectedItemPosition()) {

            case 1:
                profile.stalPercent = 20;
                break;

            case 2:
                profile.stalPercent = 40;
                break;

            default:
                profile.stalPercent = 0;
                break;
        }


        profile.deductionDays =
                getIntOrZero(inputDeductionRaw);


        new Thread(() -> {

            profileDao.updateUser(profile);

            runOnUiThread(() -> finish());

        }).start();
    }


    private int getIntOrZero(EditText input) {

        if (input.getText().toString().isEmpty()) {
            return 0;
        }

        return Integer.parseInt(
                input.getText().toString()
        );
    }


    public void goHomeNE(View v) {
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
