package com.retailx.orderservice.controller;

import com.retailx.common.dto.ApiResponse;
import com.retailx.orderservice.client.InventoryServiceClient;
import com.retailx.orderservice.client.ProductServiceClient;
import com.retailx.orderservice.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProductClientTestController {
    private final ProductServiceClient productServiceClient;
    private final InventoryServiceClient inventoryServiceClient;
    public ProductClientTestController(ProductServiceClient productServiceClient,InventoryServiceClient inventoryServiceClient){
        this.inventoryServiceClient=inventoryServiceClient;
        this.productServiceClient=productServiceClient;
    }
    @PostMapping("/test-product-client")
    public ResponseEntity<BatchProductOfferResponse> testProductClient(
            @Valid @RequestBody BatchProductOfferRequest request) {

        BatchProductOfferResponse response = productServiceClient.getBatchProductOffers(request);
        System.out.println(response.toString());

        return ResponseEntity.ok(response);
    }
    @PostMapping("/test-inventory-client")
    public ResponseEntity< ApiResponse<InventoryReserveBatchResponse>> testInventoryClient(@Valid @RequestBody ReserveInventoryBatchRequest request){
        ApiResponse<InventoryReserveBatchResponse> response = inventoryServiceClient.reserveInventoryBatchRequest(request);
        System.out.println("test sucess");
        return  ResponseEntity.ok(response);
    }
}
