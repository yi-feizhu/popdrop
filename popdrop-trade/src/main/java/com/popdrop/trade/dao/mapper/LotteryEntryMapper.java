package com.popdrop.trade.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.popdrop.trade.dao.entity.LotteryEntryDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 抽签报名数据库访问层
 */
@Mapper
public interface LotteryEntryMapper extends BaseMapper<LotteryEntryDO> {
}
