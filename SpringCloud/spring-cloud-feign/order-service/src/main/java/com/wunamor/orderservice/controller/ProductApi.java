package com.wunamor.orderservice.controller;


import com.wunamor.orderservice.domain.ProductDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.*;

@FeignClient(path = "/product", value = "product-service")
public interface ProductApi {

    @GetMapping("/{productId}")
    public ProductDTO getProductById(@PathVariable("productId") Integer productId);

    @RequestMapping("/single")
    public String single(@RequestParam("id") Integer id);

    @RequestMapping("/mul")
    public String mul(@RequestParam("id") Integer id, @RequestParam("name") String name);

    @RequestMapping("/object")
    public String object(@SpringQueryMap ProductDTO productDetail);

    @RequestMapping("/json")
    public String json(@RequestBody ProductDTO productDetail);
}
