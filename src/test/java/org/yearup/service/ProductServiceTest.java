package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;
import org.yearup.models.Product;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

// use the small practice database and fill it before each test
@DataJpaTest
@Import(ProductService.class)
@Sql(scripts = "classpath:test-insert-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class ProductServiceTest
{
    @Autowired
    private ProductService productService;

    // no filters should give back every product
    @Test
    public void search_withNoFilters_shouldReturn_allProducts()
    {
        List<Product> actual = productService.search(null, null, null, null);

        assertEquals(12, actual.size(), "Because there are 12 products in the test database.");
    }

    // category 1 has 3 products, and only 1 of them is featured
    @Test
    public void search_byCategory_shouldInclude_productsThatAreNotFeatured()
    {
        List<Product> actual = productService.search(1, null, null, null);

        assertEquals(3, actual.size(), "Because category 1 has 3 products.");
    }

    // only products from 50 to 80 dollars
    @Test
    public void search_byPriceRange_shouldReturn_onlyProductsInRange()
    {
        List<Product> actual = productService.search(null, new BigDecimal("50"), new BigDecimal("80"), null);

        assertEquals(5, actual.size(), "Because 5 products cost between 50 and 80.");
    }
}