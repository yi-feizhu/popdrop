package com.popdrop.trade.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 商品分页查询接口请求参数实体
 */
@Data
@Schema(description = "商品分页查询参数")
public class ProductPageQueryReqDTO {

    /**
     * 搜索关键字，模糊匹配商品名称或副标题
     */
    @Schema(description = "搜索关键字，模糊匹配商品名称或副标题", example = "奶油熊")
    private String keyword;

    /**
     * 品牌 ID，精确匹配
     */
    @Schema(description = "品牌 ID", example = "3001")
    private Long brandId;

    /**
     * 分类，精确匹配
     */
    @Schema(description = "分类", example = "手办")
    private String category;

    /**
     * 排序方式：new 最新、hot 热门、price_asc 价格升序、price_desc 价格降序
     */
    @Schema(description = "排序方式：new/hot/price_asc/price_desc", example = "new")
    private String sort;

    /**
     * 页码，从 1 开始
     */
    @Min(value = 1, message = "页码不能小于 1")
    @Schema(description = "页码，从 1 开始", example = "1")
    private Long current = 1L;

    /**
     * 每页条数，最大 50
     */
    @Min(value = 1, message = "每页条数不能小于 1")
    @Max(value = 50, message = "每页条数不能超过 50")
    @Schema(description = "每页条数，最大 50", example = "10")
    private Long size = 10L;
}
