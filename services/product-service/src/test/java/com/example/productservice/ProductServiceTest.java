package com.example.productservice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product testProduct;

    @BeforeEach
    void setUp() {
        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setName("Laptop");
        testProduct.setDescription("High performance laptop");
        testProduct.setPrice(new BigDecimal("999.99"));
        testProduct.setStock(50);
        testProduct.setCategory("Electronics");
    }

    @Test
    void testGetAllProducts() {
        when(productRepository.findAll()).thenReturn(Arrays.asList(testProduct));
        List<Product> products = productService.getAllProducts();
        assertEquals(1, products.size());
        assertEquals("Laptop", products.get(0).getName());
    }

    @Test
    void testGetProductById() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        Product product = productService.getProductById(1L);
        assertNotNull(product);
        assertEquals(new BigDecimal("999.99"), product.getPrice());
    }

    @Test
    void testCreateProduct() {
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);
        Product created = productService.createProduct(testProduct);
        assertNotNull(created);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void testUpdateStock_sufficient() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any())).thenReturn(testProduct);
        Product updated = productService.updateStock(1L, -10);
        verify(productRepository).save(any());
    }

    @Test
    void testUpdateStock_insufficient() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        assertThrows(RuntimeException.class, () -> productService.updateStock(1L, -100));
    }
}
