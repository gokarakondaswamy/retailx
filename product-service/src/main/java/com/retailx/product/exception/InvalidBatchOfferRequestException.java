package com.retailx.product.exception;

public class InvalidBatchOfferRequestException extends  RuntimeException{
    public  InvalidBatchOfferRequestException(String message){
        super(message);
    }
}
