package com.alaeldin.product.controller;

import com.alaeldin.product.dto.ProductDto;
import com.alaeldin.product.entity.Product;
import com.alaeldin.product.exception.ResourceNotFoundException;
import com.alaeldin.product.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/product")
public class ProductController {

    private ProductService productService;

    ProductController(ProductService productService) {
        this.productService = productService;
    }


    /**
     *
     * @param productDto ProductDto
     * @return ResponseEntity
     */
    @PostMapping
    public ResponseEntity<ProductDto> createProduct(@Valid @RequestBody ProductDto productDto)
    {

         ProductDto product = productService.createProduct(productDto);

         return ResponseEntity.status(HttpStatus.CREATED).body(product);
    }

    /**
     *
     * @param page page
     * @param size size
     * @return ResponseEntity
     */
    @GetMapping
    public ResponseEntity<Page<ProductDto>> getProducts(@RequestParam( defaultValue = "0", required = false) Integer page, @RequestParam( defaultValue = "10", required = false) Integer size) {

        if (page < 0 || size <= 0) {
            throw new IllegalArgumentException("page must be >= 0 and size must be > 0");
        }

        Pageable pageable = PageRequest.of(page, size);

        Page<ProductDto> products = productService.getAllProducts(pageable);

        return ResponseEntity.status(HttpStatus.OK).body(products);
    }

    /**
     *
      * @param id Long
     * @return ResponseEntity
     */
   @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProduct(@PathVariable Long id)
    {
        ProductDto product = productService.getProductById(id);

        return ResponseEntity.ok(product);
    }

    /**
     *
     * @param id Long
     * @return ResponseEntity
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id)
    {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    /**
     *
     * @param id Long
     * @param productDto ProductDto
     * @return ResponseEntity<ProductDto>
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductDto productDto)
    {
          productDto.setId(id);
          ProductDto result =   productService.updateProduct(productDto);

          return ResponseEntity.ok(result);
    }
}
