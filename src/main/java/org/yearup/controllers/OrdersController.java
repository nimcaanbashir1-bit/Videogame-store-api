package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Order;
import org.yearup.service.OrderService;
import org.yearup.service.UserService;

import java.security.Principal;

// only logged in users can check out
@RestController
@RequestMapping("orders")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class OrdersController
{
    private final OrderService orderService;
    private final UserService userService;

    public OrdersController(OrderService orderService, UserService userService)
    {
        this.orderService = orderService;
        this.userService = userService;
    }

    //==== POST /orders
    @PostMapping("")
    public ResponseEntity<Order> checkout(Principal principal)
    {
        int userId = userService.getIdByUsername(principal.getName());
        Order order = orderService.checkout(userId);

        // nothing to order, so send back a 400
        if (order == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Your cart is empty or your profile is missing.");

        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }
}