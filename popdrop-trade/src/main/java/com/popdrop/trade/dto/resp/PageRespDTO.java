package com.popdrop.trade.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 通用分页返回参数实体
 *
 * @param <T> 记录类型
 */
@Data
@Builder
@Schema(description = "分页返回实体")
public class PageRespDTO<T> {

    /**
     * 当前页记录
     */
    @Schema(description = "当前页记录")
    private List<T> records;

    /**
     * 总记录数
     */
    @Schema(description = "总记录数", example = "16")
    private long total;

    /**
     * 当前页码
     */
    @Schema(description = "当前页码", example = "1")
    private long current;

    /**
     * 每页条数
     */
    @Schema(description = "每页条数", example = "10")
    private long size;
}
