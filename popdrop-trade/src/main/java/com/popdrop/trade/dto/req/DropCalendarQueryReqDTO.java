package com.popdrop.trade.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 发售日历查询参数实体
 */
@Data
@Schema(description = "发售日历查询参数")
public class DropCalendarQueryReqDTO {

    /**
     * 开始日期，格式 yyyy-MM-dd，不传默认今天
     */
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "开始日期格式需为 yyyy-MM-dd")
    @Schema(description = "开始日期，格式 yyyy-MM-dd，不传默认今天", example = "2026-12-01")
    private String from;

    /**
     * 结束日期，格式 yyyy-MM-dd，不传默认开始日期后 6 天
     */
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "结束日期格式需为 yyyy-MM-dd")
    @Schema(description = "结束日期，格式 yyyy-MM-dd，不传默认开始日期后 6 天", example = "2026-12-07")
    private String to;

    /**
     * 发售类型筛选：PRIORITY 优先购、LOTTERY 抽签、FLASH 余量抢购，不传返回全部
     */
    @Pattern(regexp = "PRIORITY|LOTTERY|FLASH", message = "发售类型只能是 PRIORITY、LOTTERY 或 FLASH")
    @Schema(description = "发售类型筛选：PRIORITY/LOTTERY/FLASH，不传返回全部", example = "LOTTERY")
    private String saleType;

    /**
     * 场次状态筛选：0-5，不传返回全部（已取消 5 始终不返回）
     */
    @Min(value = 0, message = "场次状态不能小于 0")
    @Max(value = 5, message = "场次状态不能大于 5")
    @Schema(description = "场次状态筛选：0-5，不传返回全部", example = "2")
    private Integer status;
}
