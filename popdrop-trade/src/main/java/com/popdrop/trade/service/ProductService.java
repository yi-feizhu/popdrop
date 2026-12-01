package com.popdrop.trade.service;

import com.popdrop.trade.dto.req.ProductPageQueryReqDTO;
import com.popdrop.trade.dto.resp.PageRespDTO;
import com.popdrop.trade.dto.resp.ProductRespDTO;

/**
 * 商品业务逻辑层
 */
public interface ProductService {

    /**
     * 商品分页查询
     *
     * @param requestParam 查询参数
     * @return 商品分页数据
     */
    PageRespDTO<ProductRespDTO> pageQuery(ProductPageQueryReqDTO requestParam);
}
