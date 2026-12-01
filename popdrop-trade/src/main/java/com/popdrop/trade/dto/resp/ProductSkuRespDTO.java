package com.popdrop.trade.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

/**
 * 商品 SKU 返回参数实体
 */
@Data
@Builder
@Schema(description = "商品 SKU 返回实体")
public class ProductSkuRespDTO {

    /**
     * SKU ID
     */
    @Schema(description = "SKU ID", example = "5001")
    private Long skuId;

    /**
     * 规格描述
     */
    @Schema(description = "规格描述", example = "黄帽兜 / 标准 21cm")
    private String spec;

    /**
     * 售价，保留两位小数
     */
    @Schema(description = "售价，保留两位小数", example = "399.00")
    private String price;

    /**
     * 划线价，保留两位小数
     */
    @Schema(description = "划线价，保留两位小数", example = "499.00")
    private String originalPrice;

    /**
     * 库存数量
     */
    @Schema(description = "库存数量", example = "300")
    private Integer stock;

    /**
     * SKU 图片相对路径
     */
    @Schema(description = "SKU 图片相对路径", example = "/images/product-01.jpg")
    private String imageUrl;
}
