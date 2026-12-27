package com.retailx.orderservice.controller;

import com.retailx.common.dto.ApiResponse;
import com.retailx.orderservice.dto.CheckoutRequest;
import com.retailx.orderservice.dto.InventoryReserveBatchResponse;
import com.retailx.orderservice.dto.OrderResponse;
import com.retailx.orderservice.dto.ReserveInventoryBatchRequest;
import com.retailx.orderservice.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private  final OrderService orderService;
    public OrderController(OrderService orderService){
        this.orderService=orderService;
    }

    @PostMapping("/checkout")
    public ResponseEntity<OrderResponse>checkOut(@Valid @RequestBody CheckoutRequest request , @RequestHeader("Idempotency-Key")String idempotencyKey){
        OrderResponse response=orderService.checkout(request,idempotencyKey);
        return ResponseEntity.ok(response);
    }

}
