package com.popdrop.trade.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 发售日历中的场次摘要实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "发售日历场次摘要")
public class DropEventBriefRespDTO {

    /**
     * 场次 ID
     */
    @Schema(description = "场次 ID", example = "1001")
    private Long eventId;

    /**
     * 场次标题
     */
    @Schema(description = "场次标题", example = "奶油熊 · 黄帽兜限定发售")
    private String title;

    /**
     * 品牌名称
     */
    @Schema(description = "品牌名称", example = "POPLAB")
    private String brandName;

    /**
     * 发售类型：PRIORITY 优先购、LOTTERY 抽签、FLASH 余量抢购
     */
    @Schema(description = "发售类型：PRIORITY/LOTTERY/FLASH", example = "LOTTERY")
    private String saleType;

    /**
     * 场次状态：0 待发布、1 预约中、2 报名中、3 开售中、4 已结束、5 已取消
     */
    @Schema(description = "场次状态：0-5", example = "2")
    private Integer dropStatus;

    /**
     * 开售时间，格式 yyyy-MM-ddTHH:mm:ss
     */
    @Schema(description = "开售时间", example = "2026-12-02T20:00:00")
    private String saleStartTime;

    /**
     * 封面图相对路径
     */
    @Schema(description = "封面图相对路径", example = "/images/product-01.jpg")
    private String coverUrl;
}
