package com.gov.officeseniors.remote;

public class UserStatisticsResponse {
    private boolean success;
    private String message;
    private UserStatisticsData data;

    // Getters and setters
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

    public UserStatisticsData getData() {
        return data;
    }

    public void setData(UserStatisticsData data) {
        this.data = data;
    }

    public static class UserStatisticsData {
        private int totalUsers;
        private int adminCount;
        private int staffCount;
        private int seniorCount;

        // Getters and setters
        public int getTotalUsers() {
            return totalUsers;
        }

        public void setTotalUsers(int totalUsers) {
            this.totalUsers = totalUsers;
        }

        public int getAdminCount() {
            return adminCount;
        }

        public void setAdminCount(int adminCount) {
            this.adminCount = adminCount;
        }

        public int getStaffCount() {
            return staffCount;
        }

        public void setStaffCount(int staffCount) {
            this.staffCount = staffCount;
        }

        public int getSeniorCount() {
            return seniorCount;
        }

        public void setSeniorCount(int seniorCount) {
            this.seniorCount = seniorCount;
        }
    }
}
