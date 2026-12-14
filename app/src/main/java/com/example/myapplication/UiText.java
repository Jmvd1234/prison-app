package com.example.myapplication;

import android.content.Context;

//basically, this class is so
//all validation text can be translated in either tagalog or english
//depending on the language picked
public class UiText {

    public static String getActionText(Context context, String action) {
        switch (action) {
            case "Contact Authorities":
                return context.getString(R.string.action_contact_authorities);
            case "Review Case":
                return context.getString(R.string.action_review_case);
            case "Stand By":
                return context.getString(R.string.action_stand_by);
            default:
                return action;
        }
    }

    public static String getValidationText(Context context, String error) {
        switch (error) {
            case "LEA Arrest Date cannot be in the future!":
                return context.getString(R.string.lea_future);
            case "Commitment Date cannot be in the future!":
                return context.getString(R.string.commitment_future);
            case "Commitment Date cannot be before LEA Arrest Date!":
                return context.getString(R.string.commitment_before_lea);
            case "Maximum penalty cannot be less than minimum penalty!":
                return context.getString(R.string.max_less_than_min);
            default:
                return error;
        }
    }

    public static String getDurationText(Context context, String duration) {
        return duration.replace("y,", context.getString(R.string.duration_year_unit) + ",")
                .replace("m,", context.getString(R.string.duration_month_unit) + ",")
                .replace("d", context.getString(R.string.duration_day_unit));
    }
}
