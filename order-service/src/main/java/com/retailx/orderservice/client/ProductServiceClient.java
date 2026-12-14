package com.retailx.orderservice.client;

import com.retailx.orderservice.dto.BatchProductOfferRequest;
import com.retailx.orderservice.dto.BatchProductOfferResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "product-service",
        url = "${product.service.url}"
)
public interface ProductServiceClient {

    @PostMapping("/product-offers/batch")
    BatchProductOfferResponse getBatchProductOffers(
            @RequestBody BatchProductOfferRequest request
    );
}