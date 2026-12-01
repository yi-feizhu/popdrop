package com.popdrop.trade.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 商品详情返回参数实体
 */
@Data
@Schema(description = "商品详情返回实体")
public class ProductDetailRespDTO {

    /**
     * 商品 ID
     */
    @Schema(description = "商品 ID", example = "2001")
    private Long id;

    /**
     * 品牌 ID
     */
    @Schema(description = "品牌 ID", example = "3001")
    private Long brandId;

    /**
     * 品牌名称
     */
    @Schema(description = "品牌名称", example = "POPLAB")
    private String brandName;

    /**
     * 商品名称
     */
    @Schema(description = "商品名称", example = "奶油熊 · 黄帽兜限定款")
    private String name;

    /**
     * 副标题，一般为系列名
     */
    @Schema(description = "副标题", example = "星屿漫游系列")
    private String subtitle;

    /**
     * 封面图相对路径
     */
    @Schema(description = "封面图相对路径", example = "/images/product-01.jpg")
    private String coverUrl;

    /**
     * 轮播图相对路径，最多 3 张
     */
    @Schema(description = "轮播图相对路径，最多 3 张")
    private List<String> images;

    /**
     * 商品描述
     */
    @Schema(description = "商品描述")
    private String description;

    /**
     * 分类
     */
    @Schema(description = "分类", example = "手办")
    private String category;

    /**
     * 状态：1 上架、0 下架
     */
    @Schema(description = "状态：1 上架、0 下架", example = "1")
    private Integer status;

    /**
     * SKU 明细列表
     */
    @Schema(description = "SKU 明细列表")
    private List<ProductSkuRespDTO> skus;
}
