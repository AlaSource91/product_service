package com.alaeldin.product.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.math.BigInteger;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@Table(
        indexes = {
                @Index(name = "idx_product_name", columnList = "name"),
                @Index(name = "idx_product_price", columnList = "price"),
                @Index(name = "idx_product_price", columnList = "stock")
        }
)
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long  id;
    @Column(unique = true, nullable = false)
    @NotBlank(message = "Name is Required")
    private String name;
    @Column(nullable = false)
    @NotNull(message = "Price is Required")
    @DecimalMin(value="0.0", inclusive=false ,message = "Price Must be greater than 0")
    private BigDecimal price;
    @Column(nullable = false)
    @Min(value = 0 , message = "Stock cannot be Negative")
    private Integer stock;

}
