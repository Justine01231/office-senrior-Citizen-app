package com.gov.officeseniors.models;

public class FinancialStatsResponse {
    private boolean success;
    private StatsData data;

    public static class StatsData {
        private String totalDistributed;
        private String totalClaimed;
        private String totalUnclaimed;
        private int unclaimedCount;
        private int totalCount;

        // Getters and Setters
        public String getTotalDistributed() { return totalDistributed; }
        public void setTotalDistributed(String totalDistributed) { this.totalDistributed = totalDistributed; }

        public String getTotalClaimed() { return totalClaimed; }
        public void setTotalClaimed(String totalClaimed) { this.totalClaimed = totalClaimed; }

        public String getTotalUnclaimed() { return totalUnclaimed; }
        public void setTotalUnclaimed(String totalUnclaimed) { this.totalUnclaimed = totalUnclaimed; }

        public int getUnclaimedCount() { return unclaimedCount; }
        public void setUnclaimedCount(int unclaimedCount) { this.unclaimedCount = unclaimedCount; }

        public int getTotalCount() { return totalCount; }
        public void setTotalCount(int totalCount) { this.totalCount = totalCount; }
    }

    // Getters and Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public StatsData getData() { return data; }
    public void setData(StatsData data) { this.data = data; }
}
