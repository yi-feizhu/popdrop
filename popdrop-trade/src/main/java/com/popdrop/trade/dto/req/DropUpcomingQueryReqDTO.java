package com.popdrop.trade.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 即将开售列表查询参数实体
 */
@Data
@Schema(description = "即将开售列表查询参数")
public class DropUpcomingQueryReqDTO {

    /**
     * 返回条数，默认 4，范围 1-10
     */
    @Min(value = 1, message = "返回条数不能小于 1")
    @Max(value = 10, message = "返回条数不能大于 10")
    @Schema(description = "返回条数，默认 4，范围 1-10", example = "4")
    private Integer limit;
}
