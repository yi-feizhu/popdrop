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
 * 商品数据库持久层实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("t_product")
public class ProductDO {

    /**
     * 商品 ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 所属品牌 ID
     */
    private Long brandId;

    /**
     * 商品名称
     */
    private String name;

    /**
     * 副标题，一般为系列名
     */
    private String subtitle;

    /**
     * 分类：盲盒、手办、毛绒等
     */
    private String category;

    /**
     * 封面图，数据库列名为 main_image
     */
    private String mainImage;

    /**
     * 轮播图 JSON 数组，数据库保留原始 JSON 字符串
     */
    private String images;

    /**
     * 商品描述
     */
    private String description;

    /**
     * 状态：1 上架、0 下架
     */
    private Integer status;

    /**
     * 创建时间，用于 new 排序
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
