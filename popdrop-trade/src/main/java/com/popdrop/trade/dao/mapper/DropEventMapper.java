package com.popdrop.trade.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.popdrop.trade.dao.entity.DropEventDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 发售场次数据库访问层
 */
@Mapper
public interface DropEventMapper extends BaseMapper<DropEventDO> {
}
