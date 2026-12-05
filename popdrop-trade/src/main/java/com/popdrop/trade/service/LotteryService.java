package com.popdrop.trade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.popdrop.trade.dao.entity.LotteryEntryDO;
import com.popdrop.trade.dto.req.LotteryEntryReqDTO;
import com.popdrop.trade.dto.resp.LotteryEntryRespDTO;
import com.popdrop.trade.dto.resp.LotteryResultRespDTO;

/**
 * 抽签业务逻辑层
 */
public interface LotteryService extends IService<LotteryEntryDO> {

    /**
     * 抽签报名
     *
     * @param eventId      场次 ID
     * @param requestParam 报名请求参数
     * @return 报名结果
     */
    LotteryEntryRespDTO entry(Long eventId, LotteryEntryReqDTO requestParam);

    /**
     * 查询抽签结果
     *
     * @param eventId 场次 ID
     * @param userId  用户 ID
     * @return 报名与中签结果，未报名时 entered 为 false
     */
    LotteryResultRespDTO findResult(Long eventId, Long userId);
}
