package com.popdrop.trade.controller;

import com.popdrop.framework.common.result.Result;
import com.popdrop.framework.security.UserContext;
import com.popdrop.trade.dto.req.LotteryEntryReqDTO;
import com.popdrop.trade.dto.resp.LotteryEntryRespDTO;
import com.popdrop.trade.dto.resp.LotteryResultRespDTO;
import com.popdrop.trade.service.LotteryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 抽签控制层
 */
@Tag(name = "抽签")
@RestController
@RequestMapping("/lottery")
@Validated
@RequiredArgsConstructor
public class LotteryController {

    private final LotteryService lotteryService;

    /**
     * 抽签报名
     *
     * @param eventId      场次 ID
     * @param requestParam 报名请求参数
     * @return 报名结果
     */
    @Operation(summary = "抽签报名")
    @PostMapping("/{eventId}/entry")
    public Result<LotteryEntryRespDTO> entry(@PathVariable Long eventId,
                                             @Valid @RequestBody LotteryEntryReqDTO requestParam) {
        return Result.success(lotteryService.entry(eventId, requestParam));
    }

    /**
     * 抽签结果查询
     *
     * @param eventId 场次 ID
     * @return 报名与中签结果
     */
    @Operation(summary = "抽签结果")
    @GetMapping("/{eventId}/result")
    public Result<LotteryResultRespDTO> result(@PathVariable Long eventId) {
        Long userId = UserContext.require().getUserId();
        return Result.success(lotteryService.findResult(eventId, userId));
    }
}
