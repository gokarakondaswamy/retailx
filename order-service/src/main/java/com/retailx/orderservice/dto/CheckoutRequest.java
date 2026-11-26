package com.retailx.orderservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public class CheckoutRequest {

    @NotNull
    @Positive
    private  Long customerId;

    @NotNull
    @Size(min = 1)
    @Valid
    private List<OrderItemRequest> items;

    @NotNull
    @Valid
    private ShippingAddressRequest address;

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public List<OrderItemRequest> getItems() {
        return items;
    }

    public void setItems(List<OrderItemRequest> items) {
        this.items = items;
    }

    public ShippingAddressRequest getAddress() {
        return address;
    }

    public void setAddress(ShippingAddressRequest address) {
        this.address = address;
    }
}
