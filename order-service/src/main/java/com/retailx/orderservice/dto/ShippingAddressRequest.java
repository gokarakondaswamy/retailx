package com.retailx.orderservice.dto;

import jakarta.validation.constraints.NotBlank;

public class ShippingAddressRequest {

    @NotBlank
    private String city;
    @NotBlank
    private String postalCode;

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }
}
