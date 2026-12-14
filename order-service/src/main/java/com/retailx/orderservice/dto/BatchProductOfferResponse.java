package com.retailx.orderservice.dto;

import java.util.List;

public class BatchProductOfferResponse {

    private List<ProductOfferResponse> offers;

    public List<ProductOfferResponse> getOffers() {
        return offers;
    }

    public void setOffers(List<ProductOfferResponse> offers) {
        this.offers = offers;
    }
}