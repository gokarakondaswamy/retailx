package com.retailx.product.exception;

public class InactiveProductOfferException extends  RuntimeException{
    public InactiveProductOfferException (String message){
        super(message);
    }
}
