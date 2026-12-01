package com.popdrop.trade.controller;

import com.popdrop.framework.common.result.Result;
import com.popdrop.trade.dto.req.ProductPageQueryReqDTO;
import com.popdrop.trade.dto.resp.PageRespDTO;
import com.popdrop.trade.dto.resp.ProductDetailRespDTO;
import com.popdrop.trade.dto.resp.ProductRespDTO;
import com.popdrop.trade.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商品控制层
 */
@Tag(name = "商品")
@RestController
@RequestMapping("/product")
@RequiredArgsConstructor
@Validated
public class ProductController {

    private final ProductService productService;

    /**
     * 商品分页查询
     *
     * @param requestParam 查询参数
     * @return 商品分页数据
     */
    @Operation(summary = "商品分页")
    @GetMapping("/page")
    public Result<PageRespDTO<ProductRespDTO>> page(@Valid ProductPageQueryReqDTO requestParam) {
        return Result.success(productService.pageQuery(requestParam));
    }

    /**
     * 商品详情查询
     *
     * @param id 商品 ID
     * @return 商品详情，包含 SKU 明细
     */
    @Operation(summary = "商品详情")
    @GetMapping("/{id}")
    public Result<ProductDetailRespDTO> detail(@PathVariable Long id) {
        return Result.success(productService.findProductById(id));
    }
}
