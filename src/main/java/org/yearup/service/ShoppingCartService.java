package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.CartItem;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;

@Service
public class ShoppingCartService
{
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;

    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository, ProductService productService)
    {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
    }

    //==== Get the cart: turn each saved row into a full item with its product
    public ShoppingCart getByUserId(int userId)
    {
        ShoppingCart cart = new ShoppingCart();

        for (CartItem row : shoppingCartRepository.findByUserId(userId))
        {
            ShoppingCartItem item = new ShoppingCartItem();
            item.setProduct(productService.getById(row.getProductId()));
            item.setQuantity(row.getQuantity());
            cart.add(item);
        }

        return cart;
    }

    // add additional methods here
}
