package com.retailx.orderservice.exception;

public class InvalidProductServiceResponseException extends  RuntimeException{
    public  InvalidProductServiceResponseException(String message){
        super(message);
    }
}
