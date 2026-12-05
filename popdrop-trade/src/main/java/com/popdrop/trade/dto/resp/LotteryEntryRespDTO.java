package com.popdrop.trade.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 抽签报名返回实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "抽签报名返回实体")
public class LotteryEntryRespDTO {

    /**
     * 报名编号，格式 L + 日期 + 6 位流水
     */
    @Schema(description = "报名编号", example = "L20261205000001")
    private String entryNo;

    /**
     * 报名状态：0 已报名
     */
    @Schema(description = "报名状态：0 已报名", example = "0")
    private Integer status;

    /**
     * 预计开奖时间，取场次摇号时间
     */
    @Schema(description = "预计开奖时间", example = "2026-12-02T21:00:00")
    private String estimatedDrawTime;
}
