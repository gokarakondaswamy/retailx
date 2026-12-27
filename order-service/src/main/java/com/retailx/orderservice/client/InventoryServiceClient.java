package com.retailx.orderservice.client;

import com.retailx.common.dto.ApiResponse;
import com.retailx.orderservice.dto.InventoryReserveBatchResponse;
import com.retailx.orderservice.dto.ReserveInventoryBatchRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient (
        name="Inventory-service",
        url="${inventory.service.url}"
)
public interface InventoryServiceClient {

    @PostMapping("/api/v1/inventory/reservations")
    ApiResponse<InventoryReserveBatchResponse> reserveInventoryBatchRequest(@RequestBody ReserveInventoryBatchRequest request);
}
