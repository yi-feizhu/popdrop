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
 * 品牌数据库持久层实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("t_brand")
public class BrandDO {

    /**
     * 品牌 ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 品牌名称，全局唯一
     */
    private String brandName;

    /**
     * 品牌 Logo 地址
     */
    private String logoUrl;

    /**
     * 品牌简介
     */
    private String description;

    /**
     * 状态：1 启用、0 停用
     */
    private Integer status;

    /**
     * 创建时间，由数据库默认值维护
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间，由数据库 ON UPDATE 维护
     */
    private LocalDateTime updatedAt;
}
