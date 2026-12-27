package com.retailx.orderservice.constants;

public class OrderConstants {

    public static final String IDEMPOTENCY_CONFLICT = "Idempotency key was already used for a different request";
    public static final String DUPLICATE_OFFER_IDS ="Duplicate offer IDs are not allowed in the request";
    public static  final String MISSING_OFFER= "Product Service response is missing offer:%d ";
    public static final  String DUPLICATE_RESPONSE_OFFER_IDS="Product Service returned duplicate offer IDs";
    public static  final String INVALID_RESPONSE ="Product Service returned an invalid response";
    public static final String ORDER_NOT_FOUND ="order not found";
}
