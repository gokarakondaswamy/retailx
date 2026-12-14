package com.retailx.orderservice.controller;

import com.retailx.orderservice.client.ProductServiceClient;
import com.retailx.orderservice.dto.BatchProductOfferRequest;
import com.retailx.orderservice.dto.BatchProductOfferResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProductClientTestController {
    private final ProductServiceClient productServiceClient;
    public ProductClientTestController(ProductServiceClient productServiceClient){
        this.productServiceClient=productServiceClient;
    }
    @PostMapping("/test-product-client")
    public ResponseEntity<BatchProductOfferResponse> testProductClient(
            @Valid @RequestBody BatchProductOfferRequest request) {

        BatchProductOfferResponse response = productServiceClient.getBatchProductOffers(request);
        System.out.println(response.toString());

        return ResponseEntity.ok(response);
    }
}
