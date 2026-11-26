package com.retailx.orderservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;


public class OrderItemRequest {

    @NotNull
    @Positive
    private Long offerId;

    @NotNull
    @Positive
    private Integer  quantity;

    public Long getOfferId() {
        return offerId;
    }

    public void setOfferId(Long offerId) {
        this.offerId = offerId;
    }

    public Integer  getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer  quantity) {
        this.quantity = quantity;
    }
}
