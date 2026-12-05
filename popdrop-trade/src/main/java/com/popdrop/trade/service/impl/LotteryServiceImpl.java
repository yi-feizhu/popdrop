package com.popdrop.trade.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.popdrop.framework.common.exception.BizException;
import com.popdrop.framework.common.result.ResultCode;
import com.popdrop.framework.security.UserContext;
import com.popdrop.trade.dao.entity.DropEventDO;
import com.popdrop.trade.dao.entity.LotteryEntryDO;
import com.popdrop.trade.dao.mapper.DropEventMapper;
import com.popdrop.trade.dao.mapper.LotteryEntryMapper;
import com.popdrop.trade.dto.req.LotteryEntryReqDTO;
import com.popdrop.trade.dto.resp.LotteryEntryRespDTO;
import com.popdrop.trade.dto.resp.LotteryResultRespDTO;
import com.popdrop.trade.service.LotteryService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 抽签业务逻辑实现
 */
@Service
@RequiredArgsConstructor
public class LotteryServiceImpl extends ServiceImpl<LotteryEntryMapper, LotteryEntryDO> implements LotteryService {

    private static final DateTimeFormatter ENTRY_NO_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private final DropEventMapper dropEventMapper;

    /**
     * 抽签报名
     *
     * @param eventId      场次 ID
     * @param requestParam 报名请求参数
     * @return 报名结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public LotteryEntryRespDTO entry(Long eventId, LotteryEntryReqDTO requestParam) {
        Long userId = UserContext.require().getUserId();
        DropEventDO event = dropEventMapper.selectById(eventId);
        if (event == null || !"LOTTERY".equals(event.getSaleType())) {
            throw new BizException(ResultCode.DROP_EVENT_NOT_FOUND);
        }

        // 报名窗口以场次状态为准：预约中/待发布视为未开始，报名中才允许报名，其余视为已截止
        Integer status = event.getStatus();
        if (Integer.valueOf(0).equals(status) || Integer.valueOf(1).equals(status)) {
            throw new BizException(ResultCode.DROP_NOT_STARTED);
        }
        if (!Integer.valueOf(2).equals(status)) {
            throw new BizException(ResultCode.ENTRY_CLOSED);
        }

        // 先查重给出友好提示；并发重复提交由 uk_event_user 唯一索引兜底
        boolean duplicated = lambdaQuery()
                .eq(LotteryEntryDO::getEventId, eventId)
                .eq(LotteryEntryDO::getUserId, userId)
                .exists();
        if (duplicated) {
            throw new BizException(ResultCode.ENTRY_DUPLICATE);
        }

        LocalDateTime now = LocalDateTime.now();
        LotteryEntryDO entry = LotteryEntryDO.builder()
                .eventId(eventId)
                .userId(userId)
                .status(0)
                .entryTime(now)
                .seed(ThreadLocalRandom.current().nextLong())
                .build();
        try {
            save(entry);
        } catch (DuplicateKeyException e) {
            throw new BizException(ResultCode.ENTRY_DUPLICATE);
        }

        return LotteryEntryRespDTO.builder()
                .entryNo("L" + now.format(ENTRY_NO_DATE_FORMATTER) + String.format("%06d", entry.getId()))
                .status(entry.getStatus())
                .estimatedDrawTime(event.getDrawTime() == null ? null : event.getDrawTime().format(TIME_FORMATTER))
                .build();
    }

    /**
     * 查询抽签结果
     *
     * @param eventId 场次 ID
     * @param userId  用户 ID
     * @return 报名与中签结果，未报名时 entered 为 false
     */
    @Override
    @Transactional(readOnly = true)
    public LotteryResultRespDTO findResult(Long eventId, Long userId) {
        DropEventDO event = dropEventMapper.selectById(eventId);
        if (event == null || !"LOTTERY".equals(event.getSaleType())) {
            throw new BizException(ResultCode.DROP_EVENT_NOT_FOUND);
        }

        LotteryEntryDO entry = lambdaQuery()
                .eq(LotteryEntryDO::getEventId, eventId)
                .eq(LotteryEntryDO::getUserId, userId)
                .one();
        if (entry == null) {
            return LotteryResultRespDTO.builder().entered(false).build();
        }
        return LotteryResultRespDTO.builder()
                .entered(true)
                .status(entry.getStatus())
                .winTime(formatTime(entry.getWinTime()))
                .payDeadline(formatTime(entry.getPayDeadline()))
                .orderNo(entry.getOrderNo())
                .build();
    }

    /**
     * 格式化时间，空值返回 null
     *
     * @param time 时间
     * @return 格式化后的时间字符串
     */
    private String formatTime(LocalDateTime time) {
        return time == null ? null : time.format(TIME_FORMATTER);
    }
}
