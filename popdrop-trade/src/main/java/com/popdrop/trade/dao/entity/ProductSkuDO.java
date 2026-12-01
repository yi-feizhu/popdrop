package com.popdrop.trade.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品 SKU 数据库持久层实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("t_product_sku")
public class ProductSkuDO {

    /**
     * SKU ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 所属商品 ID
     */
    private Long productId;

    /**
     * SKU 编码，全局唯一
     */
    private String skuCode;

    /**
     * 规格描述
     */
    private String spec;

    /**
     * 售价
     */
    private BigDecimal price;

    /**
     * 划线价
     */
    private BigDecimal originalPrice;

    /**
     * 库存数量
     */
    private Integer stock;

    /**
     * SKU 图片，数据库列名为 image
     */
    private String image;

    /**
     * 状态：1 启用、0 停用
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
