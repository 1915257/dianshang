package com.md.basePlatform.controller;

import com.md.basePlatform.common.PageInfo;
import com.md.basePlatform.common.Result;
import com.md.basePlatform.dto.ProductDTO;
import com.md.basePlatform.domain.Product;
import com.md.basePlatform.service.ProductService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private static final Logger log = LoggerFactory.getLogger(ProductController.class);
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping("/add")
    public Result<Product> addProduct(@Valid @RequestBody ProductDTO productDTO) {
        log.info("新增商品请求: {}", productDTO.getName());
        Product product = productService.addProduct(productDTO);
        return Result.success(product, "商品添加成功");
    }

    @PutMapping("/update/{id}")
    public Result<Product> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductDTO productDTO) {
        log.info("更新商品请求，商品ID: {}", id);
        Product product = productService.updateProduct(id, productDTO);
        return Result.success(product, "商品更新成功");
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteProduct(@PathVariable Long id) {
        log.info("删除商品请求，商品ID: {}", id);
        productService.deleteProduct(id);
        return Result.success(null, "商品删除成功");
    }

    @GetMapping("/query/{id}")
    public Result<Product> getProductById(@PathVariable Long id) {
        log.info("查询商品请求，商品ID: {}", id);
        Product product = productService.getProductById(id);
        return Result.success(product, "查询成功");
    }

    @GetMapping("/query")
    public Result<List<Product>> getAllProducts(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        log.info("查询商品列表请求，页码: {}, 每页数量: {}", pageNum, pageSize);
        Page<Product> page = productService.getAllProducts(pageNum, pageSize);
        PageInfo<Product> pageInfo = PageInfo.of(page.getContent(), page.getTotalElements(), pageNum, pageSize);
        return Result.successList(page.getContent(), pageInfo, "查询成功");
    }

    @GetMapping("/query/search")
    public Result<List<Product>> searchProducts(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        log.info("搜索商品请求，关键词: {}, 页码: {}, 每页数量: {}", keyword, pageNum, pageSize);
        Page<Product> page = productService.searchProducts(keyword, pageNum, pageSize);
        PageInfo<Product> pageInfo = PageInfo.of(page.getContent(), page.getTotalElements(), pageNum, pageSize);
        return Result.successList(page.getContent(), pageInfo, "查询成功");
    }

    @GetMapping("/query/category")
    public Result<List<Product>> getProductsByCategory(
            @RequestParam String category,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        log.info("按分类查询商品请求，分类: {}, 页码: {}, 每页数量: {}", category, pageNum, pageSize);
        Page<Product> page = productService.getProductsByCategory(category, pageNum, pageSize);
        PageInfo<Product> pageInfo = PageInfo.of(page.getContent(), page.getTotalElements(), pageNum, pageSize);
        return Result.successList(page.getContent(), pageInfo, "查询成功");
    }

    @GetMapping("/query/price-range")
    public Result<List<Product>> getProductsByPriceRange(
            @RequestParam BigDecimal minPrice,
            @RequestParam BigDecimal maxPrice,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        log.info("按价格区间查询商品请求，价格区间: {} - {}, 页码: {}, 每页数量: {}", 
                minPrice, maxPrice, pageNum, pageSize);
        Page<Product> page = productService.getProductsByPriceRange(minPrice, maxPrice, pageNum, pageSize);
        PageInfo<Product> pageInfo = PageInfo.of(page.getContent(), page.getTotalElements(), pageNum, pageSize);
        return Result.successList(page.getContent(), pageInfo, "查询成功");
    }
}