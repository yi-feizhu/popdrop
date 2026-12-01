package com.popdrop.trade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.popdrop.framework.common.exception.BizException;
import com.popdrop.framework.common.result.ResultCode;
import com.popdrop.trade.dao.entity.BrandDO;
import com.popdrop.trade.dao.entity.ProductDO;
import com.popdrop.trade.dao.entity.ProductSkuDO;
import com.popdrop.trade.dao.mapper.BrandMapper;
import com.popdrop.trade.dao.mapper.ProductMapper;
import com.popdrop.trade.dao.mapper.ProductSkuMapper;
import com.popdrop.trade.dto.req.ProductPageQueryReqDTO;
import com.popdrop.trade.dto.resp.PageRespDTO;
import com.popdrop.trade.dto.resp.ProductDetailRespDTO;
import com.popdrop.trade.dto.resp.ProductRespDTO;
import com.popdrop.trade.dto.resp.ProductSkuRespDTO;
import com.popdrop.trade.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 商品业务逻辑实现层
 */
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;
    private final BrandMapper brandMapper;
    private final ProductSkuMapper productSkuMapper;
    private final ObjectMapper objectMapper;

    /**
     * 商品分页查询
     *
     * @param requestParam 查询参数
     * @return 商品分页数据
     */
    @Override
    @Transactional(readOnly = true)
    public PageRespDTO<ProductRespDTO> pageQuery(ProductPageQueryReqDTO requestParam) {
        long current = requestParam.getCurrent() == null ? 1L : requestParam.getCurrent();
        long size = requestParam.getSize() == null ? 10L : requestParam.getSize();
        Page<ProductDO> page = new Page<>(current, size);

        LambdaQueryWrapper<ProductDO> wrapper = new LambdaQueryWrapper<>();
        // 只展示上架商品
        wrapper.eq(ProductDO::getStatus, 1);
        String keyword = StringUtils.hasText(requestParam.getKeyword()) ? requestParam.getKeyword().trim() : null;
        if (keyword != null) {
            // 名称或副标题命中即可，用括号包住 or 条件，避免破坏 status 条件
            wrapper.and(w -> w.like(ProductDO::getName, keyword).or().like(ProductDO::getSubtitle, keyword));
        }
        if (requestParam.getBrandId() != null) {
            wrapper.eq(ProductDO::getBrandId, requestParam.getBrandId());
        }
        if (StringUtils.hasText(requestParam.getCategory())) {
            wrapper.eq(ProductDO::getCategory, requestParam.getCategory().trim());
        }
        applySort(wrapper, requestParam.getSort());

        productMapper.selectPage(page, wrapper);
        List<ProductDO> products = page.getRecords();
        if (products.isEmpty()) {
            return buildPageResult(Collections.emptyList(), page);
        }

        List<Long> productIds = products.stream().map(ProductDO::getId).collect(Collectors.toList());
        // 一次查出本页所有 SKU，避免逐商品查询造成 N+1
        List<ProductSkuDO> skus = productSkuMapper.selectList(new LambdaQueryWrapper<ProductSkuDO>()
                .in(ProductSkuDO::getProductId, productIds)
                .eq(ProductSkuDO::getStatus, 1));
        Map<Long, List<ProductSkuDO>> skuMap = skus.stream()
                .collect(Collectors.groupingBy(ProductSkuDO::getProductId));

        Set<Long> brandIds = products.stream()
                .map(ProductDO::getBrandId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, String> brandNameMap = new HashMap<>();
        if (!brandIds.isEmpty()) {
            brandMapper.selectBatchIds(brandIds)
                    .forEach(brand -> brandNameMap.put(brand.getId(), brand.getBrandName()));
        }

        List<ProductRespDTO> records = products.stream()
                .map(product -> buildRespDTO(product, brandNameMap, skuMap))
                .collect(Collectors.toList());
        return buildPageResult(records, page);
    }

    /**
     * 查询商品详情
     *
     * @param id 商品 ID
     * @return 商品详情，包含 SKU 明细
     */
    @Override
    @Transactional(readOnly = true)
    public ProductDetailRespDTO findProductById(Long id) {
        ProductDO product = productMapper.selectById(id);
        // 下架商品与不存在返回同一错误码，避免暴露下架商品
        if (product == null || !Integer.valueOf(1).equals(product.getStatus())) {
            throw new BizException(ResultCode.PRODUCT_NOT_FOUND);
        }

        ProductDetailRespDTO respDTO = new ProductDetailRespDTO();
        BeanUtils.copyProperties(product, respDTO);
        respDTO.setCoverUrl(product.getMainImage());
        respDTO.setImages(parseImages(product.getImages()));

        BrandDO brand = brandMapper.selectById(product.getBrandId());
        respDTO.setBrandName(brand == null ? "" : brand.getBrandName());

        List<ProductSkuDO> skus = productSkuMapper.selectList(new LambdaQueryWrapper<ProductSkuDO>()
                .eq(ProductSkuDO::getProductId, id)
                .eq(ProductSkuDO::getStatus, 1)
                .orderByAsc(ProductSkuDO::getId));
        respDTO.setSkus(skus.stream().map(this::toSkuRespDTO).collect(Collectors.toList()));
        return respDTO;
    }

    /**
     * 按排序参数拼接排序条件
     *
     * @param wrapper 查询条件
     * @param sort    排序方式
     */
    private void applySort(LambdaQueryWrapper<ProductDO> wrapper, String sort) {
        String currentSort = StringUtils.hasText(sort) ? sort.trim().toLowerCase() : "new";
        switch (currentSort) {
            case "hot" -> {
                // 暂未记录销量，热门先用 ID 倒序代表上架先后
                wrapper.orderByDesc(ProductDO::getId);
            }
            case "price_asc" -> wrapper.last(
                    "ORDER BY (SELECT MIN(s.price) FROM t_product_sku s WHERE s.product_id = t_product.id AND s.status = 1) ASC, t_product.id DESC");
            case "price_desc" -> wrapper.last(
                    "ORDER BY (SELECT MIN(s.price) FROM t_product_sku s WHERE s.product_id = t_product.id AND s.status = 1) DESC, t_product.id DESC");
            default -> wrapper.orderByDesc(ProductDO::getCreatedAt).orderByDesc(ProductDO::getId);
        }
    }

    /**
     * 组装单个商品的返回对象
     *
     * @param product      商品实体
     * @param brandNameMap 品牌 ID 与名称映射
     * @param skuMap       商品 ID 与 SKU 列表映射
     * @return 商品返回对象
     */
    private ProductRespDTO buildRespDTO(ProductDO product,
                                        Map<Long, String> brandNameMap,
                                        Map<Long, List<ProductSkuDO>> skuMap) {
        List<ProductSkuDO> productSkus = skuMap.getOrDefault(product.getId(), Collections.emptyList());
        ProductRespDTO respDTO = new ProductRespDTO();
        // 先把同名属性拷过来，images 类型不一致会被 BeanUtils 自动跳过
        BeanUtils.copyProperties(product, respDTO);
        respDTO.setBrandName(brandNameMap.getOrDefault(product.getBrandId(), ""));
        respDTO.setCoverUrl(product.getMainImage());
        respDTO.setImages(parseImages(product.getImages()));

        List<BigDecimal> prices = productSkus.stream()
                .map(ProductSkuDO::getPrice)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (!prices.isEmpty()) {
            respDTO.setMinPrice(formatPrice(Collections.min(prices)));
            respDTO.setMaxPrice(formatPrice(Collections.max(prices)));
        }
        return respDTO;
    }

    /**
     * 组装 SKU 返回对象
     *
     * @param sku SKU 实体
     * @return SKU 返回对象
     */
    private ProductSkuRespDTO toSkuRespDTO(ProductSkuDO sku) {
        return ProductSkuRespDTO.builder()
                .skuId(sku.getId())
                .spec(sku.getSpec())
                .price(formatPrice(sku.getPrice()))
                .originalPrice(formatPrice(sku.getOriginalPrice()))
                .stock(sku.getStock())
                .imageUrl(sku.getImage())
                .build();
    }

    /**
     * 解析数据库中的图片 JSON 数组，最多保留 3 张
     *
     * @param images 图片 JSON 字符串
     * @return 图片相对路径列表
     */
    private List<String> parseImages(String images) {
        if (!StringUtils.hasText(images)) {
            return Collections.emptyList();
        }
        try {
            List<String> imageList = objectMapper.readValue(images, new TypeReference<List<String>>() {
            });
            return imageList.size() > 3 ? imageList.subList(0, 3) : imageList;
        } catch (JsonProcessingException e) {
            // 历史数据可能不是合法 JSON，解析失败按无轮播图处理，不影响列表展示
            return Collections.emptyList();
        }
    }

    /**
     * 金额统一格式化为两位小数字符串
     *
     * @param price 金额
     * @return 两位小数字符串
     */
    private String formatPrice(BigDecimal price) {
        return price == null ? null : price.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    /**
     * 组装分页返回对象
     *
     * @param records 当前页记录
     * @param page    分页对象
     * @param <T>     记录类型
     * @return 分页返回对象
     */
    private <T> PageRespDTO<T> buildPageResult(List<T> records, Page<?> page) {
        return PageRespDTO.<T>builder()
                .records(records)
                .total(page.getTotal())
                .current(page.getCurrent())
                .size(page.getSize())
                .build();
    }
}
