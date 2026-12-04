package com.wunamor.orderservice.controller;


import com.wunamor.productapi.api.ProductApi;
import com.wunamor.productapi.domain.ProductDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/feign")
public class FeignController {

    @Autowired
    private ProductApi productApi;

    @RequestMapping("/single")
    public String single(Integer id) {
        return productApi.single(id);
    }

    @RequestMapping("/mul")
    public String mul(@RequestParam("id") Integer id, @RequestParam("name") String name) {
        return productApi.mul(id, name);
    }

    @RequestMapping("/object")
    public String object(@SpringQueryMap ProductDTO productDetail) {
        return productApi.object(productDetail);
    }

    @RequestMapping("/json")
    public String json(@RequestBody ProductDTO productDetail) {
        return productApi.json(productDetail);
    }
}
