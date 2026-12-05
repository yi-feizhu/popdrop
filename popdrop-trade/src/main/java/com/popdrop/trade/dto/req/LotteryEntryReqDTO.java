package com.popdrop.trade.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 抽签报名请求参数实体
 */
@Data
@Schema(description = "抽签报名请求参数")
public class LotteryEntryReqDTO {

    /**
     * 客户端幂等标识，建议 UUID
     */
    @NotBlank(message = "requestId 不能为空")
    @Size(max = 64, message = "requestId 长度不能超过 64")
    @Schema(description = "客户端幂等标识，建议 UUID", example = "8f1c2d7e-6a3b-4c1d-9e2f-0a1b2c3d4e5f", required = true)
    private String requestId;
}
