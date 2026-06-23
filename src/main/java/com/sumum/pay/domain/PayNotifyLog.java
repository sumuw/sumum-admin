package com.sumum.pay.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 支付回调日志表
 *
 * @author sumum
 */
@Data
@TableName("pay_notify_log")
public class PayNotifyLog implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 商户订单号 */
    private String orderNo;

    /** 第三方交易号 */
    private String tradeNo;

    /** 支付渠道编码 */
    private String channelCode;

    /** 通知类型 */
    private String notifyType;

    /** 通知数据 */
    private String notifyData;

    /** 处理状态 */
    private Integer processStatus;

    /** 处理结果 */
    private String processResult;

    /** 通知时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime notifyTime;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
