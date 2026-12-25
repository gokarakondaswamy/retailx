package com.retailx.inventoryservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.ArrayList;
import java.util.List;

public class InventoryReserveBatchResponse {
    @NotNull
    @Positive
    private Long orderId;

    @NotEmpty
    @Valid
    private List<InventoryReservationResponse> items = new ArrayList<>();

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public List<InventoryReservationResponse> getItems() {
        return items;
    }

    public void setItems(List<InventoryReservationResponse> items) {
        this.items = items;
    }
    public void  addItem(InventoryReservationResponse request){
        items.add(request);
    }
}
