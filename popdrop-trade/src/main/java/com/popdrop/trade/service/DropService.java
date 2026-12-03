package com.popdrop.trade.service;

import com.popdrop.trade.dto.req.DropCalendarQueryReqDTO;
import com.popdrop.trade.dto.resp.DropCalendarRespDTO;
import com.popdrop.trade.dto.resp.DropEventDetailRespDTO;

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

    /**
     * 查询发售场次详情
     *
     * @param eventId 场次 ID
     * @return 场次详情，包含商品、品牌与 SKU 库存
     */
    DropEventDetailRespDTO findEventById(Long eventId);
}
