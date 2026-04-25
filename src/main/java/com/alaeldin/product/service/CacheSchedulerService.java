package com.alaeldin.product.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;

@Slf4j
public class CacheSchedulerService {

    private final ProductService productService;

    public CacheSchedulerService(ProductService productService) {
        this.productService = productService;
    }
   @Scheduled(fixedDelayString = "${catalog.cache.evict-ms}")
    public void evictCache() {
        log.info("Evicting cache");
        productService.evictAll();
       log.info("Evicted all cache");
   }
}
