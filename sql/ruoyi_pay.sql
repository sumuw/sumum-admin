-- =============================================
-- 支付模块数据库脚本
-- =============================================

USE `sumum`;

-- ----------------------------
-- 支付渠道配置表
-- ----------------------------
DROP TABLE IF EXISTS `pay_channel_config`;
CREATE TABLE `pay_channel_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `channel_code` varchar(32) NOT NULL COMMENT '渠道编码（WECHAT_H5/WECHAT_MINI/ALIPAY_H5等）',
  `channel_name` varchar(64) NOT NULL COMMENT '渠道名称',
  `channel_type` varchar(32) NOT NULL COMMENT '渠道类型（WECHAT/ALIPAY）',
  `config_mode` varchar(16) NOT NULL DEFAULT 'DB' COMMENT '配置模式（DB数据库/FILE配置文件）',
  `enabled` tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否启用（0否 1是）',
  `sandbox` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否沙箱环境（0否 1是）',
  `app_id` varchar(128) DEFAULT NULL COMMENT '应用ID/APPID',
  `mch_id` varchar(64) DEFAULT NULL COMMENT '商户号',
  `api_key` varchar(256) DEFAULT NULL COMMENT 'API密钥',
  `api_secret` varchar(512) DEFAULT NULL COMMENT 'API密钥/私钥',
  `cert_path` varchar(256) DEFAULT NULL COMMENT '证书路径',
  `notify_url` varchar(256) DEFAULT NULL COMMENT '回调地址',
  `return_url` varchar(256) DEFAULT NULL COMMENT '同步返回地址',
  `extra_config` text DEFAULT NULL COMMENT '扩展配置JSON',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_channel_code` (`channel_code`)
) ENGINE=InnoDB AUTO_INCREMENT=100 COMMENT='支付渠道配置表';

-- 初始化支付渠道配置
INSERT INTO `pay_channel_config` VALUES (1, 'WECHAT_H5', '微信H5支付', 'WECHAT', 'FILE', 1, 0, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '从配置文件读取', 'admin', NOW(), '', NULL);
INSERT INTO `pay_channel_config` VALUES (2, 'WECHAT_MINI', '微信小程序支付', 'WECHAT', 'FILE', 1, 0, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '从配置文件读取', 'admin', NOW(), '', NULL);
INSERT INTO `pay_channel_config` VALUES (3, 'ALIPAY_H5', '支付宝H5支付', 'ALIPAY', 'FILE', 1, 0, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '从配置文件读取', 'admin', NOW(), '', NULL);

-- ----------------------------
-- 支付订单表
-- ----------------------------
DROP TABLE IF EXISTS `pay_order`;
CREATE TABLE `pay_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_no` varchar(64) NOT NULL COMMENT '商户订单号',
  `trade_no` varchar(64) DEFAULT NULL COMMENT '第三方交易号',
  `channel_code` varchar(32) NOT NULL COMMENT '支付渠道编码',
  `subject` varchar(256) NOT NULL COMMENT '订单标题',
  `body` varchar(500) DEFAULT NULL COMMENT '订单描述',
  `amount` bigint NOT NULL COMMENT '支付金额（分）',
  `currency` varchar(16) NOT NULL DEFAULT 'CNY' COMMENT '货币类型',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '订单状态（0待支付 1支付中 2支付成功 3支付失败 4已关闭 5已退款）',
  `payer_id` varchar(128) DEFAULT NULL COMMENT '付款方ID',
  `payer_ip` varchar(64) DEFAULT NULL COMMENT '付款方IP',
  `success_time` datetime DEFAULT NULL COMMENT '支付成功时间',
  `expire_time` datetime DEFAULT NULL COMMENT '订单过期时间',
  `notify_url` varchar(256) DEFAULT NULL COMMENT '异步通知地址',
  `return_url` varchar(256) DEFAULT NULL COMMENT '同步返回地址',
  `extra_params` text DEFAULT NULL COMMENT '扩展参数JSON',
  `business_id` varchar(64) DEFAULT NULL COMMENT '业务系统ID',
  `business_type` varchar(32) DEFAULT NULL COMMENT '业务类型',
  `error_msg` varchar(500) DEFAULT NULL COMMENT '错误信息',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_trade_no` (`trade_no`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_business` (`business_id`, `business_type`)
) ENGINE=InnoDB AUTO_INCREMENT=100 COMMENT='支付订单表';

-- ----------------------------
-- 支付回调日志表
-- ----------------------------
DROP TABLE IF EXISTS `pay_notify_log`;
CREATE TABLE `pay_notify_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_no` varchar(64) NOT NULL COMMENT '商户订单号',
  `trade_no` varchar(64) DEFAULT NULL COMMENT '第三方交易号',
  `channel_code` varchar(32) NOT NULL COMMENT '支付渠道编码',
  `notify_type` varchar(16) NOT NULL COMMENT '通知类型（ASYNC异步/SYNC同步）',
  `notify_data` text NOT NULL COMMENT '通知数据',
  `process_status` tinyint NOT NULL DEFAULT 0 COMMENT '处理状态（0待处理 1处理成功 2处理失败）',
  `process_result` varchar(500) DEFAULT NULL COMMENT '处理结果',
  `notify_time` datetime NOT NULL COMMENT '通知时间',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_order_no` (`order_no`),
  KEY `idx_notify_time` (`notify_time`)
) ENGINE=InnoDB AUTO_INCREMENT=100 COMMENT='支付回调日志表';

-- ----------------------------
-- 支付退款表
-- ----------------------------
DROP TABLE IF EXISTS `pay_refund`;
CREATE TABLE `pay_refund` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `refund_no` varchar(64) NOT NULL COMMENT '退款单号',
  `order_no` varchar(64) NOT NULL COMMENT '原订单号',
  `trade_no` varchar(64) DEFAULT NULL COMMENT '第三方交易号',
  `channel_code` varchar(32) NOT NULL COMMENT '支付渠道编码',
  `refund_amount` bigint NOT NULL COMMENT '退款金额（分）',
  `reason` varchar(256) DEFAULT NULL COMMENT '退款原因',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '退款状态（0退款中 1退款成功 2退款失败）',
  `success_time` datetime DEFAULT NULL COMMENT '退款成功时间',
  `error_msg` varchar(500) DEFAULT NULL COMMENT '错误信息',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_refund_no` (`refund_no`),
  KEY `idx_order_no` (`order_no`)
) ENGINE=InnoDB AUTO_INCREMENT=100 COMMENT='支付退款表';
