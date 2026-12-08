package com.ecommerce.ecommerce_backend.common.response;

import lombok.Data;

@Data
public class ApiResponse<T> {

    private String message;
    private boolean success;
    private T data;

    public static <T> ApiResponse<T> success(String message, T Data){

        ApiResponse response = new ApiResponse();
        response.setMessage(message);
        response.setData(Data);
        response.setSuccess(true);

        return response;

    }

    public static <T> ApiResponse<T> failure(String message){

        ApiResponse response = new ApiResponse();
        response.setMessage(message);
        response.setSuccess(false);
        response.setData(null);

        return response;
    }


}
