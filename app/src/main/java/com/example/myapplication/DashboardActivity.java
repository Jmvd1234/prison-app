package com.example.myapplication;

import static com.example.myapplication.SentenceCalculator.calculateBaseReleaseDate;
import static com.example.myapplication.SentenceCalculator.getWholeMonthsElapsed;
import static com.example.myapplication.SentenceCalculator.calculateTASTM;
import static com.example.myapplication.SentenceCalculator.calculateGCTA;
import static com.example.myapplication.SentenceCalculator.getTimeRemaining;
import static com.example.myapplication.SentenceCalculator.getRemainingDays;
import static com.example.myapplication.SentenceCalculator.getSuggestedAction;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.db.AppDatabase;
import com.example.myapplication.db.Profile;
import com.example.myapplication.db.ProfileDao;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.time.temporal.ChronoUnit;


public class DashboardActivity extends LocalizedActivity {

    AppDatabase db;
    ProfileDao profileDao;
    SharedPreferences sp;

    ArrayList<profileModel> profileModels =
            new ArrayList<>();

    Profile_RecyclerViewAdapter adapter;

    Spinner sortDropdown;
    Spinner orderDropdown;


    // Format used by the dates stored from newEntryActivity
    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern(
                    "MMM d, uuuu",
                    Locale.US
            );


    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard);
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                    return insets;
                });


        db = AppDatabase.getInstance(getApplicationContext());

        profileDao = db.ProfileDao();

        sp = getSharedPreferences("user_session", Context.MODE_PRIVATE);



        //setting up the recycler view
        RecyclerView recyclerView =
                findViewById(
                        R.id.profileRecyclerView
                );

        adapter =
                new Profile_RecyclerViewAdapter(
                        this,
                        profileModels
                );

        recyclerView.setAdapter(adapter);

        recyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );


        //setting up dropdowns
        sortDropdown =
                findViewById(
                        R.id.sortDropdown
                );

        orderDropdown =
                findViewById(
                        R.id.orderDropdown
                );


        String[] sortOptions = {
                getString(R.string.first_name),
                getString(R.string.last_name),
                getString(R.string.sort_min_time),
                getString(R.string.sort_max_time),
                getString(R.string.lea_arrest_date)
        };


        String[] orderOptions = {
                getString(R.string.ascending),
                getString(R.string.descending)
        };


        ArrayAdapter<String> sortAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        sortOptions
                );

        sortAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        sortDropdown.setAdapter(
                sortAdapter
        );


        ArrayAdapter<String> orderAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        orderOptions
                );

        orderAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        orderDropdown.setAdapter(
                orderAdapter
        );


        // Re-sort immediately whenever either dropdown changes
        sortDropdown.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        updateSort();
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent) {
                    }
                }
        );


        orderDropdown.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        updateSort();
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent) {
                    }
                }
        );
    }


    public void goHome(View v) {
        finish();
    }


    //setting up profile list

    private void setUpProfileModels() {

        List<Profile> profileList = profileDao.getProfilesByUserID(sp.getLong("currentUserID", -1));
        LocalDate observationDate = LocalDate.now();


        for (Profile profile : profileList) {


            //dates
            LocalDate leaArrestDate =
                    stringToDate(
                            profile.leaArrestDate
                    );

            LocalDate commitmentDate =
                    stringToDate(
                            profile.commitmentDate
                    );

            int stalPercent = 0; //initializes stal with 0 default

            if (!profile.disqualifiedForTimeAllowances) {
                stalPercent = profile.stalPercent;
            } //stal is 0 if disqualified, otherwise uses what's stored

            long leaDays =
                    ChronoUnit.DAYS.between(
                            leaArrestDate,
                            commitmentDate
                    );
            //this is to get exact days between the two dates
            //so that there's no weird leap year stuff


            // BASE RELEASE DATES
            // Uses the anniversary method:
            // years -> months -> days

            LocalDate minimumBaseReleaseDate =
                    calculateBaseReleaseDate(
                            commitmentDate,
                            leaDays,
                            profile.minYears,
                            profile.minMonths,
                            profile.minDays,
                            stalPercent
                    );


            LocalDate maximumBaseReleaseDate =
                    calculateBaseReleaseDate(
                            commitmentDate,
                            leaDays,
                            profile.maxYears,
                            profile.maxMonths,
                            profile.maxDays,
                            stalPercent
                    );


            //calc whole months elapsed (for GCTA and TASTM)
            long wholeMonthsElapsed =
                    getWholeMonthsElapsed(
                            commitmentDate,
                            observationDate
                    );


            long totalAllowanceDays = 0;

            if (!profile.disqualifiedForTimeAllowances) {
                //is someone is disqualified for time allowances, this will just not get added/not execute
                long tastmDays = calculateTASTM(wholeMonthsElapsed);
                long gctaDays = calculateGCTA(wholeMonthsElapsed);

                totalAllowanceDays = tastmDays + gctaDays;
            }


            //Days added back
            // These increase the amount of time before release.

            long addedDays = profile.deductionDays;


            //adjusted release dates
            LocalDate minimumReleaseDate =
                    minimumBaseReleaseDate
                            // Allowances shorten the sentence
                            .minusDays(
                                    totalAllowanceDays
                            )
                            // These extend the sentence
                            .plusDays(
                                    addedDays
                            );

            LocalDate maximumReleaseDate =
                    maximumBaseReleaseDate
                            //same calculations here
                            .minusDays(
                                    totalAllowanceDays
                            )
                            .plusDays(
                                    addedDays
                            );


            //get the time remaining for both measurements
            String minimumTimeRemaining =
                    getTimeRemaining(
                            observationDate,
                            minimumReleaseDate
                    );


            String maximumTimeRemaining =
                    getTimeRemaining(
                            observationDate,
                            maximumReleaseDate
                    );


            //using days remaining to sort easier later
            long minimumRemainingDays =
                    getRemainingDays(
                            observationDate,
                            minimumReleaseDate
                    );


            long maximumRemainingDays =
                    getRemainingDays(
                            observationDate,
                            maximumReleaseDate
                    );


            //getting suggested action based on number of days
            String suggestedAction =
                    getSuggestedAction(
                            minimumRemainingDays,
                            maximumRemainingDays
                    );


            // -------------------------
            // CREATE RECYCLER VIEW MODEL
            // -------------------------

            profileModels.add(
                    new profileModel(

                            profile.profileID,

                            profile.firstName,
                            profile.lastName,

                            profile.leaArrestDate,

                            profile.commitmentDate,

                            minimumTimeRemaining,
                            maximumTimeRemaining,

                            minimumRemainingDays,
                            maximumRemainingDays,

                            suggestedAction,

                            R.drawable.profile_placeholder
                    )
            );
        }
    }


    // =========================================================
    // DATE CONVERSION
    // =========================================================

    private LocalDate stringToDate(
            String date) {

        return LocalDate.parse(
                date,
                dateFormatter
        );
    }


    // =========================================================
    // ACTIVITY RESUME
    // =========================================================

    @Override
    protected void onResume() {

        super.onResume();


        /*
         * Reload the Room data every time the user
         * comes back to Dashboard.
         */

        profileModels.clear();

        setUpProfileModels();


        /*
         * Reapply whatever sorting options
         * are currently selected.
         */

        updateSort();
    }


    // =========================================================
    // BUBBLE SORT
    // =========================================================

    private ArrayList<profileModel> sortProfileModels(
            ArrayList<profileModel> profilesList,
            String sortType,
            String order) {


        /*
         * Bubble sort:
         *
         * repeatedly compare adjacent items and
         * swap them if they are in the wrong order.
         */

        for (int i = 0;
             i < profilesList.size() - 1;
             i++) {


            for (int j = 0;
                 j < profilesList.size() - i - 1;
                 j++) {


                profileModel first =
                        profilesList.get(j);

                profileModel second =
                        profilesList.get(j + 1);


                /*
                 * All comparison types are converted
                 * into the same convention:
                 *
                 * negative -> first comes before second
                 * zero     -> equal
                 * positive -> first comes after second
                 */

                int comparisonResult = 0;


                // -------------------------
                // FIRST NAME
                // -------------------------

                if (sortType.equals(
                        getString(R.string.first_name))) {

                    comparisonResult =
                            first.getFirstName()
                                    .compareToIgnoreCase(
                                            second.getFirstName()
                                    );
                }


                // -------------------------
                // LAST NAME
                // -------------------------

                else if (sortType.equals(
                        getString(R.string.last_name))) {

                    comparisonResult =
                            first.getLastName()
                                    .compareToIgnoreCase(
                                            second.getLastName()
                                    );
                }


                // -------------------------
                // MINIMUM TIME REMAINING
                // -------------------------

                else if (sortType.equals(
                        getString(R.string.sort_min_time))) {

                    comparisonResult =
                            Long.compare(
                                    first.getMinRemainingDays(),
                                    second.getMinRemainingDays()
                            );
                }


                // -------------------------
                // MAXIMUM TIME REMAINING
                // -------------------------

                else if (sortType.equals(
                        getString(R.string.sort_max_time))) {

                    comparisonResult =
                            Long.compare(
                                    first.getMaxRemainingDays(),
                                    second.getMaxRemainingDays()
                            );
                }


                // -------------------------
                // LEA ARREST DATE
                // -------------------------

                else if (sortType.equals(
                        getString(R.string.lea_arrest_date))) {

                    LocalDate firstDate =
                            stringToDate(
                                    first.getLEAArrestDate()
                            );


                    LocalDate secondDate =
                            stringToDate(
                                    second.getLEAArrestDate()
                            );


                    comparisonResult =
                            firstDate.compareTo(
                                    secondDate
                            );
                }


                // -------------------------
                // ASCENDING / DESCENDING
                // -------------------------

                boolean shouldSwap;


                if (order.equals(
                        getString(R.string.ascending))) {

                    shouldSwap =
                            comparisonResult > 0;
                }

                else {

                    shouldSwap =
                            comparisonResult < 0;
                }


                // -------------------------
                // SWAP
                // -------------------------

                if (shouldSwap) {

                    profileModel temp =
                            profilesList.get(j);

                    profilesList.set(
                            j,
                            profilesList.get(j + 1)
                    );

                    profilesList.set(
                            j + 1,
                            temp
                    );
                }
            }
        }


        return profilesList;
    }


    // =========================================================
    // APPLY CURRENT SORT
    // =========================================================

    private void updateSort() {

        /*
         * Both dropdown selections are read every
         * time either Spinner changes.
         */

        String sortType =
                sortDropdown
                        .getSelectedItem()
                        .toString();


        String order =
                orderDropdown
                        .getSelectedItem()
                        .toString();


        sortProfileModels(
                profileModels,
                sortType,
                order
        );


        /*
         * The same ArrayList object has been
         * reordered, so tell RecyclerView to redraw.
         */

        adapter.notifyDataSetChanged();
    }
}
