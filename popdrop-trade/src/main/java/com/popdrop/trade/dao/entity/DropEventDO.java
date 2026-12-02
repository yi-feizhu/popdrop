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
 * 发售场次数据库持久层实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("t_drop_event")
public class DropEventDO {

    /**
     * 场次 ID，数据库自增主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 场次编号，业务唯一
     */
    private String eventNo;

    /**
     * 关联商品 ID
     */
    private Long productId;

    /**
     * 场次标题
     */
    private String title;

    /**
     * 场次封面图相对路径
     */
    private String coverImage;

    /**
     * 发售类型：PRIORITY 优先购、LOTTERY 抽签、FLASH 余量抢购
     */
    private String saleType;

    /**
     * 场次状态：0 待发布、1 预约中、2 报名中、3 开售中、4 已结束、5 已取消
     */
    private Integer status;

    /**
     * 开售时间
     */
    private LocalDateTime saleStart;

    /**
     * 结束时间
     */
    private LocalDateTime saleEnd;

    /**
     * 摇号时间，仅抽签场次有值
     */
    private LocalDateTime drawTime;

    /**
     * 下单未支付关单时长，单位分钟
     */
    private Integer orderExpireMinutes;

    /**
     * 中签后支付截止时长，单位分钟
     */
    private Integer payDeadlineMinutes;

    /**
     * 是否支持用券：1 支持、0 不支持
     */
    private Integer couponSupported;

    /**
     * 场次总库存
     */
    private Integer totalStock;

    /**
     * 排序值，越小越靠前
     */
    private Integer sort;

    /**
     * 创建时间，由数据库默认值维护
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间，由数据库 ON UPDATE 维护
     */
    private LocalDateTime updatedAt;
}
