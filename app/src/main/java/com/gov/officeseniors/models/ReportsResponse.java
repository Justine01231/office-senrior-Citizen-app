package com.gov.officeseniors.models;

import java.util.List;

public class ReportsResponse {
    private boolean success;
    private String message;
    private String error;
    private ReportsData data;

    // Constructors
    public ReportsResponse() {}

    public ReportsResponse(boolean success, String message, ReportsData data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public ReportsData getData() {
        return data;
    }

    public void setData(ReportsData data) {
        this.data = data;
    }

    // Inner classes for nested data structure
    public static class ReportsData {
        private Period period;
        private Overview overview;
        private List<AppointmentTypeCount> appointmentsByType;
        private List<AppointmentStatusCount> appointmentsByStatus;
        private HealthRecords healthRecords;
        private List<StaffPerformance> staffPerformance;
        private Trends trends;

        // Getters and Setters
        public Period getPeriod() {
            return period;
        }

        public void setPeriod(Period period) {
            this.period = period;
        }

        public Overview getOverview() {
            return overview;
        }

        public void setOverview(Overview overview) {
            this.overview = overview;
        }

        public List<AppointmentTypeCount> getAppointmentsByType() {
            return appointmentsByType;
        }

        public void setAppointmentsByType(List<AppointmentTypeCount> appointmentsByType) {
            this.appointmentsByType = appointmentsByType;
        }

        public List<AppointmentStatusCount> getAppointmentsByStatus() {
            return appointmentsByStatus;
        }

        public void setAppointmentsByStatus(List<AppointmentStatusCount> appointmentsByStatus) {
            this.appointmentsByStatus = appointmentsByStatus;
        }

        public HealthRecords getHealthRecords() {
            return healthRecords;
        }

        public void setHealthRecords(HealthRecords healthRecords) {
            this.healthRecords = healthRecords;
        }

        public List<StaffPerformance> getStaffPerformance() {
            return staffPerformance;
        }

        public void setStaffPerformance(List<StaffPerformance> staffPerformance) {
            this.staffPerformance = staffPerformance;
        }

        public Trends getTrends() {
            return trends;
        }

        public void setTrends(Trends trends) {
            this.trends = trends;
        }
    }

    public static class Period {
        private int days;
        private String startDate;
        private String endDate;

        // Getters and Setters
        public int getDays() {
            return days;
        }

        public void setDays(int days) {
            this.days = days;
        }

        public String getStartDate() {
            return startDate;
        }

        public void setStartDate(String startDate) {
            this.startDate = startDate;
        }

        public String getEndDate() {
            return endDate;
        }

        public void setEndDate(String endDate) {
            this.endDate = endDate;
        }
    }

    public static class Overview {
        private int totalSeniors;
        private int activeSeniors;
        private int activePrograms;
        private int totalAppointments;
        private int completionRate;

        // Getters and Setters
        public int getTotalSeniors() {
            return totalSeniors;
        }

        public void setTotalSeniors(int totalSeniors) {
            this.totalSeniors = totalSeniors;
        }

        public int getActiveSeniors() {
            return activeSeniors;
        }

        public void setActiveSeniors(int activeSeniors) {
            this.activeSeniors = activeSeniors;
        }

        public int getActivePrograms() {
            return activePrograms;
        }

        public void setActivePrograms(int activePrograms) {
            this.activePrograms = activePrograms;
        }

        public int getTotalAppointments() {
            return totalAppointments;
        }

        public void setTotalAppointments(int totalAppointments) {
            this.totalAppointments = totalAppointments;
        }

        public int getCompletionRate() {
            return completionRate;
        }

        public void setCompletionRate(int completionRate) {
            this.completionRate = completionRate;
        }
    }

    public static class AppointmentTypeCount {
        private String type;
        private int count;

        // Getters and Setters
        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public int getCount() {
            return count;
        }

        public void setCount(int count) {
            this.count = count;
        }
    }

    public static class AppointmentStatusCount {
        private String status;
        private int count;

        // Getters and Setters
        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public int getCount() {
            return count;
        }

        public void setCount(int count) {
            this.count = count;
        }
    }

    public static class HealthRecords {
        private int medications;
        private int checkups;
        private int emergencies;
        private int homeVisits;

        // Getters and Setters
        public int getMedications() {
            return medications;
        }

        public void setMedications(int medications) {
            this.medications = medications;
        }

        public int getCheckups() {
            return checkups;
        }

        public void setCheckups(int checkups) {
            this.checkups = checkups;
        }

        public int getEmergencies() {
            return emergencies;
        }

        public void setEmergencies(int emergencies) {
            this.emergencies = emergencies;
        }

        public int getHomeVisits() {
            return homeVisits;
        }

        public void setHomeVisits(int homeVisits) {
            this.homeVisits = homeVisits;
        }
    }

    public static class StaffPerformance {
        private String name;
        private int completionRate;
        private int totalAppointments;
        private int completedAppointments;

        // Getters and Setters
        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getCompletionRate() {
            return completionRate;
        }

        public void setCompletionRate(int completionRate) {
            this.completionRate = completionRate;
        }

        public int getTotalAppointments() {
            return totalAppointments;
        }

        public void setTotalAppointments(int totalAppointments) {
            this.totalAppointments = totalAppointments;
        }

        public int getCompletedAppointments() {
            return completedAppointments;
        }

        public void setCompletedAppointments(int completedAppointments) {
            this.completedAppointments = completedAppointments;
        }
    }

    public static class Trends {
        private int seniorsGrowth;
        private int appointmentsGrowth;
        private int healthRecordsGrowth;
        private int completionRateChange;

        // Getters and Setters
        public int getSeniorsGrowth() {
            return seniorsGrowth;
        }

        public void setSeniorsGrowth(int seniorsGrowth) {
            this.seniorsGrowth = seniorsGrowth;
        }

        public int getAppointmentsGrowth() {
            return appointmentsGrowth;
        }

        public void setAppointmentsGrowth(int appointmentsGrowth) {
            this.appointmentsGrowth = appointmentsGrowth;
        }

        public int getHealthRecordsGrowth() {
            return healthRecordsGrowth;
        }

        public void setHealthRecordsGrowth(int healthRecordsGrowth) {
            this.healthRecordsGrowth = healthRecordsGrowth;
        }

        public int getCompletionRateChange() {
            return completionRateChange;
        }

        public void setCompletionRateChange(int completionRateChange) {
            this.completionRateChange = completionRateChange;
        }
    }
}
