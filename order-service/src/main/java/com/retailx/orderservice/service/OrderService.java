package com.retailx.orderservice.service;

import com.retailx.common.enums.OrderStatus;
import com.retailx.orderservice.client.ProductServiceClient;
import com.retailx.orderservice.constants.OrderConstants;
import com.retailx.orderservice.dto.*;
import com.retailx.orderservice.entity.Order;
import com.retailx.orderservice.entity.OrderItem;
import com.retailx.orderservice.entity.ShippingAddress;
import com.retailx.orderservice.enums.OfferStatus;
import com.retailx.orderservice.exception.IdempotencyConflictException;
import com.retailx.orderservice.exception.InvalidProductServiceResponseException;
import com.retailx.orderservice.repository.OrderRepository;
import com.retailx.orderservice.exception.DuplicateCheckoutOfferException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductServiceClient productServiceClient;

    public OrderService(OrderRepository orderRepository,ProductServiceClient productServiceClient){
        this.orderRepository=orderRepository;
        this.productServiceClient=productServiceClient;
    }

    public OrderResponse checkout(CheckoutRequest request,String idempotencyKey){
        validateUniqueOfferIds(request);
        Optional<Order> order=orderRepository.findByIdempotencyKey(idempotencyKey);

        Order newOrder= new Order();

        if (order.isPresent()) {
            if (isSameRequest(order.get(), request)) {
                return toOrderResponse(order.get());
            }

            throw new IdempotencyConflictException(
                    OrderConstants.IDEMPOTENCY_CONFLICT
            );
        }

            Long customerId = request.getCustomerId();
            ShippingAddressRequest address= request.getAddress();
            ShippingAddress shippingAddress = new ShippingAddress();
            shippingAddress.setCity(address.getCity());
            shippingAddress.setPostalCode(address.getPostalCode());
            newOrder.setCustomerId(customerId);
            newOrder.setIdempotencyKey(idempotencyKey);
            newOrder.setStatus(OrderStatus.PENDING);
            newOrder.setShippingAddress(shippingAddress);

        List<Long>offerIds=request.getItems().stream().map(OrderItemRequest :: getOfferId).toList();

        Set<Long> requestedOfferIds = new HashSet<>(offerIds);

        BatchProductOfferRequest productRequest= new BatchProductOfferRequest();

        productRequest.setOfferIds(offerIds);

        BatchProductOfferResponse productOfferResponse= productServiceClient.getBatchProductOffers(productRequest);

        if (productOfferResponse == null || productOfferResponse.getOffers() == null){
            throw new InvalidProductServiceResponseException(
                   OrderConstants.INVALID_RESPONSE
            );
        }
        if(productOfferResponse.getOffers().contains(null)){
            throw new InvalidProductServiceResponseException(
                    OrderConstants.INVALID_RESPONSE
            );
        }
        Set<Long> returnedOfferIds = productOfferResponse.getOffers().stream().map(ProductOfferResponse::getOfferId).collect(Collectors.toSet());

        if(returnedOfferIds.contains(null)){
            throw new InvalidProductServiceResponseException(
                    OrderConstants.INVALID_RESPONSE
            );
        }



        if(productOfferResponse.getOffers().size()!= returnedOfferIds.size()){
            throw new InvalidProductServiceResponseException(
                    OrderConstants.DUPLICATE_RESPONSE_OFFER_IDS
            );
        }

        if (!returnedOfferIds.containsAll(requestedOfferIds)
                || !requestedOfferIds.containsAll(returnedOfferIds)) {
            throw new InvalidProductServiceResponseException(
                    OrderConstants.INVALID_RESPONSE
            );
        }

        validateProductOffers(productOfferResponse.getOffers());
        buildOrderItems(newOrder,request,productOfferResponse.getOffers());
        Order savedOrder =orderRepository.save(newOrder);
        return toOrderResponse(savedOrder);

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
    private void validateUniqueOfferIds(CheckoutRequest request){
        Set<Long> offerIds=new HashSet<>();
        for(OrderItemRequest item: request.getItems()){
            offerIds.add(item.getOfferId());
        }
        if(offerIds.size()!=request.getItems().size()){
            throw  new DuplicateCheckoutOfferException(
                    OrderConstants.DUPLICATE_OFFER_IDS
            );
        }

    }
    private void buildOrderItems(  Order order, CheckoutRequest request, List<ProductOfferResponse> offers ) {

        Map<Long,OrderItemRequest> itemRequestMap= request
                                                    .getItems()
                                                    .stream()
                                                    .collect(Collectors.toMap(
                                                            OrderItemRequest::getOfferId,
                                                            item -> item));
        BigDecimal totalAmount= BigDecimal.ZERO;
        for(ProductOfferResponse offerResponse:offers){
            OrderItemRequest itemRequest = itemRequestMap.get(offerResponse.getOfferId());
            OrderItem orderItem= new OrderItem();
            orderItem.setOfferId(offerResponse.getOfferId());
            orderItem.setProductId(offerResponse.getProductId());
            orderItem.setProductName(offerResponse.getProductName());
            orderItem.setUnitPriceAtPurchase(offerResponse.getPrice());
            orderItem.setVendorId(offerResponse.getVendorId());
            orderItem.setQuantity(itemRequest.getQuantity());
            BigDecimal  quanity=BigDecimal.valueOf( itemRequest.getQuantity());
            BigDecimal price=offerResponse.getPrice();
            BigDecimal itemTotal=(quanity).multiply(price);
            orderItem.setItemTotal(itemTotal);
            order.addItem(orderItem);
            totalAmount = (totalAmount).add(itemTotal);
        }
        order.onCreate();
        order.setTotalAmount(totalAmount);

    }
    private void validateProductOffers(List<ProductOfferResponse> offers) {

        for (ProductOfferResponse offerResponse : offers) {

            if (offerResponse.getOfferId() == null
                    || offerResponse.getProductId() == null
                    || offerResponse.getProductName() == null
                    || offerResponse.getProductName().isBlank()
                    || offerResponse.getVendorId() == null
                    || offerResponse.getPrice() == null
                    || offerResponse.getPrice().compareTo(BigDecimal.ZERO) <= 0
                    || offerResponse.getStatus() != OfferStatus.ACTIVE) {

                throw new InvalidProductServiceResponseException(
                        OrderConstants.INVALID_RESPONSE
                );
            }
        }
    }
}
