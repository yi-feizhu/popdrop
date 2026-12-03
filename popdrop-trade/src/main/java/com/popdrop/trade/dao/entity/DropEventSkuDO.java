package com.popdrop.trade.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 场次 SKU 库存数据库持久层实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("t_drop_event_sku")
public class DropEventSkuDO {

    /**
     * 主键 ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 场次 ID
     */
    private Long eventId;

    /**
     * 商品 SKU ID
     */
    private Long skuId;

    /**
     * 场次总库存
     */
    private Integer totalStock;

    /**
     * 场次可售库存
     */
    private Integer availableStock;

    /**
     * 场次已售库存
     */
    private Integer soldStock;

    /**
     * 每人限购数量
     */
    private Integer limitPerUser;

    /**
     * 创建时间，由数据库默认值维护
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间，由数据库 ON UPDATE 维护
     */
    private LocalDateTime updatedAt;
}
