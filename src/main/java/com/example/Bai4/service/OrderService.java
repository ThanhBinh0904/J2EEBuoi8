package com.example.Bai4.service;

import com.example.Bai4.model.CartItem;
import com.example.Bai4.model.Order;
import com.example.Bai4.model.OrderDetail;
import com.example.Bai4.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public Order createOrder(List<CartItem> cartItems) {
        Order order = new Order();
        order.setOrderDate(LocalDateTime.now());

        long totalAmount = 0;
        for (CartItem cartItem : cartItems) {
            OrderDetail detail = new OrderDetail();
            detail.setProductId(cartItem.getProductId());
            detail.setProductName(cartItem.getName());
            detail.setPrice(cartItem.getPrice());
            detail.setQuantity(cartItem.getQuantity());
            detail.setSubTotal(cartItem.getTotalPrice());
            order.addOrderDetail(detail);
            totalAmount += cartItem.getTotalPrice();
        }

        order.setTotalAmount(totalAmount);
        return orderRepository.save(order);
    }
}
