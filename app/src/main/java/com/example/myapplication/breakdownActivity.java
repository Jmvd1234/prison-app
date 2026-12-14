package com.example.myapplication;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapplication.db.AppDatabase;
import com.example.myapplication.db.Profile;
import com.example.myapplication.db.ProfileDao;
import com.google.android.material.datepicker.MaterialDatePicker;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

public class breakdownActivity extends LocalizedActivity {

    int profileID;
    Profile profile;
    LocalDate observationDate;
    Button observationDateButton;

    TextView breakdownMinTime;
    TextView breakdownMaxTime;
    TextView breakdownAction;
    TextView minSentenceValue;
    TextView minElapsedValue;
    TextView minStalValue;
    TextView minGctaValue;
    TextView minTastmValue;
    TextView minDeductionsValue;
    TextView minRemainingLabel;
    TextView minRemainingValue;
    TextView maxSentenceValue;
    TextView maxElapsedValue;
    TextView maxStalValue;
    TextView maxGctaValue;
    TextView maxTastmValue;
    TextView maxDeductionsValue;
    TextView maxRemainingLabel;
    TextView maxRemainingValue;

    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern("MMM d, uuuu", Locale.US);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_breakdown);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //getting the profileID passed after pressing viewbreakdown
        profileID = getIntent().getIntExtra("profileID", -1);

        //retrieving the complete stored profile from the database
        ProfileDao profileDao = AppDatabase.getInstance(getApplicationContext()).ProfileDao();
        profile = profileDao.getProfileByProfileID(profileID);
        long currentUserID = getSharedPreferences("user_session", Context.MODE_PRIVATE)
                .getLong("currentUserID", -1);


        findViewById(R.id.breakdownBackButton).setOnClickListener(v -> finish());

        //binding all views to variables so we can set their texts later
        observationDateButton = findViewById(R.id.observationDateButton);
        breakdownMinTime = findViewById(R.id.breakdownMinTime);
        breakdownMaxTime = findViewById(R.id.breakdownMaxTime);
        breakdownAction = findViewById(R.id.breakdownAction);
        minSentenceValue = findViewById(R.id.minSentenceValue);
        minElapsedValue = findViewById(R.id.minElapsedValue);
        minStalValue = findViewById(R.id.minStalValue);
        minGctaValue = findViewById(R.id.minGctaValue);
        minTastmValue = findViewById(R.id.minTastmValue);
        minDeductionsValue = findViewById(R.id.minDeductionsValue);
        minRemainingLabel = findViewById(R.id.minRemainingLabel);
        minRemainingValue = findViewById(R.id.minRemainingValue);
        maxSentenceValue = findViewById(R.id.maxSentenceValue);
        maxElapsedValue = findViewById(R.id.maxElapsedValue);
        maxStalValue = findViewById(R.id.maxStalValue);
        maxGctaValue = findViewById(R.id.maxGctaValue);
        maxTastmValue = findViewById(R.id.maxTastmValue);
        maxDeductionsValue = findViewById(R.id.maxDeductionsValue);
        maxRemainingLabel = findViewById(R.id.maxRemainingLabel);
        maxRemainingValue = findViewById(R.id.maxRemainingValue);

        //setting values of textviews that won't change
        TextView firstName = findViewById(R.id.breakdownFirstName);
        TextView lastName = findViewById(R.id.breakdownLastName);
        TextView leaDate = findViewById(R.id.breakdownLeaDate);
        TextView commitmentDate = findViewById(R.id.breakdownCommitmentDate);
        firstName.setText(getString(R.string.profile_first_name, profile.firstName));
        lastName.setText(getString(R.string.profile_last_name, profile.lastName));
        leaDate.setText(getString(R.string.profile_lea_date, profile.leaArrestDate));
        commitmentDate.setText(getString(R.string.profile_commitment_date, profile.commitmentDate));

        //default observation date is now, but user can set it to before/after
        observationDate = LocalDate.now();
        if (savedInstanceState != null) {
            String savedDate = savedInstanceState.getString("observationDate");
            if (savedDate != null) {
                observationDate = LocalDate.parse(savedDate);
            }
        }

        observationDateButton.setText(observationDate.format(dateFormatter));
        observationDateButton.setOnClickListener(v -> showObservationDatePicker());
        updateBreakdown();
        //every time we change the observation date, we will update the entire breakdown using the calculations for that new date
    }


    private void showObservationDatePicker() {
        //puts the date picker up if the observation date is pressed to change it
        long selectedDate = observationDate.atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli();

        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(getString(R.string.select_observation_date))
                .setSelection(selectedDate)
                .build();

        picker.addOnPositiveButtonClickListener(selection -> {
            observationDate = Instant.ofEpochMilli(selection)
                    .atZone(ZoneOffset.UTC).toLocalDate();
            observationDateButton.setText(observationDate.format(dateFormatter));
            updateBreakdown();
        });

        picker.show(getSupportFragmentManager(), "OBSERVATION_DATE_PICKER");
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (observationDate != null) {
            outState.putString("observationDate", observationDate.toString());
        }
    }

    private void updateBreakdown() {
        //parsing stored database dates into a localdate object that we can use methods
        LocalDate commitmentDate = LocalDate.parse(profile.commitmentDate, dateFormatter);
        LocalDate leaDate = LocalDate.parse(profile.leaArrestDate, dateFormatter);

        //converting sentence months, years, and days into just days so we can work with them
        long minSentenceDays = ChronoUnit.DAYS.between(commitmentDate,
                commitmentDate.plusYears(profile.minYears)
                        .plusMonths(profile.minMonths)
                        .plusDays(profile.minDays));
        long maxSentenceDays = ChronoUnit.DAYS.between(commitmentDate,
                commitmentDate.plusYears(profile.maxYears)
                        .plusMonths(profile.maxMonths)
                        .plusDays(profile.maxDays));

        long elapsedDays = ChronoUnit.DAYS.between(leaDate, observationDate);
        long wholeMonthsElapsed = SentenceCalculator.getWholeMonthsElapsed(commitmentDate, observationDate);

        long minStalDays = 0;
        long maxStalDays = 0;
        //stal is a proportion of the sentence, so is different for the min/max
        long gctaDays = 0;
        long tastmDays = 0;
        //initializing deductions to 0 by default

        if (!profile.disqualifiedForTimeAllowances) {
            minStalDays = SentenceCalculator.calculateSTAL(minSentenceDays, profile.stalPercent);
            maxStalDays = SentenceCalculator.calculateSTAL(maxSentenceDays, profile.stalPercent);
            gctaDays = SentenceCalculator.calculateGCTA(wholeMonthsElapsed);
            tastmDays = SentenceCalculator.calculateTASTM(wholeMonthsElapsed);
        }
        //if not disqualified for time allowances, set values to allowances stored

        long deductionDays = profile.deductionDays;

        //getting minimum remaining days at the particular observation date
        long minRemainingDays = minSentenceDays - elapsedDays - minStalDays - gctaDays - tastmDays + deductionDays;
        //getting maximum remaining days at the particular observation date
        long maxRemainingDays = maxSentenceDays - elapsedDays - maxStalDays - gctaDays - tastmDays + deductionDays;

        //setting all the minimum calculation breakdown text accordingly
        minSentenceValue.setText(getString(R.string.number_days, minSentenceDays));
        minElapsedValue.setText(getString(R.string.number_days, elapsedDays));
        minStalValue.setText(getString(R.string.number_days, minStalDays));
        minGctaValue.setText(getString(R.string.number_days, gctaDays));
        minTastmValue.setText(getString(R.string.number_days, tastmDays));
        minDeductionsValue.setText(getString(R.string.number_days, deductionDays));
        minRemainingValue.setText(getString(R.string.number_days, minRemainingDays));
        //setting all the maximum calculation breakdown text accordingly
        maxSentenceValue.setText(getString(R.string.number_days, maxSentenceDays));
        maxElapsedValue.setText(getString(R.string.number_days, elapsedDays));
        maxStalValue.setText(getString(R.string.number_days, maxStalDays));
        maxGctaValue.setText(getString(R.string.number_days, gctaDays));
        maxTastmValue.setText(getString(R.string.number_days, tastmDays));
        maxDeductionsValue.setText(getString(R.string.number_days, deductionDays));
        maxRemainingValue.setText(getString(R.string.number_days, maxRemainingDays));

        //sets the time remaining color to red or green depending on if negative or positive
        setRemainingColor(minRemainingLabel, minRemainingValue, minRemainingDays);
        setRemainingColor(maxRemainingLabel, maxRemainingValue, maxRemainingDays);

        //updating minimum and maximum release date based on the minimum and maximum days
        //at the particular observation date
        LocalDate minReleaseDate = observationDate.plusDays(minRemainingDays);
        LocalDate maxReleaseDate = observationDate.plusDays(maxRemainingDays);

        //setting the text values like in the dashboard card view
        breakdownMinTime.setText(getString(R.string.profile_min_time, UiText.getDurationText(this, SentenceCalculator.getTimeRemaining(observationDate, minReleaseDate)), minRemainingDays));
        breakdownMaxTime.setText(getString(R.string.profile_max_time, UiText.getDurationText(this, SentenceCalculator.getTimeRemaining(observationDate, maxReleaseDate)), maxRemainingDays));
        breakdownAction.setText(getString(R.string.profile_action, UiText.getActionText(this, SentenceCalculator.getSuggestedAction(minRemainingDays, maxRemainingDays))));
    }

    private void setRemainingColor(TextView label, TextView value, long remainingDays) {
        //method to set the color of the time remaining text
        //made a method so wouldn't have to repeat it for both
        //minimum and maximum values
        int color;
        if (remainingDays < 0) {
            color = getColor(R.color.breakdown_red);
        } else if (remainingDays > 0) {
            color = getColor(R.color.breakdown_green);
        } else {
            color = getColor(R.color.black);
        }
        label.setTextColor(color);
        value.setTextColor(color);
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
