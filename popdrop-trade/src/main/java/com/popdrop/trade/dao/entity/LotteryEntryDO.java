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
 * 抽签报名数据库持久层实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("t_lottery_entry")
public class LotteryEntryDO {

    /**
     * 报名 ID，数据库自增主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 场次 ID
     */
    private Long eventId;

    /**
     * 报名用户 ID
     */
    private Long userId;

    /**
     * 报名状态：0 已报名、1 已中签、2 未中签、3 已购买、4 已放弃
     */
    private Integer status;

    /**
     * 报名时间
     */
    private LocalDateTime entryTime;

    /**
     * 中签时间
     */
    private LocalDateTime winTime;

    /**
     * 中签后支付截止时间
     */
    private LocalDateTime payDeadline;

    /**
     * 中签后关联订单号
     */
    private String orderNo;

    /**
     * 可复现随机种子，用于抽签摇号
     */
    private Long seed;

    /**
     * 创建时间，由数据库默认值维护
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间，由数据库 ON UPDATE 维护
     */
    private LocalDateTime updatedAt;
}
