package com.retailx.orderservice.service;

import com.retailx.common.enums.OrderStatus;
import com.retailx.orderservice.constants.OrderConstants;
import com.retailx.orderservice.entity.Order;
import com.retailx.orderservice.exception.OrderNotFoundException;
import com.retailx.orderservice.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderTransactionService {
    private  final OrderRepository orderRepository;
    public OrderTransactionService(OrderRepository orderRepository){
        this.orderRepository=orderRepository;
    }

    @Transactional
    public Order createPendingOrder(Order order){
        return orderRepository.save(order);

    }

    public Order updateOrderStatus(Long orderId , OrderStatus status){
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(
                        OrderConstants.ORDER_NOT_FOUND
                ));

        order.setStatus(status);

        return orderRepository.save(order);
    }
}
