package com.alaeldin.product.service;

import com.alaeldin.product.dto.ProductDto;
import com.alaeldin.product.entity.Product;
import com.alaeldin.product.exception.ResourceNotFoundException;
import com.alaeldin.product.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.CacheManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CacheManager cacheManager;

    @InjectMocks
    private ProductService productService;

    private ProductDto sampleDto;

    @BeforeEach
    void setUp() {
        sampleDto = ProductDto.builder()
                .name("Test Product")
                .price(new BigDecimal("9.99"))
                .stock(5)
                .build();
    }

    @Test
    void createProduct_savesAndReturnsDto() {
        Product saved = Product.builder()
                .id(1L)
                .name(sampleDto.getName())
                .price(sampleDto.getPrice())
                .stock(sampleDto.getStock())
                .build();

        when(productRepository.save(any(Product.class))).thenReturn(saved);

        ProductDto result = productService.createProduct(sampleDto);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo(sampleDto.getName());
        assertThat(result.getPrice()).isEqualByComparingTo(sampleDto.getPrice());
        assertThat(result.getStock()).isEqualTo(sampleDto.getStock());

        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void getProductById_whenFound_returnsDto() {
        Product product = Product.builder()
                .id(2L)
                .name("Found")
                .price(new BigDecimal("1.00"))
                .stock(10)
                .build();

        when(productRepository.findById(2L)).thenReturn(Optional.of(product));

        ProductDto dto = productService.getProductById(2L);

        assertThat(dto.getName()).isEqualTo("Found");
        assertThat(dto.getPrice()).isEqualByComparingTo(new BigDecimal("1.00"));
    }

    @Test
    void getProductById_whenNotFound_throws() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.getProductById(99L));
    }

    @Test
    void getAllProducts_returnsPagedDtos() {
        Product p1 = Product.builder().id(1L).name("A").price(new BigDecimal("1.0")).stock(1).build();
        Product p2 = Product.builder().id(2L).name("B").price(new BigDecimal("2.0")).stock(2).build();

        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> page = new PageImpl<>(List.of(p1, p2), pageable, 2);

        when(productRepository.findAll(pageable)).thenReturn(page);

        Page<ProductDto> result = productService.getAllProducts(pageable);

        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getContent()).extracting(ProductDto::getName).containsExactly("A", "B");
    }

    @Test
    void deleteProduct_whenNotFound_throws() {
        when(productRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.deleteProduct(10L));
    }

}

