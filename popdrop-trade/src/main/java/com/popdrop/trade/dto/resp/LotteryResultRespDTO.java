package com.popdrop.trade.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 抽签结果返回实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "抽签结果返回实体")
public class LotteryResultRespDTO {

    /**
     * 当前用户是否已报名
     */
    @Schema(description = "当前用户是否已报名", example = "true")
    private Boolean entered;

    /**
     * 报名状态：0 已报名、1 已中签、2 未中签、3 已购买、4 已放弃
     */
    @Schema(description = "报名状态：0-4，未报名为空", example = "0")
    private Integer status;

    /**
     * 中签时间
     */
    @Schema(description = "中签时间")
    private String winTime;

    /**
     * 中签支付截止时间
     */
    @Schema(description = "中签支付截止时间")
    private String payDeadline;

    /**
     * 中签后关联订单号
     */
    @Schema(description = "中签后关联订单号")
    private String orderNo;
}
