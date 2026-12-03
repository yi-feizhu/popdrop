package com.popdrop.trade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.popdrop.framework.common.exception.BizException;
import com.popdrop.framework.common.result.ResultCode;
import com.popdrop.trade.dao.entity.BrandDO;
import com.popdrop.trade.dao.entity.DropEventDO;
import com.popdrop.trade.dao.entity.DropEventSkuDO;
import com.popdrop.trade.dao.entity.ProductDO;
import com.popdrop.trade.dao.entity.ProductSkuDO;
import com.popdrop.trade.dao.mapper.BrandMapper;
import com.popdrop.trade.dao.mapper.DropEventMapper;
import com.popdrop.trade.dao.mapper.DropEventSkuMapper;
import com.popdrop.trade.dao.mapper.ProductMapper;
import com.popdrop.trade.dao.mapper.ProductSkuMapper;
import com.popdrop.trade.dto.req.DropCalendarQueryReqDTO;
import com.popdrop.trade.dto.resp.DropCalendarRespDTO;
import com.popdrop.trade.dto.resp.DropEventBriefRespDTO;
import com.popdrop.trade.dto.resp.DropEventDetailRespDTO;
import com.popdrop.trade.dto.resp.DropEventSkuRespDTO;
import com.popdrop.trade.service.DropService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 发售业务逻辑实现
 */
@Service
@RequiredArgsConstructor
public class DropServiceImpl extends ServiceImpl<DropEventMapper, DropEventDO> implements DropService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    /**
     * 日历查询允许的最大跨度天数
     */
    private static final int MAX_RANGE_DAYS = 31;

    /**
     * 即将开售默认返回条数
     */
    private static final int DEFAULT_UPCOMING_LIMIT = 4;

    /**
     * 即将开售最大返回条数
     */
    private static final int MAX_UPCOMING_LIMIT = 10;

    private final ProductMapper productMapper;
    private final BrandMapper brandMapper;
    private final ProductSkuMapper productSkuMapper;
    private final DropEventSkuMapper dropEventSkuMapper;

    /**
     * 发售日历查询
     *
     * @param requestParam 查询参数
     * @return 按天分组的场次列表
     */
    @Override
    @Transactional(readOnly = true)
    public DropCalendarRespDTO calendar(DropCalendarQueryReqDTO requestParam) {
        LocalDate from = parseDate(requestParam.getFrom(), LocalDate.now());
        LocalDate to = parseDate(requestParam.getTo(), from.plusDays(6));
        if (from.isAfter(to)) {
            throw new BizException(ResultCode.PARAM_ERROR, "开始日期不能晚于结束日期");
        }
        // 限制跨度，避免一次拉取过多场次拖慢日历查询
        if (ChronoUnit.DAYS.between(from, to) + 1 > MAX_RANGE_DAYS) {
            throw new BizException(ResultCode.PARAM_ERROR, "查询跨度不能超过 31 天");
        }

        // 已取消场次不在日历上展示；其余条件按传入的可选筛选追加
        List<DropEventDO> events = lambdaQuery()
                .ne(DropEventDO::getStatus, 5)
                .between(DropEventDO::getSaleStart, from.atStartOfDay(), to.atTime(LocalTime.MAX))
                .eq(StringUtils.hasText(requestParam.getSaleType()), DropEventDO::getSaleType, requestParam.getSaleType())
                .eq(requestParam.getStatus() != null, DropEventDO::getStatus, requestParam.getStatus())
                .orderByAsc(DropEventDO::getSaleStart)
                .list();
        if (events.isEmpty()) {
            return DropCalendarRespDTO.builder().days(List.of()).build();
        }

        Map<Long, ProductDO> productMap = loadProducts(events);
        Map<Long, String> brandNameMap = loadBrandNames(productMap.values());

        // 场次已按开售时间升序，这里用 LinkedHashMap 保持日期与当天场次的顺序
        Map<LocalDate, List<DropEventBriefRespDTO>> grouped = new LinkedHashMap<>();
        for (DropEventDO event : events) {
            ProductDO product = productMap.get(event.getProductId());
            String brandName = product == null ? "" : brandNameMap.getOrDefault(product.getBrandId(), "");
            DropEventBriefRespDTO brief = DropEventBriefRespDTO.builder()
                    .eventId(event.getId())
                    .title(event.getTitle())
                    .brandName(brandName)
                    .saleType(event.getSaleType())
                    .dropStatus(event.getStatus())
                    .saleStartTime(event.getSaleStart() == null ? null : event.getSaleStart().format(TIME_FORMATTER))
                    .coverUrl(event.getCoverImage())
                    .build();
            grouped.computeIfAbsent(event.getSaleStart().toLocalDate(), key -> new ArrayList<>()).add(brief);
        }

        List<DropCalendarRespDTO.Day> days = grouped.entrySet().stream()
                .map(entry -> DropCalendarRespDTO.Day.builder()
                        .date(entry.getKey().format(DATE_FORMATTER))
                        .events(entry.getValue())
                        .build())
                .collect(Collectors.toList());
        return DropCalendarRespDTO.builder().days(days).build();
    }

    /**
     * 查询即将开售场次列表
     *
     * @param limit 返回条数，为空默认 4
     * @return 按开售时间升序的场次列表
     */
    @Override
    @Transactional(readOnly = true)
    public List<DropEventBriefRespDTO> upcomingList(Integer limit) {
        // 内部调用可能绕过参数校验，这里再收敛一次范围，同时避免 LIMIT 拼入非法值
        int size = limit == null ? DEFAULT_UPCOMING_LIMIT : Math.max(1, Math.min(MAX_UPCOMING_LIMIT, limit));

        // 只取尚未开售的场次：预约中、报名中，且开售时间晚于当前时间
        List<DropEventDO> events = lambdaQuery()
                .in(DropEventDO::getStatus, 1, 2)
                .gt(DropEventDO::getSaleStart, LocalDateTime.now())
                .orderByAsc(DropEventDO::getSaleStart)
                .last("LIMIT " + size)
                .list();
        if (events.isEmpty()) {
            return List.of();
        }

        Map<Long, ProductDO> productMap = loadProducts(events);
        Map<Long, String> brandNameMap = loadBrandNames(productMap.values());
        return events.stream().map(event -> {
            ProductDO product = productMap.get(event.getProductId());
            String brandName = product == null ? "" : brandNameMap.getOrDefault(product.getBrandId(), "");
            return DropEventBriefRespDTO.builder()
                    .eventId(event.getId())
                    .title(event.getTitle())
                    .brandName(brandName)
                    .saleType(event.getSaleType())
                    .dropStatus(event.getStatus())
                    .saleStartTime(event.getSaleStart() == null ? null : event.getSaleStart().format(TIME_FORMATTER))
                    .coverUrl(event.getCoverImage())
                    .build();
        }).collect(Collectors.toList());
    }

    /**
     * 查询发售场次详情
     *
     * @param eventId 场次 ID
     * @return 场次详情，包含商品、品牌与 SKU 库存
     */
    @Override
    @Transactional(readOnly = true)
    public DropEventDetailRespDTO findEventById(Long eventId) {
        DropEventDO event = getById(eventId);
        if (event == null) {
            throw new BizException(ResultCode.DROP_EVENT_NOT_FOUND);
        }

        // 商品与品牌允许缺失，缺失时返回空串，保证场次详情本身可打开
        ProductDO product = productMapper.selectById(event.getProductId());
        BrandDO brand = product == null ? null : brandMapper.selectById(product.getBrandId());

        List<DropEventSkuDO> eventSkus = dropEventSkuMapper.selectList(
                new LambdaQueryWrapper<DropEventSkuDO>()
                        .eq(DropEventSkuDO::getEventId, eventId)
                        .orderByAsc(DropEventSkuDO::getSkuId));

        return DropEventDetailRespDTO.builder()
                .eventId(event.getId())
                .eventNo(event.getEventNo())
                .title(event.getTitle())
                .coverUrl(event.getCoverImage())
                .saleType(event.getSaleType())
                .dropStatus(event.getStatus())
                .saleStartTime(formatTime(event.getSaleStart()))
                .saleEndTime(formatTime(event.getSaleEnd()))
                .drawTime(formatTime(event.getDrawTime()))
                .couponSupported(event.getCouponSupported())
                .orderExpireMinutes(event.getOrderExpireMinutes())
                .payDeadlineMinutes(event.getPayDeadlineMinutes())
                .totalStock(event.getTotalStock())
                .productId(event.getProductId())
                .productName(product == null ? "" : product.getName())
                .productSubtitle(product == null ? "" : product.getSubtitle())
                .category(product == null ? "" : product.getCategory())
                .brandId(product == null ? null : product.getBrandId())
                .brandName(brand == null ? "" : brand.getBrandName())
                .skus(buildSkuRespList(eventSkus))
                .build();
    }

    /**
     * 批量组装场次 SKU 返回对象，避免逐条查询商品 SKU
     *
     * @param eventSkus 场次 SKU 库存列表
     * @return 场次 SKU 返回列表
     */
    private List<DropEventSkuRespDTO> buildSkuRespList(List<DropEventSkuDO> eventSkus) {
        if (eventSkus.isEmpty()) {
            return List.of();
        }
        Set<Long> skuIds = eventSkus.stream()
                .map(DropEventSkuDO::getSkuId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, ProductSkuDO> skuMap = skuIds.isEmpty()
                ? Map.of()
                : productSkuMapper.selectBatchIds(skuIds).stream()
                        .collect(Collectors.toMap(ProductSkuDO::getId, Function.identity()));

        return eventSkus.stream().map(eventSku -> {
            ProductSkuDO sku = skuMap.get(eventSku.getSkuId());
            return DropEventSkuRespDTO.builder()
                    .skuId(eventSku.getSkuId())
                    .spec(sku == null ? "" : sku.getSpec())
                    .price(sku == null ? "" : formatPrice(sku.getPrice()))
                    .originalPrice(sku == null ? "" : formatPrice(sku.getOriginalPrice()))
                    .imageUrl(sku == null ? "" : sku.getImage())
                    .totalStock(eventSku.getTotalStock())
                    .availableStock(eventSku.getAvailableStock())
                    .soldStock(eventSku.getSoldStock())
                    .limitPerUser(eventSku.getLimitPerUser())
                    .build();
        }).collect(Collectors.toList());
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

    /**
     * 格式化金额，空值返回空串
     *
     * @param price 金额
     * @return 两位小数字符串
     */
    private String formatPrice(BigDecimal price) {
        return price == null ? "" : price.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    /**
     * 解析日期，空值返回默认日期
     *
     * @param value        日期字符串
     * @param defaultValue 默认日期
     * @return 解析后的日期
     */
    private LocalDate parseDate(String value, LocalDate defaultValue) {
        if (!StringUtils.hasText(value)) {
            return defaultValue;
        }
        try {
            return LocalDate.parse(value, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new BizException(ResultCode.PARAM_ERROR, "日期格式需为 yyyy-MM-dd");
        }
    }

    /**
     * 批量查询场次关联商品，避免逐条查询
     *
     * @param events 场次列表
     * @return 商品 ID 到商品的映射
     */
    private Map<Long, ProductDO> loadProducts(List<DropEventDO> events) {
        Set<Long> productIds = events.stream()
                .map(DropEventDO::getProductId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (productIds.isEmpty()) {
            return Map.of();
        }
        return productMapper.selectBatchIds(productIds).stream()
                .collect(Collectors.toMap(ProductDO::getId, Function.identity()));
    }

    /**
     * 批量查询品牌名称，避免逐条查询
     *
     * @param products 商品列表
     * @return 品牌 ID 到品牌名称的映射
     */
    private Map<Long, String> loadBrandNames(Collection<ProductDO> products) {
        Set<Long> brandIds = products.stream()
                .map(ProductDO::getBrandId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (brandIds.isEmpty()) {
            return Map.of();
        }
        return brandMapper.selectBatchIds(brandIds).stream()
                .collect(Collectors.toMap(BrandDO::getId, BrandDO::getBrandName));
    }
}
