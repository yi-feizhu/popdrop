package com.popdrop.trade.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 场次 SKU 库存返回实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "场次 SKU 库存返回实体")
public class DropEventSkuRespDTO {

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
     * SKU 图片相对路径
     */
    @Schema(description = "SKU 图片相对路径", example = "/images/product-01.jpg")
    private String imageUrl;

    /**
     * 场次总库存
     */
    @Schema(description = "场次总库存", example = "300")
    private Integer totalStock;

    /**
     * 场次可售库存
     */
    @Schema(description = "场次可售库存", example = "300")
    private Integer availableStock;

    /**
     * 场次已售库存
     */
    @Schema(description = "场次已售库存", example = "0")
    private Integer soldStock;

    /**
     * 每人限购数量
     */
    @Schema(description = "每人限购数量", example = "1")
    private Integer limitPerUser;
}
