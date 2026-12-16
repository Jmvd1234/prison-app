package com.example.myapplication;

import java.time.LocalDate;
import java.time.Period;
import java.time.temporal.ChronoUnit;

public class SentenceCalculator {

    //converts stored data into a base release date before deductions
    //after which we can add on deductions to calculate the final release date
    public static LocalDate calculateBaseReleaseDate(
            LocalDate commitmentDate,
            long leaDays,
            int years,
            int months,
            int days,
            int stalPercent) {

        /*
         * Uses 'anniversary method', which relies on calendar dates
         * rather than adding fixed time intervals
         * Example: Sep 20, 2026 + 1 year + 1 month = Oct 20, 2027,
         * Accounts for leap years, months differing by 30 vs. 31 days, etc.
         */

        LocalDate sentenceEndDate = commitmentDate
                .plusYears(years)
                .plusMonths(months)
                .plusDays(days);
        //calculates theoretical end date using anniversary method (e.g. Sep 20, 2027 + 1yr = Sep 20, 2028
        //rather than just adding 365 days which does not factor in leap years, etc

        long sentenceDays = ChronoUnit.DAYS.between(
                commitmentDate,
                sentenceEndDate
        );
        //finding length of total sentence in days to apply initial deductions

        if (stalPercent > 0) {
            long stalDays = calculateSTAL(sentenceDays, stalPercent);
            sentenceEndDate = sentenceEndDate.minusDays(stalDays);
        } //subtracting a set percentage of STAL from the sentence before any other deductions

        return sentenceEndDate.minusDays(leaDays);
        //subtracts lea days to subtract the days already spent in preventative confinement before
        //someone is committed to jail/prison
    }


    //The deductions are given at the end of each month
    //so therefore rely on the number of months elapsed to be calculated
    public static long getWholeMonthsElapsed(
            LocalDate commitmentDate,
            LocalDate observationDate) {


        //if the date we're looking at is before the date someone is committed to jail or prison
        //then no months have elapsed
        if (observationDate.isBefore(
                commitmentDate)) {

            return 0;
        }

        //first calculating initial months that have passed
        //which is just number of years passed * 12 + number of months passed
        //data type is long because the date calculations use long values, so we are maintaining consistency
        long months = (observationDate.getYear() - commitmentDate.getYear()) * 12L + observationDate.getMonthValue() - commitmentDate.getMonthValue();

        //getting the hypothetical date on the sentence after the number of months
        LocalDate anniversary = commitmentDate.plusMonths(months);

        //if it is after the actual date, then one whole month has not been completed yet, so we need to subtract by one
        if (anniversary.isAfter(observationDate)) {
            months -= 1;
        }
        return months;
    }

    public static long calculateSTAL(long sentenceDays, int stalPercent) {
        //Special Time Allowance for Loyalty
        //It is a fixed percentage off the sentence before any other deduction is added
        return (sentenceDays * stalPercent) / 100;
    }



    public static long calculateTASTM(long wholeMonthsElapsed) {
        //Time Allowance for Study, Teaching, and Mentoring
        //TASTM is just a fixed 15 days per month if someone is eligible
        return wholeMonthsElapsed * 15;
    }



    public static long calculateGCTA(long wholeMonthsElapsed) {

        //initially start with all of the months remaining
        //will be subtracting from it as we go down the tiers
        long monthsRemaining = wholeMonthsElapsed;

        //sum of GCTA days
        long gctaDays = 0;

        //months 1-24
        //20 days deducted per month
        //Using math.min because if monthsRemaining is less than the threshold
        //then we just use the number of months that have passed within the interval of the first tier
        //and then monthsRemaining goes to 0 in the end
        long firstTier = Math.min(monthsRemaining, 24);
        gctaDays += firstTier * 20;
        monthsRemaining -= firstTier;

        //months 25-60
        //23 days deducted per month
        //because monthsRemaining was subtracted by firstTier before, if there is leftover, it goes into the next tier
        if (monthsRemaining > 0) {
            //months 25-60 have 36 months total
            //therefore the interval length will be 36 for the second tier
            long secondTier = Math.min(monthsRemaining, 36);
            gctaDays += secondTier * 23;
            monthsRemaining -= secondTier;
        }

        //months 61-120
        //25 days deducted per month
        if (monthsRemaining > 0) {
            long thirdTier = Math.min(monthsRemaining, 60);
            gctaDays += thirdTier * 25;
            monthsRemaining -= thirdTier;
        }

        //month 121 onwards
        //30 days deducted per month
        //uses up the remaining balance of monthsRemaining
        if (monthsRemaining > 0) {
            gctaDays += monthsRemaining * 30;
        }

        return gctaDays;
    }


    // =========================================================
    // DISPLAYED SIGNED TIME REMAINING
    // =========================================================

    public static String getTimeRemaining(
            LocalDate observationDate,
            LocalDate releaseDate) {

        boolean overdue =
                releaseDate.isBefore(
                        observationDate
                );


        Period difference;


        /*
         * Period.between() works best when the
         * earlier date is supplied first.
         *
         * We therefore reverse the dates for
         * overdue profiles and add the negative
         * sign ourselves.
         */

        if (overdue) {

            difference =
                    Period.between(
                            releaseDate,
                            observationDate
                    );
        }

        else {

            difference =
                    Period.between(
                            observationDate,
                            releaseDate
                    );
        }


        String sign =
                overdue ? "-" : "";


        return sign
                + difference.getYears() + "y, "
                + difference.getMonths() + "m, "
                + difference.getDays() + "d";
    }


    // =========================================================
    // NUMERIC SIGNED TIME REMAINING
    // =========================================================

    public static long getRemainingDays(
            LocalDate observationDate,
            LocalDate releaseDate) {

        /*
         * ChronoUnit returns:
         *
         * positive -> future release
         * zero     -> release today
         * negative -> overdue
         */

        return ChronoUnit.DAYS.between(
                observationDate,
                releaseDate
        );
    }


    // =========================================================
    // SUGGESTED ACTION
    // =========================================================

    public static String getSuggestedAction(long minimumRemainingDays, long maximumRemainingDays) {
        if (maximumRemainingDays <= 0) {
            return "Contact Authorities";
        }

        else if (minimumRemainingDays <= 0) {
            return "Review Case";
        }

        else {
            return "Stand By";
        }
    }


}
