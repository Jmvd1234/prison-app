package com.example.myapplication;

import com.example.myapplication.db.Profile;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class ProfileValidator {

    public static String validateProfile(Profile profile) {
        //comparing dates so that we can just use java time methods to check if their chronology is valid
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("MMM d, uuuu", Locale.US);

        LocalDate today = LocalDate.now();
        LocalDate lea = LocalDate.parse(profile.leaArrestDate, formatter);
        LocalDate commitment = LocalDate.parse(profile.commitmentDate, formatter);

        //validating dates
        if (lea.isAfter(today)) {
            return "LEA Arrest Date cannot be in the future!";
        }

        if (commitment.isAfter(today)) {
            return "Commitment Date cannot be in the future!";
        }

        if (commitment.isBefore(lea)) {
            return "Commitment Date cannot be before LEA Arrest Date!";
        }

        //validating penalty periods
        LocalDate minimumEndDate = commitment
                .plusYears(profile.minYears)
                .plusMonths(profile.minMonths)
                .plusDays(profile.minDays);

        LocalDate maximumEndDate = commitment
                .plusYears(profile.maxYears)
                .plusMonths(profile.maxMonths)
                .plusDays(profile.maxDays);

        if (maximumEndDate.isBefore(minimumEndDate)) {
            return "Maximum penalty cannot be less than minimum penalty!";
        }

        return null;
    }

}
