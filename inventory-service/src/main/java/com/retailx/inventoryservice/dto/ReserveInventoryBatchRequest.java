package com.retailx.inventoryservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public class ReserveInventoryBatchRequest {

    @NotNull
    @Positive
    private Long orderId;

    @NotEmpty
    @Valid
    private List<ReserveInventoryRequest> items;

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public List<ReserveInventoryRequest> getItems() {
        return items;
    }

    public void setItems(List<ReserveInventoryRequest> items) {
        this.items = items;
    }
}
