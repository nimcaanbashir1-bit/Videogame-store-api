package org.yearup.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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

    //==== Add a product: new row the first time, otherwise quantity + 1
    public ShoppingCart addProduct(int userId, int productId)
    {
        CartItem row = shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        if (row == null)
        {
            row = new CartItem();
            row.setUserId(userId);
            row.setProductId(productId);
            row.setQuantity(1);
        }
        else
        {
            row.setQuantity(row.getQuantity() + 1);
        }

        shoppingCartRepository.save(row);
        return getByUserId(userId);
    }

    //==== Change the quantity, only if the product is already in the cart
    public ShoppingCart updateQuantity(int userId, int productId, int quantity)
    {
        CartItem row = shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        if (row != null)
        {
            row.setQuantity(quantity);
            shoppingCartRepository.save(row);
        }

        return getByUserId(userId);
    }

    //==== Empty the cart
    @Transactional
    public ShoppingCart clearCart(int userId)
    {
        shoppingCartRepository.deleteByUserId(userId);
        return new ShoppingCart();
    }
}
