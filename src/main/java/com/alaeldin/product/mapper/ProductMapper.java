package com.alaeldin.product.mapper;

import com.alaeldin.product.dto.ProductDto;
import com.alaeldin.product.entity.Product;

public class ProductMapper
{
    //convert dto To Product Entity
    public static Product toProduct(ProductDto productDto)
    {
           Product product = new Product();
           product.setName(productDto.getName());
           product.setPrice(productDto.getPrice());
           product.setStock(productDto.getStock());

          return product;
    }

    //Convert Entity  to Dto
    public static ProductDto toDto(Product product)
    {
         ProductDto productDto = new ProductDto();
         productDto.setName(product.getName());
         productDto.setPrice(product.getPrice());
         productDto.setStock(product.getStock());

         return productDto;
    }



}
