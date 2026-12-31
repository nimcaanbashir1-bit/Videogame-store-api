# Video Game Store API

A Spring Boot REST API for an online video game store. Shoppers can browse and filter games, log in, build a cart, edit their profile and check out. Admins can manage the store's categories and products.

I took on the role of a backend developer joining an existing project. The starter code came with a working website, a MySQL database, login and product endpoints. I built the missing features and fixed two bugs in the existing code.

## What I worked on

| Feature | What it does |
|---|---|
| Categories | List, view, add, update and delete categories. Only admins can make changes. |
| Search bug | Search was hiding every product that wasn't featured. Fixed, with unit tests. |
| Stock bug | Editing a product said it worked, but the new stock was never saved. Fixed. |
| Shopping cart | Saved in the database, so it is still there after logging out and back in. |
| User profile | Users can view and update their own profile, and nobody else's. |
| Checkout | Turns the cart into an order, saves each item, then empties the cart. |

I also added a **Checkout** button to the website, because the starter site didn't have one.

## Screenshots

### Home page
![Home page with products and filters](screenshots/home.png)

### Shopping cart
![Shopping cart with the checkout button](screenshots/cart.png)

### Order placed
![Order confirmation message](screenshots/order-placed.png)

### Profile
![User profile page](screenshots/profile.png)

### API tests in Insomnia
![Passing Insomnia tests](screenshots/insomnia.png)

## Built with

- Java 17 and Spring Boot 4
- Spring Data JPA and MySQL
- Spring Security with JWT tokens
- JUnit, with an H2 test database
- Insomnia for testing the endpoints

## How it's organized

```
Website or Insomnia  ->  Controller  ->  Service  ->  Repository  ->  MySQL
```

- **Controllers** receive the web request and send back the response
- **Services** hold the logic
- **Repositories** talk to the database

## Endpoints

| Method | URL | Who can use it |
|---|---|---|
| POST | `/register`, `/login` | Everyone |
| GET | `/categories`, `/categories/{id}`, `/categories/{id}/products` | Everyone |
| POST, PUT, DELETE | `/categories`, `/categories/{id}` | Admins |
| GET | `/products`, `/products/{id}` | Everyone |
| POST, PUT, DELETE | `/products`, `/products/{id}` | Admins |
| GET, DELETE | `/cart` | Logged-in users |
| POST, PUT | `/cart/products/{productId}` | Logged-in users |
| GET, PUT | `/profile` | Logged-in users |
| POST | `/orders` | Logged-in users |

Product search accepts `cat`, `minPrice`, `maxPrice` and `subCategory`. For example: `/products?cat=1&maxPrice=50`

## An interesting piece of code

This is the checkout method in `OrderService`. It brings the cart, the profile and the orders together.

```java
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
```

**Why it's interesting**

- `@Transactional` makes everything save together or not at all. If something fails halfway, there is no half-finished order and the customer keeps their cart.
- The price is copied into the order. If a game's price changes next month, the old order still shows what the customer paid.

## Run it yourself

1. Run `database/create_database_videogamestore.sql` in MySQL Workbench.
2. Open the project in IntelliJ.
3. Add these environment variables to the run configuration:
   ```
   DB_NAME=videogamestore;DB_PASSWORD=your_mysql_password
   ```
4. Run `ECommerceApplication`. The API starts at `http://localhost:8080`.

The database comes with sample accounts for testing: `user` and `admin`, both with the password `password`.

## Future versions

In order of priority:

1. Order history, so users can see past purchases
2. Lower the stock when an order is placed, and block orders for sold-out games
3. Change quantities and remove single items on the cart page
4. Real payments
5. Product reviews and ratings
