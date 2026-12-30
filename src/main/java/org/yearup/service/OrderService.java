package org.yearup.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.yearup.models.*;
import org.yearup.repository.OrderLineItemRepository;
import org.yearup.repository.OrderRepository;

import java.time.LocalDateTime;

@Service
public class OrderService
{
    private final OrderRepository orderRepository;
    private final OrderLineItemRepository orderLineItemRepository;
    private final ShoppingCartService shoppingCartService;
    private final ProfileService profileService;

    public OrderService(OrderRepository orderRepository, OrderLineItemRepository orderLineItemRepository,
                        ShoppingCartService shoppingCartService, ProfileService profileService)
    {
        this.orderRepository = orderRepository;
        this.orderLineItemRepository = orderLineItemRepository;
        this.shoppingCartService = shoppingCartService;
        this.profileService = profileService;
    }

    // @Transactional: everything saves together, or nothing does
    @Transactional
    public Order checkout(int userId)
    {
        //==== 1. Get the cart and the address, stop if either is missing
        ShoppingCart cart = shoppingCartService.getByUserId(userId);
        Profile profile = profileService.getByUserId(userId);

        if (cart.getItems().isEmpty() || profile == null)
            return null;

        //==== 2. Save the order
        Order order = new Order();
        order.setUserId(userId);
        order.setDate(LocalDateTime.now());
        order.setAddress(profile.getAddress());
        order.setCity(profile.getCity());
        order.setState(profile.getState());
        order.setZip(profile.getZip());
        order = orderRepository.save(order);

        //==== 3. Save one line for each product in the cart
        for (ShoppingCartItem cartItem : cart.getItems().values())
        {
            OrderLineItem line = new OrderLineItem();
            line.setOrderId(order.getOrderId());
            line.setProduct(cartItem.getProduct());
            line.setSalesPrice(cartItem.getProduct().getPrice());
            line.setQuantity(cartItem.getQuantity());
            line.setDiscount(cartItem.getDiscountPercent());
            order.getLineItems().add(orderLineItemRepository.save(line));
        }

        //==== 4. Empty the cart
        shoppingCartService.clearCart(userId);

        return order;
    }
}