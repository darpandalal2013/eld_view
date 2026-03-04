package com.the_tms.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

import com.google.gson.Gson;
import com.the_tms.models.LocationInfoModel;
import com.the_tms.models.LoginInfo;

public class SaveSharedPreference
{
    private static final String PREF_LOCATION_INFO_INFORMATION = "LOCATION_INFO";
   // private static final String MY_PREF_FILE = "CM_PREF_TMS";

    static SharedPreferences getSharedPreferences(Context ctx)
    {
        return PreferenceManager.getDefaultSharedPreferences(ctx);
       // return ctx.getSharedPreferences(MY_PREF_FILE, Context.MODE_ENABLE_WRITE_AHEAD_LOGGING);
    }

    public static void saveToken(Context ctx, String token)
    {
        SharedPreferences.Editor editor = getSharedPreferences(ctx).edit();
        editor.putString("token", token);
        editor.commit();
    }

    public static void saveLoginInfo(Context ctx,LoginInfo loginInfo) {
        String data = (new Gson()).toJson(loginInfo);

        getSharedPreferences(ctx).edit().putString("LOGIN_INFO", data).apply();
    }
    public static void SaveDriverIDfromServer(Context context, String driverLoginId)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putString("driverIdfromServer", driverLoginId);
        editor.commit();
    }

    public static String getDriverIdfromServer(Context context)
    {
        return getSharedPreferences(context).getString("driverIdfromServer","0");
    }

    public static LoginInfo getLoginInfo(Context ctx) {
        Gson gson = new Gson();
        String data = getSharedPreferences(ctx).getString("LOGIN_INFO", null);
        return data == null ? null : gson.fromJson(data, LoginInfo.class);
    }

    public static String getToken(Context ctx)
    {
        return getSharedPreferences(ctx).getString("token", "0");
    }

    public static void hos_type_data(Context ctx, String id, String rule_name, String no_of_days, String no_of_hours,
                                     String shift_total_hours, String shift_driving_hours, String thirty_minutes_break,
                                     String rest_between_shifts, String thirty_four_restart, String description,
                                     String personal_conveyance_status, String yards_moved_status)
    {
        SharedPreferences.Editor editor = getSharedPreferences(ctx).edit();
        editor.putString("id", id);
        editor.putString("rule_name", rule_name);
        editor.putString("no_of_days", no_of_days);
        editor.putString("no_of_hours", no_of_hours);
        editor.putString("shift_total_hours", shift_total_hours);
        editor.putString("shift_driving_hours", shift_driving_hours);
        editor.putString("thirty_minutes_break", thirty_minutes_break);
        editor.putString("rest_between_shifts", rest_between_shifts);
        editor.putString("thirty_four_restart", thirty_four_restart);
        editor.putString("description", description);
        editor.putString("personal_conveyance_status", personal_conveyance_status);
        editor.putString("yards_moved_status", yards_moved_status);
        editor.commit();
    }

//    public static void driver_profile_details(Context context, String driver_name, String driver_no,
//                                              String tractor_id, String tractor_no, String trailor_no,
//                                              String time_zone_id, String time_zone, String company_id,
//                                              String company, String license_no, String license_state)
//    {
//        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
//        editor.putString("driver_name", driver_name);
//        editor.putString("driver_no", driver_no);
//        editor.putString("tractor_id", tractor_id);
//        editor.putString("tractor_no", tractor_no);
//        editor.putString("trailor_no", trailor_no);
//        editor.putString("time_zone_id", time_zone_id);
//        editor.putString("time_zone", time_zone);
//        editor.putString("company_id", company_id);
//        editor.putString("company", company);
//        editor.putString("license_no", license_no);
//        editor.putString("license_state", license_state);
//        editor.commit();
//    }

    public static String getPersonal_conveyance_status(Context ctx)
    {
        return getSharedPreferences(ctx).getString("personal_conveyance_status", "0");
    }

    public static String getYards_moved_status(Context ctx)
    {
        return getSharedPreferences(ctx).getString("yards_moved_status", "0");
    }

    public static String getNoOfHours(Context ctx)
    {
        return getSharedPreferences(ctx).getString("no_of_hours", "0");
    }

    public static String getNoOfDays(Context ctx)
    {
        return getSharedPreferences(ctx).getString("no_of_days", "0");
    }

    public static String getShiftDrivingHours(Context ctx)
    {
        return getSharedPreferences(ctx).getString("shift_driving_hours", "0");
    }

    public static String getTotalShiftHours(Context ctx)
    {
        return getSharedPreferences(ctx).getString("shift_total_hours", "0");
    }

    public static void SaveLastStatus(Context context, String lastStatus)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putString("lastStatusFromCurrentStatus", lastStatus);
        editor.commit();
    }

    public static String getLastStatus(Context ctx)
    {
        return getSharedPreferences(ctx).getString("lastStatusFromCurrentStatus", "0");
    }

    public static void SaveDrivingStatusTime(Context context, long time)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putLong("lastStatus", time);
        editor.commit();
    }

    public static long getDrivingStatusTime(Context context)
    {
        return getSharedPreferences(context).getLong("lastStatus",0);
    }

    public static void WeeklyCycleInterupted(Context context, boolean weekStatusInterrupted, long weeklyStatusRemainingValue)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putBoolean("weekStatusInterrupted", weekStatusInterrupted);
        editor.putLong("weeklyStatusRemainingValue", weeklyStatusRemainingValue);
        editor.commit();
    }

    public static boolean getWeeklyCycleInterruptedStatus(Context context)
    {
        return getSharedPreferences(context).getBoolean("weekStatusInterrupted", false);
    }

    public static long getWeeklyCycleInterruptedStatusValue(Context context)
    {
        return getSharedPreferences(context).getLong("weeklyStatusRemainingValue", 0);
    }


    public static void SaveThirtyFourHourRestartStatus(Context context, boolean restartTimerStatus)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putBoolean("restartTimerStatus", restartTimerStatus);
        editor.commit();
    }

    public static Boolean getThirtyFourHourRestartStatus(Context context)
    {
        return getSharedPreferences(context).getBoolean("restartTimerStatus", false);
    }

    public static void StatusChanged(Context context, Boolean statusChanged)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putBoolean("statusChanged", statusChanged);
        editor.commit();
    }
    public static Boolean getStatusChanged(Context context)
    {
        return getSharedPreferences(context).getBoolean("statusChanged", false);
    }

    public static void saveDriverDetails(Context ctx, String driver_id, String time_zone_id,
                                         String eld_id, String company_id, String driverName, String driverNo,
                                         String trailor_no, String time_zone, String company, String license_no,
                                         String license_state, String new_day_hour,String driver_emailid )
    {
        SharedPreferences.Editor editor = getSharedPreferences(ctx).edit();
        editor.putString("driver_id", driver_id);
        editor.putString("time_zone_id", time_zone_id);
        editor.putString("deviceEldId", eld_id);
        editor.putString("company_id", company_id);
        editor.putString("driverName", driverName);
        editor.putString("driverNo", driverNo);
        editor.putString("trailor_no", trailor_no);
        editor.putString("time_zone", time_zone);
        editor.putString("company", company);
        editor.putString("license_no", license_no);
        editor.putString("license_state", license_state);
        editor.putString("new_day_hour", new_day_hour);
        editor.putString("driver_email", driver_emailid);
        editor.commit();
    }

    public static void SaveTractorNo(Context context, String tractor_no)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putString("tractor_no", tractor_no);
        editor.commit();
    }

    public static String getNewDayHour(Context ctx)
    {
        return getSharedPreferences(ctx).getString("new_day_hour", "0");
    }

    public static String getLicense_no(Context ctx)
    {
        return getSharedPreferences(ctx).getString("license_no", "0");
    }
    public static String getDriverEmailId(Context ctx)
    {
        return getSharedPreferences(ctx).getString("driver_email", "0");
    }
    public static void SaveTractorId(Context context, String tractorIdNew)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putString("tractorIdNew", tractorIdNew);
        editor.commit();
    }

    public static String getDriverName(Context ctx)
    {
        return getSharedPreferences(ctx).getString("driverName", "0");
    }

    public static String getDriverNo(Context ctx)
    {
        return getSharedPreferences(ctx).getString("driverNo", "0");
    }

    public static String getTractorNo(Context ctx)
    {
        return getSharedPreferences(ctx).getString("tractor_no", "0");
    }

    public static String getTrailorNo(Context ctx)
    {
        return getSharedPreferences(ctx).getString("trailor_no", "0");
    }

    public static String getTimeZoneId(Context ctx)
    {
        return getSharedPreferences(ctx).getString("time_zone_id", "0");
    }

    public static String getTimeZoneFromSharedPref(Context ctx)
    {
        return getSharedPreferences(ctx).getString("time_zone", "0");
    }

    public static String getCompanyId(Context ctx)
    {
        return getSharedPreferences(ctx).getString("company_id", "0");
    }

    public static String getCompany(Context ctx)
    {
        return getSharedPreferences(ctx).getString("company", "0");
    }

    public static void saveLicensePlateNumber(Context context, String saveLicensePlateNumber)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putString("saveLicensePlateNumber", saveLicensePlateNumber);
        editor.commit();
    }

    public static String getLicenseNo(Context ctx)
    {
        return getSharedPreferences(ctx).getString("saveLicensePlateNumber", "0");
    }

    public static String getLicenseState(Context ctx)
    {
        return getSharedPreferences(ctx).getString("license_state", "0");
    }

    public static void saveUsDot(Context context, String usDot)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putString("usDot", usDot);
        editor.commit();
    }

    public static String getUsDot(Context ctx)
    {
        return getSharedPreferences(ctx).getString("usDot", "0");
    }


    public static void saveVinNumber(Context context, String saveVinNumber)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putString("saveVinNumber", saveVinNumber);
        editor.commit();
    }

    public static String getVInNumber(Context ctx)
    {
        return getSharedPreferences(ctx).getString("saveVinNumber", "0");
    }


    public static void onPauseTime(Context context, long onPauseTime)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putLong("onPauseTime", onPauseTime);
        editor.commit();
    }

    public static long getOnPauseTime(Context context)
    {
        return getSharedPreferences(context).getLong("onPauseTime", 0);
    }

    public static void saveTrailerId(Context context, String selected_trailer)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putString("selected_trailer", selected_trailer);
        editor.commit();
    }

    public static void saveCoDriverId(Context context, String co_driver)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putString("co_driver", co_driver);
        editor.commit();
    }

    public static void SetCycleRestartTime(Context context, long time, boolean timerStarted)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putLong("time", time);
        editor.putBoolean("timerStarted", timerStarted);
        editor.commit();
    }

    public static void SaveShiftTime(Context context, long shiftTime, boolean shiftTimerStarted)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putLong("shiftTime", shiftTime);
        editor.putBoolean("shiftTimerStarted", shiftTimerStarted);
        editor.commit();
    }

    public static void SaveShiftDrivingTime(Context context, long shiftDrivingTime, boolean shiftDrivingTimerStarted)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putLong("shiftDrivingTime", shiftDrivingTime);
        editor.putBoolean("shiftDrivingTimerStarted", shiftDrivingTimerStarted);
        editor.commit();
    }

    public static void SaveShiftCycleTime(Context context, long shiftCycleTime, boolean shiftStarted)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putLong("shiftCycleTime", shiftCycleTime);
        editor.putBoolean("shiftStarted", shiftStarted);
        editor.commit();
    }

    public static Long getShiftCycleTime(Context context)
    {
        return getSharedPreferences(context).getLong("shiftCycleTime",0);
    }

    public static Boolean getShiftCycleStatus(Context context)
    {
        return getSharedPreferences(context).getBoolean("shiftStarted", false);
    }

    public static Boolean getShiftDrivingTimerStatus(Context context)
    {
        return getSharedPreferences(context).getBoolean("shiftDrivingTimerStarted", false);
    }

    public static Long getShiftDrivingTimerValue(Context context)
    {
        return getSharedPreferences(context).getLong("shiftDrivingTime", 0);
    }

    public static Boolean getShiftTimerStatus(Context context)
    {
        return getSharedPreferences(context).getBoolean("shiftTimerStarted", false);
    }

    public static Long getShiftTimerValue(Context context)
    {
        return getSharedPreferences(context).getLong("shiftTime", 0);
    }

    public static Boolean getTimerStatus(Context context)
    {
        return getSharedPreferences(context).getBoolean("timerStarted", false);
    }

    public static Long getCycleTime(Context context)
    {
        return getSharedPreferences(context).getLong("time", 0);
    }

    public static String getDriverID(Context ctx)
    {
        return getSharedPreferences(ctx).getString("driver_id", "0");
    }

    public static String getTractorID(Context context)
    {
        return getSharedPreferences(context).getString("tractorIdNew","0");
    }

    public static String getTimeZobeID(Context context)
    {
        return getSharedPreferences(context).getString("time_zone_id","0");
    }

    public static int getSelectedDeviec(Context context)
    {
        return getSharedPreferences(context).getInt("deviceSelected",0);
    }

    public static String getEldID(Context context)
    {
        return getSharedPreferences(context).getString("deviceEldId","0");
    }

    public static String getCompanyID(Context context)
    {
        return getSharedPreferences(context).getString("company_id","0");
    }

    public static String getSelectedTrailer(Context context)
    {
        return getSharedPreferences(context).getString("selected_trailer","0");
    }

    public static String getCoDriver(Context context)
    {
        return getSharedPreferences(context).getString("co_driverDetails","0");
    }

    public static void DrivingStatus(Context context, boolean status)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putBoolean("status", status);
        editor.commit();
    }

    public static void SleeperBerthStatus(Context context, boolean sleeperBerthStatus)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putBoolean("sleeperBerthStatus", sleeperBerthStatus);
        editor.commit();
    }

    public static Boolean getSleeperBerthStatus(Context context)
    {
        return getSharedPreferences(context).getBoolean("sleeperBerthStatus", false);
    }

    public static void SleeperBerthEnabledData(Context context, long remainingDrivingsHours, long remainingDayShiftHours)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putLong("remainingDrivingsHours", remainingDrivingsHours);
        editor.putLong("remainingDayShiftHours", remainingDayShiftHours);
        editor.commit();
    }

    public static void SleeperBerthExtesionStatus(Context context, boolean SleeperberthExtensionStatus, long shifthoursAssignedAfterExtension)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putBoolean("SleeperberthExtensionStatus", SleeperberthExtensionStatus);
        editor.putLong("shifthoursAssignedAfterExtension", shifthoursAssignedAfterExtension);
        editor.commit();
    }

    public static boolean getSleeperberthExtensionStatus(Context context)
    {
        return getSharedPreferences(context).getBoolean("SleeperberthExtensionStatus",false);
    }
    public static long getshiftHrAssignedAfterExtension(Context context)
    {
        return getSharedPreferences(context).getLong("shifthoursAssignedAfterExtension",0);
    }




    public static long getRemainingDrivingsHours(Context context)
    {
        return getSharedPreferences(context).getLong("remainingDrivingsHours",0);
    }
    public static long getRemainingDayShiftHours(Context context)
    {
        return getSharedPreferences(context).getLong("remainingDayShiftHours",0);
    }

    public static void SetOffDutyStatus(Context context, boolean offDutyStatus)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putBoolean("offDutyStatus", offDutyStatus);
        editor.commit();
    }

    public static boolean getOffDutyStatus(Context context)
    {
        return getSharedPreferences(context).getBoolean("offDutyStatus", false);
    }
    public static void SaveDriversSelectedStatus(Context context, String dvrstatus)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putString("driversSelectedStatus", dvrstatus);
        editor.commit();
    }
    public static String getDriversSelectedStatus(Context context)
    {
        return getSharedPreferences(context).getString("driversSelectedStatus","0");
    }

    public static void SaveCurrentStatus(Context context, String currentStatus)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putString("currentStatus", currentStatus);
        editor.commit();
    }

    public static String retrieveCurrentStatus(Context context)
    {
        return getSharedPreferences(context).getString("currentStatus","0");
    }

    public static void DrivingStatusInterrupted(Context context, boolean drivingStatusInterruptedStatus)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putBoolean("drivingStatusInterruptedStatus", drivingStatusInterruptedStatus);
        editor.commit();
    }

    public static boolean getDrivingInteruptedStatus(Context context)
    {
        return getSharedPreferences(context).getBoolean("drivingStatusInterruptedStatus", false);
    }

    public static void SaveDrivingTimerStatusInString(Context context, String timerValueInString)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putString("timerValueInString", timerValueInString);
        editor.commit();
    }

    public static String getDrivingTimerStatusInString(Context context)
    {
        return getSharedPreferences(context).getString("timerValueInString","0");
    }

    public static void DayCounter(Context context, int number)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putInt("DayCount", number);
        editor.commit();
    }

    public static int getDayCount(Context context)
    {
        return getSharedPreferences(context).getInt("DayCount",0);
    }

    public static void WeekCounter(Context context, int number)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putInt("WeekCounter", number);
        editor.commit();
    }

    public static int getWeekCounter(Context context)
    {
        return getSharedPreferences(context).getInt("WeekCounter",0);
    }

    public static void MinTwoHourSleeperBerth(Context context, boolean minTwoHourSleeperBerth)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putBoolean("minTwoHourSleeperBerth", minTwoHourSleeperBerth);
        editor.commit();
    }

    public static boolean getMinTwoHourSleeperBerth(Context context)
    {
        return getSharedPreferences(context).getBoolean("minTwoHourSleeperBerth", false);
    }

    public static void MinTwoHoursOffDuty(Context context, boolean minTwoHoursOffDuty)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putBoolean("minTwoHoursOffDuty", minTwoHoursOffDuty);
        editor.commit();
    }

    public static boolean getMinTwoHoursOffDutyStatus(Context context)
    {
        return getSharedPreferences(context).getBoolean("minTwoHoursOffDuty", false);
    }


    public static void HosErrorStatus(Context context, boolean hosErrorStatus)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putBoolean("hosErrorStatus", hosErrorStatus);
        editor.commit();
    }

//    public static boolean getHosErrorStatus(Context context)
//    {
//        return getSharedPreferences(context).getBoolean("hosErrorStatus", false);
//    }
//
//    public static void SelectedExemptionName(Context context, String exemptionName)
//    {
//        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
//        editor.putString("exemptionName", exemptionName);
//        editor.commit();
//    }
//
//    public static String getSelectedExemptionName(Context context)
//    {
//        return getSharedPreferences(context).getString("exemptionName","none");
//    }
//    public static void AdverseExemptionsEnabled(Context context, boolean adverseExemptionsEnabledStatus)
//    {
//        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
//        editor.putBoolean("adverseExemptionsEnabledStatus", adverseExemptionsEnabledStatus);
//        editor.commit();
//    }
//    public static boolean getAdverseExemptionsStatus(Context context)
//    {
//        return getSharedPreferences(context).getBoolean("adverseExemptionsEnabledStatus", false);
//    }

    public static void AdverseExemptionsTaken(Context context, boolean adverseExemptionsEnabledTaken,
                                              int newShiftHoursAssigned)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putBoolean("adverseExemptionsEnabledTaken", adverseExemptionsEnabledTaken);
        editor.putInt("newShiftHoursAssigned", newShiftHoursAssigned);
        editor.commit();
    }
    public static boolean getAdverseExemptionsTakenStatus(Context context)
    {
        return getSharedPreferences(context).getBoolean("adverseExemptionsEnabledTaken", false);
    }
    public static int getAdverseExemptionsTakenValue(Context context)
    {
        return getSharedPreferences(context).getInt("newShiftHoursAssigned", 0);
    }

    public static void EmergencyExceptionStatus(Context context, boolean emergencyExceptionStatus)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putBoolean("emergencyExceptionStatus", emergencyExceptionStatus);
        editor.commit();
    }

    public static boolean getEmergencyExceptionStatus(Context context)
    {
        return getSharedPreferences(context).getBoolean("emergencyExceptionStatus",false);
    }

    public static void HundredMileRadius(Context context, boolean hundredMileRadiusStatus)
    {
        System.out.println("From Shared Pref Hundred Mile Radius "+hundredMileRadiusStatus);
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putBoolean("hundredMileRadiusStatus", hundredMileRadiusStatus);
        editor.commit();
    }

    public static boolean getHundredMileRadiusStatus(Context context)
    {
        return  getSharedPreferences(context).getBoolean("hundredMileRadiusStatus", false);
    }

    public static void SixteenHourHaul(Context context, boolean sixteenHourHaulStatus)
    {
        System.out.println("From Shared Pref SixteenHourHaul "+sixteenHourHaulStatus);
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putBoolean("sixteenHourHaulStatus", sixteenHourHaulStatus);
        editor.commit();
    }

    public static void agriculturalExemption(Context context, boolean agriculturalExemptionStatus)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putBoolean("agriculturalExemptionStatus", agriculturalExemptionStatus);
        editor.commit();
    }

    public static boolean getAgriculturalExemptionStatus(Context context)
    {
        return getSharedPreferences(context).getBoolean("agriculturalExemptionStatus",false);
    }


    public static boolean getSixteenHourHaulStatus(Context context)
    {
        return  getSharedPreferences(context).getBoolean("sixteenHourHaulStatus", false);
    }

    public static void SaveShiftChangeStatus(Context context, boolean checkForShiftChangeStatus)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putBoolean("checkForShiftChangeStatus", checkForShiftChangeStatus);
        editor.commit();
        System.out.println("From sharedPref "+checkForShiftChangeStatus);
    }

    public static boolean GetShiftChangeStatus(Context context)
    {
        return getSharedPreferences(context).getBoolean("checkForShiftChangeStatus", false);
    }

    public static void SaveTripId(Context context, String tripId)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putString("tripId", tripId);
        editor.commit();
    }

    public static String getTripId(Context context)
    {
        System.out.println("Called from sharedPref Trip id value "+getSharedPreferences(context).getString("tripId","0"));
        return getSharedPreferences(context).getString("tripId","0");
    }

    public static void LoadingStatus(Context context, boolean loadingStatus)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putBoolean("loadingStatus", loadingStatus);
        editor.commit();
    }

    public static boolean getLoadingStatus(Context context)
    {
        return getSharedPreferences(context).getBoolean("loadingStatus", false);
    }

    public static void IsLoading(Context context, boolean isLoading)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putBoolean("isLoading", isLoading);
        editor.commit();
    }

    public static boolean IsDriverLoading(Context context)
    {
        return getSharedPreferences(context).getBoolean("isLoading", false);
    }

    /*public static void SumOfDifferenceOfDistance(Context context, Double difference)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putLong("difference", Double.doubleToLongBits(difference));
        editor.commit();
    }

    public static Double currentSumOfDifferenceOfDistanceValue(Context context)
    {
        //return getSharedPreferences(context).getFloat("difference", 0);
        return Double.longBitsToDouble(prefs.getLong("Latitude", 0);
    }*/

    public static void SumOfDifferenceOfDistance(Context context, float difference)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putFloat("difference", difference);
        editor.commit();
    }

    public static float currentSumOfDifferenceOfDistanceValue(Context context)
    {
        return getSharedPreferences(context).getFloat("difference",0);
    }

    public static void SaveDriverDetailsFromDriverDetailsPage(Context context, String truck_unit_no, String trailer_unit_no,
                                                              String companyDetails, String co_driver, String co_driverId)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putString("truck_unit_no", truck_unit_no);
        editor.putString("trailer_unit_no", trailer_unit_no);
        editor.putString("companyDetails", companyDetails);
        editor.putString("co_driverDetails", co_driver);
        editor.putString("co_driverId", co_driverId);
        editor.commit();
    }

    public static String getTruckUnitNo(Context context)
    {
        return getSharedPreferences(context).getString("truck_unit_no","0");
    }

    public static String getTrailer_unit_no(Context context)
    {
        return getSharedPreferences(context).getString("trailer_unit_no","0");
    }

    public static String getCompanyDetils(Context context)
    {
        return getSharedPreferences(context).getString("companyDetails","0");
    }

    public static String getCoDriverId(Context context)
    {
        return getSharedPreferences(context).getString("co_driverId", "0");
    }

    public static void SaveStartTripTime(Context context, String startTripTime)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putString("startTripTime", startTripTime);
        editor.commit();
    }

    public static String getStartTripTime(Context context)
    {
        return getSharedPreferences(context).getString("startTripTime", "0");
    }

    public static void OldTripDistance(Context context, float oldTripDistance)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putFloat("oldTripDistance", oldTripDistance);
        editor.commit();
    }

    public static float getOldTripDistance(Context context)
    {
        return getSharedPreferences(context).getFloat("oldTripDistance",0);
    }

    public static void SaveSignaturePath(Context context, String signaturePath)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putString("signaturePath", signaturePath);
        editor.commit();
    }

    public static String getSignatureImagePath(Context context)
    {
        return getSharedPreferences(context).getString("signaturePath","0");
    }

    public static void SaveDvirSignaturePath(Context context, String SaveDvirSignaturePath)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putString("SaveDvirSignaturePath", SaveDvirSignaturePath);
        editor.commit();
    }

    public static String getDvirSignatureImagePath(Context context)
    {
        return getSharedPreferences(context).getString("SaveDvirSignaturePath","0");
    }


    public static void CompanyAddressFromLoginPage(Context context, String companyAddress)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putString("companyAddress", companyAddress);
        editor.commit();
    }

    public static String getCompanyAddress(Context context)
    {
        return getSharedPreferences(context).getString("companyAddress","0");
    }

    public static void FourteenSixteenHoursError(Context context, boolean fourteenSixteenHoursErrorStatus)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putBoolean("fourteenSixteenHoursErrorStatus", fourteenSixteenHoursErrorStatus);
        editor.commit();
    }
    public static boolean getFourteenSixteenHoursErrorStatus(Context context)
    {
        System.out.println("From 14 or 16 hours status "+getSharedPreferences(context).getBoolean("fourteenSixteenHoursErrorStatus", false));
        return getSharedPreferences(context).getBoolean("fourteenSixteenHoursErrorStatus", false);
    }

    public static void SixtySevntyHourError(Context context, boolean sixtySevntyHourErrorStatus)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putBoolean("sixtySevntyHourErrorStatus", sixtySevntyHourErrorStatus);
        editor.commit();
    }

    public static boolean getSixtySevntyHourError(Context context)
    {
        System.out.println("From 60 or 70 hours status "+getSharedPreferences(context).getBoolean("sixtySevntyHourErrorStatus", false));
        return getSharedPreferences(context).getBoolean("sixtySevntyHourErrorStatus", false);
    }

    public static void SevenEightDaysError(Context context, boolean sevenEightDaysErrorStatus)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putBoolean("sevenEightDaysErrorStatus", sevenEightDaysErrorStatus);
        editor.commit();
    }

    public static boolean getSevenEightDaysError(Context context)
    {
        System.out.println("From 7 or 8 days hours status "+getSharedPreferences(context).getBoolean("sevenEightDaysErrorStatus", false));
        return getSharedPreferences(context).getBoolean("sevenEightDaysErrorStatus", false);
    }

    public static void ThirtyMinuteBreakError (Context context, boolean thirtyMinuteBreakError)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putBoolean("thirtyMinuteBreakError", thirtyMinuteBreakError);
        editor.commit();
    }

    public static boolean getThirtyMinuteBreakError(Context context)
    {
        System.out.println("From Shared Pref 30 minute break status "+getSharedPreferences(context).getBoolean("thirtyMinuteBreakError", false));
        return getSharedPreferences(context).getBoolean("thirtyMinuteBreakError", false);
    }

    public static void DrivingOverElevenHours(Context context, boolean drivingOverElevenHoursStatus)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putBoolean("drivingOverElevenHoursStatus", drivingOverElevenHoursStatus);
        editor.commit();
    }

    public static boolean getDrivingOverElevenHours(Context context)
    {
        System.out.println("From Shared Driving over 11 hours status "+getSharedPreferences(context).getBoolean("drivingOverElevenHoursStatus", false));
        return getSharedPreferences(context).getBoolean("drivingOverElevenHoursStatus", false);
    }

    public static void SaveAllTheErrors(Context context, String errorsGenerated)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putString("errorsGenerated", errorsGenerated);
        editor.commit();
    }

    public static String getAllTheErrors(Context context)
    {
        return getSharedPreferences(context).getString("errorsGenerated", "0");
    }

    public static void UploadLogsTimerClassIntilizationStatus(Context context, boolean uploadLogsTimerClassIntilizationStatus)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putBoolean("uploadLogsTimerClassIntilizationStatus", uploadLogsTimerClassIntilizationStatus);
        editor.commit();
    }

    public static boolean getUploadLogsTimerClassIntilizationStatus(Context context)
    {
        return getSharedPreferences(context).getBoolean("uploadLogsTimerClassIntilizationStatus", false);
    }

    public static void AssignedWeeklyCycleInMinutes(Context context, long assignedWeeklyCycleMinutes)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putLong("assignedWeeklyCycleMinutes", assignedWeeklyCycleMinutes);
        editor.commit();
    }

    public static long getAssignedWeeklyCycle(Context context)
    {
        return getSharedPreferences(context).getLong("assignedWeeklyCycleMinutes",0);
    }

    public static void ViewStarted(Context context, boolean viewStartedBoolean)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putBoolean("viewStartedBoolean", viewStartedBoolean);
        editor.commit();
    }

    public static Boolean getViewStartedStatus(Context context)
    {
        return getSharedPreferences(context).getBoolean("viewStartedBoolean", false);
    }

    public static void DriverStatusViewStarted(Context context, boolean driverStatusViewStarted)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putBoolean("driverStatusViewStarted", driverStatusViewStarted);
        editor.commit();
    }

    public static Boolean getDriverStatusViewStartedStatus(Context context)
    {
        return getSharedPreferences(context).getBoolean("driverStatusViewStarted", false);
    }

    public static void SaveDriverStatusValueAndTripStatusValue(Context context, String drivingStatusNumber, String tripStatusNumber)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putString("drivingStatusNumber", drivingStatusNumber);
        editor.putString("tripStatusNumber", tripStatusNumber);
        editor.commit();
    }

    public static String getDriverStatusValue(Context context)
    {
        return getSharedPreferences(context).getString("drivingStatusNumber","0");
    }
    public static String getTripStatusValue(Context context)
    {
        return getSharedPreferences(context).getString("tripStatusNumber","0");
    }


    public static void SaveTripMiles(Context context, float tripMiles)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putFloat("tripMiles", tripMiles);
        editor.commit();
    }
    public static float getTripMiles(Context context)
    {
        return getSharedPreferences(context).getFloat("tripMiles",0);
    }

    public static void SaveMilesForToday(Context context, float milesToday)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putFloat("milesToday", milesToday);
        editor.commit();
    }
    public static float getMilestoday(Context context)
    {
        return getSharedPreferences(context).getFloat("milesToday",0);
    }
//
//    public static void SaveTripMiles(Context context, double tripMiles)
//    {
//        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
//        editor.putString("tripMiles",String.valueOf(tripMiles));
//        editor.commit();
//    }
//    public static double getTripMiles(Context context)
//    {
//        return Double.parseDouble(getSharedPreferences(context).getString("tripMiles","0"));
//    }
//
//    public static void SaveMilesForToday(Context context, double milesToday)
//    {
//        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
//        editor.putString("milesToday", String.valueOf(milesToday));
//        editor.commit();
//    }
//    public static double getMilestoday(Context context)
//    {
//        return Double.parseDouble(getSharedPreferences(context).getString("milesToday","0"));
//    }

    public static void SaveDriverLoginId(Context context, String driverLoginId)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putString("driverLoginId", driverLoginId);
        editor.commit();
    }

    public static String getDriverLoginId(Context context)
    {
        return getSharedPreferences(context).getString("driverLoginId","0");
    }

    public static void SaveSelectedDevice(Context context, int deviceSelected)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putInt("deviceSelected", deviceSelected);
        editor.commit();
    }

    public static void SaveEldId(Context context, String deviceEldId)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putString("deviceEldId", deviceEldId);
        editor.commit();
    }

    public static String getDeviceEldId(Context context)
    {
        return getSharedPreferences(context).getString("deviceEldId","0");
    }



    public static void SavebreakOrResetStartedUPtime(Context context, long breaktime)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putLong("breakOrResetTimeStartedUP", breaktime);
        editor.commit();
    }
    public static long getbreakOrResetStartedUPtime(Context context)
    {
        return getSharedPreferences(context).getLong("breakOrResetTimeStartedUP", 0);
    }

    public static void SaveBreakOrResetCountDownTime(Context context, long breaktime, boolean breakstarted,int breakOrResetStartedChoice)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putLong("breakOrResetTime", breaktime);
        editor.putBoolean("breakOrResetStarted", breakstarted);
        editor.putInt("breakOrResetStartedChoice",breakOrResetStartedChoice);
        editor.commit();
    }
    public static int getBreakOrResetCountDownTimerChoice(Context context)
    {
        return getSharedPreferences(context).getInt("breakOrResetStartedChoice", 3);
    }

    public static Boolean getBreakOrResetCountDownTimerStatus(Context context)
    {
        return getSharedPreferences(context).getBoolean("breakOrResetStarted", false);
    }

    public static Long getBreakOrResetCountDownTimeValue(Context context)
    {
        return getSharedPreferences(context).getLong("breakOrResetTime", 0);
    }

    public static void saveLocationInfoModel(Context ctx, LocationInfoModel locationInfoModel) {
        String data = (new Gson()).toJson(locationInfoModel);
        getSharedPreferences(ctx).edit().putString(PREF_LOCATION_INFO_INFORMATION, data).apply();
    }

    public static LocationInfoModel getLocationInfoModel(Context activity) {
        Gson gson = new Gson();
        String data = getSharedPreferences(activity).getString(PREF_LOCATION_INFO_INFORMATION, null);
        return data == null ? null : gson.fromJson(data, LocationInfoModel.class);
    }

    public static void SavecurretMileFixedVariable(Context context, float curretMileFixedVar)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putFloat("curretMileFixedVar", curretMileFixedVar);
        editor.commit();
    }

    public static float getcurretMileFixedVariable(Context context)
    {
        return getSharedPreferences(context).getFloat("curretMileFixedVar", 0);
    }

    public static void SaveStartTimeForNoOfDaysPassedCalculation(Context context, String startDate, String startTime)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putString("startDate", startDate);
        editor.putString("startTime", startTime);
        editor.commit();
    }

    public static void SaveEndTimeForNoOfDaysPassedCalculation(Context context, String endDate, String endTime)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putString("endDate", endDate);
        editor.putString("endTime", endTime);
        editor.commit();
    }

    public static void SaveBluetoothConnectedStatus(Context context, String bluetoothConnectedStatus)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putString("bluetoothConnectedStatus", bluetoothConnectedStatus);
        editor.commit();
    }

    public static String GetBluetoothConnectedStatus(Context context)
    {
        return getSharedPreferences(context).getString("bluetoothConnectedStatus", "0");
    }


    public static String getStartDate(Context context)
    {
        return getSharedPreferences(context).getString("startDate", "0");
    }

    public static String getStartTime(Context context)
    {
        return getSharedPreferences(context).getString("startTime", "0");
    }

    public static String getEndDate(Context context)
    {
        return getSharedPreferences(context).getString("endDate", "0");
    }

    public static String getEndTime(Context context)
    {
        return getSharedPreferences(context).getString("endTime", "0");
    }

    public static void CheckSettingStatus(Context context, Boolean checkSettingStatus)
    {
        SharedPreferences.Editor editor = getSharedPreferences(context).edit();
        editor.putBoolean("checkSettingStatus", checkSettingStatus);
        editor.commit();
    }

    public static Boolean getSettingsStatus(Context context)
    {
        return getSharedPreferences(context).getBoolean("checkSettingStatus", false);
    }


}
