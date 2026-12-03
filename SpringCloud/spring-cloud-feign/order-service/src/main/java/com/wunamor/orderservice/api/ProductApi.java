package com.wunamor.orderservice.api;

import com.wunamor.common.api.ProductInterface;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(path = "/product", value = "product-service")
public interface ProductApi extends ProductInterface {
}
