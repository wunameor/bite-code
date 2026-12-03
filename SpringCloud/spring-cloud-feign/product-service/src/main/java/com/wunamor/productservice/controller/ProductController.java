package com.wunamor.productservice.controller;

import com.wunamor.common.api.ProductInterface;
import com.wunamor.common.domain.ProductDTO;
import com.wunamor.productservice.domain.ProductDetail;
import com.wunamor.productservice.service.ProductDetailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/product")
public class ProductController implements ProductInterface  {

    private final ProductDetailService productDetailService;

    public ProductController(ProductDetailService productDetailService) {
        this.productDetailService = productDetailService;
    }

    @GetMapping("/{productId}")
    public ProductDTO getProductById(@PathVariable Integer productId) {
        log.info("获取产品信息：productId {}", productId);

        ProductDTO productDTO = new ProductDTO();
        BeanUtils.copyProperties(productDetailService.getById(productId), productDTO);
        return productDTO;
    }

    @RequestMapping("/single")
    public String single(Integer id) {
        return "product-service: single: id = " + id;
    }

    @RequestMapping("/mul")
    public String mul(Integer id, String name) {
        return "product-service: mul: id = " + id + ", name = " + name;
    }

    @RequestMapping("/object")
    public String object(ProductDTO productDetail) {
        return "product-service: object: " + productDetail.toString();
    }

    @RequestMapping("/json")
    public String json(@RequestBody ProductDTO productDetail) {
        return "product-service: json: " + productDetail.toString();
    }
}
