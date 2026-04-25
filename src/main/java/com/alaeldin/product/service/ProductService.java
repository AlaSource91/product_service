package com.alaeldin.product.service;

import com.alaeldin.product.dto.ProductDto;
import com.alaeldin.product.entity.Product;
import com.alaeldin.product.exception.ResourceNotFoundException;
import com.alaeldin.product.mapper.ProductMapper;
import com.alaeldin.product.repository.ProductRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.cache.CacheManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ProductService
{
    private final ProductRepository productRepository;
    private final CacheManager cacheManager;

    ProductService(ProductRepository productRepository, CacheManager cacheManager)
    {
        this.productRepository = productRepository;
        this.cacheManager = cacheManager;
    }


    /**
     * @param productDto productDto
     * @return ProductDto productDto
     */
    @Transactional
    @CacheEvict(value = "products" , allEntries = true)
    public ProductDto createProduct(ProductDto productDto)
    {
         Product product = ProductMapper.toProduct(productDto);
         Product saveProduct =   productRepository.save(product);

        return ProductMapper.toDto(saveProduct);

    }


    /**
     *  get Product By Id
     * @param id Long
     * @return product Dto
     */

    @Cacheable(cacheNames = "products", key ="#id")
    public ProductDto getProductById(Long id)
    {
        Product product = productRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Product with id " + id + " not found"));

        return ProductMapper.toDto(product);
    }

    /**
     *  function getAllList
     * @param pageable pageable
     * @return products
     */
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "products", key = "#pageable.pageNumber + '_'+#pageable.pageSize+'_'+#pageable.sort")
    public Page<ProductDto> getAllProducts(Pageable pageable)
    {
        Page<Product> products =   productRepository.findAll(pageable);

        return products.map(ProductMapper::toDto);
    }

    /**
     *
     * @param name String
     * @return productDto  ProductDto
     */
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "products", key = "#name+'_'+#pageable.pageNumber+'_'+#pageable.pageSize+'_'+#pageable.sort")
    public Page<ProductDto> searchByName(String name ,  Pageable pageable)
    {
          String nameContaining = (name == null) ? "" :name.trim();

         Page <Product> products = productRepository.findByNameContaining(nameContaining,pageable);

          return products.map(ProductMapper::toDto);
    }

    /**
     *
     * @param productDto ProductDto
     * @return productDto
     */
    @Transactional
    @CacheEvict(value = "products",  allEntries = true)
    public ProductDto updateProduct(ProductDto productDto)
    {
         //get Product findBy Id

        Product existProduct = productRepository.findById(productDto.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Product with id " + productDto.getId() + " not found"));
         // update product Data
        existProduct.setName(productDto.getName());
        existProduct.setPrice(productDto.getPrice());
        existProduct.setStock(productDto.getStock());

        Product saveProduct = productRepository.save(existProduct);

         return ProductMapper.toDto(saveProduct);
    }


    @Transactional
    @CacheEvict(value = "products",  allEntries = true)
    public void  deleteProduct(Long id)
    {
     Product product = productRepository.findById(id)
             .orElseThrow(() -> new ResourceNotFoundException("Product with id " + id + " not found"));
        productRepository.delete(product);
    }

   @Caching()
    public void evictAll()
    {
    }

}
