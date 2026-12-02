package com.popdrop.trade.service;

import com.popdrop.trade.dto.req.DropCalendarQueryReqDTO;
import com.popdrop.trade.dto.resp.DropCalendarRespDTO;

/**
 * 发售业务逻辑层
 */
public interface DropService {

    /**
     * 发售日历查询
     *
     * @param requestParam 查询参数
     * @return 按天分组的场次列表
     */
    DropCalendarRespDTO calendar(DropCalendarQueryReqDTO requestParam);
}
