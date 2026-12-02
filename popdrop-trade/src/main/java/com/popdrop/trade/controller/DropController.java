package com.popdrop.trade.controller;

import com.popdrop.framework.common.result.Result;
import com.popdrop.trade.dto.req.DropCalendarQueryReqDTO;
import com.popdrop.trade.dto.resp.DropCalendarRespDTO;
import com.popdrop.trade.service.DropService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 发售控制层
 */
@Tag(name = "发售")
@RestController
@RequestMapping("/drop")
@Validated
@RequiredArgsConstructor
public class DropController {

    private final DropService dropService;

    /**
     * 发售日历查询
     *
     * @param requestParam 查询参数
     * @return 按天分组的场次列表
     */
    @Operation(summary = "发售日历")
    @GetMapping("/calendar")
    public Result<DropCalendarRespDTO> calendar(@Valid DropCalendarQueryReqDTO requestParam) {
        return Result.success(dropService.calendar(requestParam));
    }
}
