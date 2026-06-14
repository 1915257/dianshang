package com.md.basePlatform.service;

import com.md.basePlatform.dto.ProductDTO;
import com.md.basePlatform.domain.Product;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;

public interface ProductService {

    Product addProduct(ProductDTO productDTO);

    Product updateProduct(Long id, ProductDTO productDTO);

    void deleteProduct(Long id);

    Product getProductById(Long id);

    Page<Product> getAllProducts(int pageNum, int pageSize);

    Page<Product> searchProducts(String keyword, int pageNum, int pageSize);

    Page<Product> getProductsByCategory(String category, int pageNum, int pageSize);

    Page<Product> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, int pageNum, int pageSize);
}