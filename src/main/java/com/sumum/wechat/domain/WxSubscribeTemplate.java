package com.sumum.wechat.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sumum.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 订阅消息模板表
 *
 * @author sumum
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wx_subscribe_template")
public class WxSubscribeTemplate extends BaseEntity {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 模板ID */
    private String templateId;

    /** 模板名称 */
    private String templateName;

    /** 模板类型（1一次性订阅 2长期订阅） */
    private Integer templateType;

    /** 模板内容说明 */
    private String content;

    /** 示例数据JSON */
    private String example;

    /** 状态（0禁用 1启用） */
    private Integer status;

    /** 备注 */
    private String remark;
}
