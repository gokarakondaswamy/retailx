package com.retailx.orderservice.service;

import com.retailx.common.enums.OrderStatus;
import com.retailx.orderservice.constants.OrderConstants;
import com.retailx.orderservice.dto.*;
import com.retailx.orderservice.entity.Order;
import com.retailx.orderservice.entity.OrderItem;
import com.retailx.orderservice.entity.ShippingAddress;
import com.retailx.orderservice.exception.IdempotencyConflictException;
import com.retailx.orderservice.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository){
        this.orderRepository=orderRepository;
    }

    public OrderResponse checkout(CheckoutRequest request,String idempotencyKey){
        Optional<Order> order=orderRepository.findByIdempotencyKey(idempotencyKey);
        OrderResponse response = new OrderResponse();

        if(order.isEmpty()){
            Long customerId = request.getCustomerId();
            List<OrderItemRequest> items = request.getItems();
            ShippingAddressRequest address= request.getAddress();
            ShippingAddress shippingAddress = new ShippingAddress();
            shippingAddress.setCity(address.getCity());
            shippingAddress.setPostalCode(address.getPostalCode());
            Order newOrder= new Order();
            newOrder.setCustomerId(customerId);
            newOrder.setIdempotencyKey(idempotencyKey);
            newOrder.setStatus(OrderStatus.PENDING);
            newOrder.setShippingAddress(shippingAddress);
        }
        else{
            if(isSameRequest(order.get(),request)){

                return toOrderResponse(order.get());

            }
            else{
                throw new IdempotencyConflictException(
                        OrderConstants.IDEMPOTENCY_CONFLICT
                );
            }
        }
        return response;

    }
    private boolean isSameRequest(Order existingOrder, CheckoutRequest request) {
        if(Objects.equals(existingOrder.getCustomerId(),request.getCustomerId()) ){
            ShippingAddress existingShippingAddress = existingOrder.getShippingAddress();
            ShippingAddressRequest requestShippingAddress  = request.getAddress();
            if(Objects.equals(existingShippingAddress.getCity(),requestShippingAddress.getCity()) && Objects.equals(existingShippingAddress.getPostalCode(),requestShippingAddress.getPostalCode()) ){
                List<OrderItem>  existingOrderItem = existingOrder.getItems();
                List<OrderItemRequest>  requestOrderItem = request.getItems();
                if(existingOrderItem.size()!= requestOrderItem.size())return false;
                Map<Long, Integer> existingItemsMap = new HashMap<>();
                Map<Long, Integer> requestItemsMap = new HashMap<>();
                for(int i=0;i<existingOrderItem.size();i++){
                    if (requestItemsMap.containsKey(requestOrderItem.get(i).getOfferId())) {
                        return false;
                    }
                    existingItemsMap.put( existingOrderItem.get(i).getOfferId(),existingOrderItem.get(i).getQuantity());
                    requestItemsMap.put(requestOrderItem.get(i).getOfferId(),requestOrderItem.get(i).getQuantity());
                }
                return existingItemsMap.equals(requestItemsMap);
            }
            return false;
        }
        return false;
    }

    private OrderResponse toOrderResponse(Order orderResp){
        OrderResponse response = new OrderResponse();

        response.setOrderId(orderResp.getOrderId());
        response.setStatus(orderResp.getStatus());
        response.setCustomerId(orderResp.getCustomerId());
        List<OrderItemResponse> itemResponses = new ArrayList<>();
        for(OrderItem item:orderResp.getItems()){
            OrderItemResponse itemResponse = new OrderItemResponse();
            itemResponse.setProductId(item.getProductId());
            itemResponse.setProductName(item.getProductName());
            itemResponse.setQuantity(item.getQuantity());
            itemResponse.setItemTotal(item.getItemTotal());
            itemResponse.setVendorId(item.getVendorId());
            itemResponse.setVendorName(item.getVendorName());
            itemResponse.setUnitPriceAtPurchase(item.getUnitPriceAtPurchase());
            itemResponse.setOfferId(item.getOfferId());
            itemResponses.add(itemResponse);
        }
        response.setItems(itemResponses);
        response.setTotalAmount(orderResp.getTotalAmount());
        ShippingAddressResponse shippingAddress = new ShippingAddressResponse();
        ShippingAddress SAResponse=orderResp.getShippingAddress();
        shippingAddress.setCity(SAResponse.getCity());
        shippingAddress.setPostalCode(SAResponse.getPostalCode());

        response.setShippingAddress(shippingAddress);

        response.setCreatedAt(orderResp.getCreatedAt());
        response.setUpdatedAt(orderResp.getUpdatedAt());

        return  response;

    }
}
