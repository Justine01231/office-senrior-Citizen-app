package com.gov.officeseniors.remote;

import com.google.gson.annotations.SerializedName;

public class ContactResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private Contact data;

    public ContactResponse() {}

    public ContactResponse(boolean success, String message, Contact data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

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

    public Contact getData() {
        return data;
    }

    public void setData(Contact data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "ContactResponse{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", data=" + data +
                '}';
    }
}

