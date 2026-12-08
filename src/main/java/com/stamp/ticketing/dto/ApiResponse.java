package com.stamp.ticketing.dto;



import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ApiResponse<T> {
	private boolean success;
	private String message;
	private T data;
	
	public static <T> ApiResponse<T> Success(String message,T data){
		return new ApiResponse<T>(true, message, data);
	}
	
	public static <T> ApiResponse<T> failure(String message,T data){
		return new ApiResponse<T>(false, message, data);
	}

}
