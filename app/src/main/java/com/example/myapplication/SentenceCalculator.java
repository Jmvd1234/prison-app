package com.example.myapplication;

import java.time.LocalDate;
import java.time.Period;
import java.time.temporal.ChronoUnit;

public class SentenceCalculator {

    // =========================================================
    // BASE RELEASE DATE
    // =========================================================

    public static LocalDate calculateBaseReleaseDate(
            LocalDate commitmentDate,
            long leaDays,
            int years,
            int months,
            int days,
            int stalPercent) {

        /*
         * Anniversary method.
         *
         * Example:
         *
         * Sep 20, 2026 + 1 year
         * becomes Sep 20, 2027,
         *
         * rather than simply adding 365 days.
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


    // =========================================================
    // WHOLE MONTHS ELAPSED
    // =========================================================

    public static long getWholeMonthsElapsed(
            LocalDate commitmentDate,
            LocalDate observationDate) {

        /*
         * If the observation date is before commitment,
         * no allowance months have elapsed yet.
         */

        if (observationDate.isBefore(
                commitmentDate)) {

            return 0;
        }


        /*
         * First calculate the rough difference
         * in calendar months.
         */

        long months =
                (
                        observationDate.getYear()
                                - commitmentDate.getYear()
                ) * 12L

                        + observationDate.getMonthValue()
                        - commitmentDate.getMonthValue();


        /*
         * Then check whether the anniversary for
         * that month has actually occurred.
         *
         * Example:
         *
         * Jan 15 -> Feb 14
         * = 0 complete months
         *
         * Jan 15 -> Feb 15
         * = 1 complete month
         */

        LocalDate anniversary =
                commitmentDate.plusMonths(
                        months
                );


        if (anniversary.isAfter(
                observationDate)) {

            months--;
        }


        return Math.max(
                months,
                0
        );
    }

    public static long calculateSTAL(long sentenceDays, int stalPercent) {
        return (sentenceDays * stalPercent) / 100;
    }

    // =========================================================
    // TASTM
    // =========================================================

    public static long calculateTASTM(
            long wholeMonthsElapsed) {

        /*
         * Current app model:
         *
         * 15 days of TASTM for every complete
         * qualifying month.
         */

        return wholeMonthsElapsed * 15;
    }


    // =========================================================
    // GCTA
    // =========================================================

    public static long calculateGCTA(
            long wholeMonthsElapsed) {

        long monthsRemaining =
                wholeMonthsElapsed;

        long gctaDays = 0;


        // -------------------------
        // MONTHS 1 - 24
        // 20 days per month
        // -------------------------

        long firstTier =
                Math.min(
                        monthsRemaining,
                        24
                );

        gctaDays +=
                firstTier * 20;

        monthsRemaining -=
                firstTier;


        // -------------------------
        // MONTHS 25 - 60
        // 23 days per month
        // -------------------------

        if (monthsRemaining > 0) {

            // Months 25 through 60
            // = 36 months total

            long secondTier =
                    Math.min(
                            monthsRemaining,
                            36
                    );

            gctaDays +=
                    secondTier * 23;

            monthsRemaining -=
                    secondTier;
        }


        // -------------------------
        // MONTHS 61 - 120
        // 25 days per month
        // -------------------------

        if (monthsRemaining > 0) {

            // Months 61 through 120
            // = 60 months total

            long thirdTier =
                    Math.min(
                            monthsRemaining,
                            60
                    );

            gctaDays +=
                    thirdTier * 25;

            monthsRemaining -=
                    thirdTier;
        }


        // -------------------------
        // MONTH 121 ONWARDS
        // 30 days per month
        // -------------------------

        if (monthsRemaining > 0) {

            gctaDays +=
                    monthsRemaining * 30;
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
