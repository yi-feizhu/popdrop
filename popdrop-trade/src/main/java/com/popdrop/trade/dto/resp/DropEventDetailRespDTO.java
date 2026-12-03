package com.popdrop.trade.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 发售场次详情返回实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "发售场次详情返回实体")
public class DropEventDetailRespDTO {

    /**
     * 场次 ID
     */
    @Schema(description = "场次 ID", example = "1001")
    private Long eventId;

    /**
     * 场次编号
     */
    @Schema(description = "场次编号", example = "PD20261202001")
    private String eventNo;

    /**
     * 场次标题
     */
    @Schema(description = "场次标题", example = "奶油熊 · 黄帽兜限定发售")
    private String title;

    /**
     * 场次封面图相对路径
     */
    @Schema(description = "场次封面图相对路径", example = "/images/product-01.jpg")
    private String coverUrl;

    /**
     * 发售类型：PRIORITY 优先购、LOTTERY 抽签、FLASH 余量抢购
     */
    @Schema(description = "发售类型：PRIORITY/LOTTERY/FLASH", example = "LOTTERY")
    private String saleType;

    /**
     * 场次状态：0 待发布、1 预约中、2 报名中、3 开售中、4 已结束、5 已取消
     */
    @Schema(description = "场次状态：0-5", example = "2")
    private Integer dropStatus;

    /**
     * 开售时间
     */
    @Schema(description = "开售时间", example = "2026-12-02T20:00:00")
    private String saleStartTime;

    /**
     * 结束时间
     */
    @Schema(description = "结束时间", example = "2026-12-02T22:00:00")
    private String saleEndTime;

    /**
     * 摇号时间，非抽签场次为空
     */
    @Schema(description = "摇号时间", example = "2026-12-02T21:00:00")
    private String drawTime;

    /**
     * 是否支持用券：1 支持、0 不支持
     */
    @Schema(description = "是否支持用券：1 支持、0 不支持", example = "0")
    private Integer couponSupported;

    /**
     * 下单未支付关单时长，单位分钟
     */
    @Schema(description = "下单未支付关单时长，单位分钟", example = "15")
    private Integer orderExpireMinutes;

    /**
     * 中签后支付截止时长，单位分钟
     */
    @Schema(description = "中签后支付截止时长，单位分钟", example = "30")
    private Integer payDeadlineMinutes;

    /**
     * 场次总库存
     */
    @Schema(description = "场次总库存", example = "420")
    private Integer totalStock;

    /**
     * 商品 ID
     */
    @Schema(description = "商品 ID", example = "2001")
    private Long productId;

    /**
     * 商品名称
     */
    @Schema(description = "商品名称", example = "奶油熊 · 黄帽兜限定款")
    private String productName;

    /**
     * 商品副标题
     */
    @Schema(description = "商品副标题", example = "星屿漫游系列")
    private String productSubtitle;

    /**
     * 商品分类
     */
    @Schema(description = "商品分类", example = "手办")
    private String category;

    /**
     * 品牌 ID
     */
    @Schema(description = "品牌 ID", example = "3001")
    private Long brandId;

    /**
     * 品牌名称
     */
    @Schema(description = "品牌名称", example = "POPLAB")
    private String brandName;

    /**
     * 场次 SKU 库存列表
     */
    @Schema(description = "场次 SKU 库存列表")
    private List<DropEventSkuRespDTO> skus;
}
