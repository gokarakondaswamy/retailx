package com.retailx.inventoryservice.exception;

public class DuplicateOfferInBatchException extends  RuntimeException{
    public DuplicateOfferInBatchException(String message){
        super(message);
    }
}
