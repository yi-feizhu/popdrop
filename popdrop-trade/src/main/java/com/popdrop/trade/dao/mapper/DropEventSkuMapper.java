package com.popdrop.trade.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.popdrop.trade.dao.entity.DropEventSkuDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 场次 SKU 库存数据库访问层
 */
@Mapper
public interface DropEventSkuMapper extends BaseMapper<DropEventSkuDO> {
}
