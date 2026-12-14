package com.retailx.orderservice.exception;

public class DuplicateCheckoutOfferException extends  RuntimeException{
    public  DuplicateCheckoutOfferException(String message){
        super(message);
    }
}
