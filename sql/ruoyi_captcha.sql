-- =============================================
-- 验证码模块数据库脚本（可选）
-- =============================================

USE `sumum`;

-- ----------------------------
-- 短信发送记录表
-- ----------------------------
DROP TABLE IF EXISTS `sys_sms_log`;
CREATE TABLE `sys_sms_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `phone` varchar(20) NOT NULL COMMENT '手机号',
  `content` varchar(500) NOT NULL COMMENT '短信内容',
  `template_code` varchar(64) DEFAULT '' COMMENT '模板编码',
  `template_param` varchar(500) DEFAULT '' COMMENT '模板参数',
  `send_status` tinyint DEFAULT 0 COMMENT '发送状态（0待发送 1发送成功 2发送失败）',
  `platform` varchar(32) DEFAULT 'aliyun' COMMENT '短信平台',
  `biz_id` varchar(64) DEFAULT '' COMMENT '业务ID',
  `error_code` varchar(64) DEFAULT '' COMMENT '错误码',
  `error_msg` varchar(255) DEFAULT '' COMMENT '错误信息',
  `ip` varchar(64) DEFAULT '' COMMENT '请求IP',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_phone` (`phone`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=100 COMMENT='短信发送记录表';
