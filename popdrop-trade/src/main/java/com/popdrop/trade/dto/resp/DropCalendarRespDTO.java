package com.popdrop.trade.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 发售日历返回实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "发售日历返回实体")
public class DropCalendarRespDTO {

    /**
     * 有场次的日期列表，按日期升序
     */
    @Schema(description = "有场次的日期列表")
    private List<Day> days;

    /**
     * 单日场次
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "单日场次")
    public static class Day {

        /**
         * 日期，格式 yyyy-MM-dd
         */
        @Schema(description = "日期，格式 yyyy-MM-dd", example = "2026-12-02")
        private String date;

        /**
         * 当天场次列表，按开售时间升序
         */
        @Schema(description = "当天场次列表")
        private List<DropEventBriefRespDTO> events;
    }
}
