package com.gov.officeseniors.remote;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ContactsResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("data")
    private List<Contact> data;

    @SerializedName("count")
    private int count;

    public ContactsResponse() {}

    public ContactsResponse(boolean success, List<Contact> data, int count) {
        this.success = success;
        this.data = data;
        this.count = count;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public List<Contact> getData() {
        return data;
    }

    public void setData(List<Contact> data) {
        this.data = data;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    @Override
    public String toString() {
        return "ContactsResponse{" +
                "success=" + success +
                ", data=" + data +
                ", count=" + count +
                '}';
    }
}

