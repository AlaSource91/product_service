package com.alaeldin.product.dto;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;
import java.math.BigInteger;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class ProductDto
{
    private long  id;
    @NotBlank(message = "this name is Not Empty")
    private String name;
    @Positive(message = "Price must be greater than 0")
    private BigDecimal price;
    @Min(value = 0, message = "Stock cannot be negative")
    private Integer stock;
}
