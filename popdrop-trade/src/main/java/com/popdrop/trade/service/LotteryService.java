package com.popdrop.trade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.popdrop.trade.dao.entity.LotteryEntryDO;
import com.popdrop.trade.dto.req.LotteryEntryReqDTO;
import com.popdrop.trade.dto.resp.LotteryEntryRespDTO;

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
}
