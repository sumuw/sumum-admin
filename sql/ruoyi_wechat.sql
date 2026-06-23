-- =============================================
-- 微信小程序模块数据库脚本
-- =============================================

USE `sumum`;

-- ----------------------------
-- 微信小程序用户表
-- ----------------------------
DROP TABLE IF EXISTS `wx_user`;
CREATE TABLE `wx_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `openid` varchar(64) NOT NULL COMMENT '微信openid',
  `union_id` varchar(64) DEFAULT NULL COMMENT '微信unionid',
  `session_key` varchar(128) DEFAULT NULL COMMENT '会话密钥',
  `nickname` varchar(64) DEFAULT '' COMMENT '用户昵称',
  `avatar_url` varchar(500) DEFAULT '' COMMENT '头像URL',
  `phone` varchar(20) DEFAULT '' COMMENT '手机号',
  `gender` tinyint DEFAULT 0 COMMENT '性别（0未知 1男 2女）',
  `country` varchar(64) DEFAULT '' COMMENT '国家',
  `province` varchar(64) DEFAULT '' COMMENT '省份',
  `city` varchar(64) DEFAULT '' COMMENT '城市',
  `language` varchar(32) DEFAULT '' COMMENT '语言',
  `user_id` bigint DEFAULT NULL COMMENT '关联的系统用户ID',
  `status` tinyint DEFAULT 1 COMMENT '状态（0禁用 1正常）',
  `last_login_time` datetime DEFAULT NULL COMMENT '最后登录时间',
  `last_login_ip` varchar(64) DEFAULT '' COMMENT '最后登录IP',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_openid` (`openid`),
  KEY `idx_union_id` (`union_id`),
  KEY `idx_phone` (`phone`)
) ENGINE=InnoDB AUTO_INCREMENT=100 COMMENT='微信小程序用户表';

-- ----------------------------
-- 订阅消息模板表
-- ----------------------------
DROP TABLE IF EXISTS `wx_subscribe_template`;
CREATE TABLE `wx_subscribe_template` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `template_id` varchar(64) NOT NULL COMMENT '模板ID',
  `template_name` varchar(128) NOT NULL COMMENT '模板名称',
  `template_type` tinyint DEFAULT 1 COMMENT '模板类型（1一次性订阅 2长期订阅）',
  `content` varchar(500) DEFAULT '' COMMENT '模板内容说明',
  `example` text DEFAULT NULL COMMENT '示例数据JSON',
  `status` tinyint DEFAULT 1 COMMENT '状态（0禁用 1启用）',
  `remark` varchar(500) DEFAULT '' COMMENT '备注',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_template_id` (`template_id`)
) ENGINE=InnoDB AUTO_INCREMENT=100 COMMENT='订阅消息模板表';

-- ----------------------------
-- 订阅消息记录表
-- ----------------------------
DROP TABLE IF EXISTS `wx_subscribe_log`;
CREATE TABLE `wx_subscribe_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `openid` varchar(64) NOT NULL COMMENT '用户openid',
  `template_id` varchar(64) NOT NULL COMMENT '模板ID',
  `send_data` text NOT NULL COMMENT '发送数据JSON',
  `send_status` tinyint DEFAULT 0 COMMENT '发送状态（0待发送 1发送成功 2发送失败）',
  `error_code` int DEFAULT NULL COMMENT '错误码',
  `error_msg` varchar(255) DEFAULT '' COMMENT '错误信息',
  `send_time` datetime DEFAULT NULL COMMENT '发送时间',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_openid` (`openid`),
  KEY `idx_send_time` (`send_time`)
) ENGINE=InnoDB AUTO_INCREMENT=100 COMMENT='订阅消息发送记录表';

-- ----------------------------
-- 小程序码记录表
-- ----------------------------
DROP TABLE IF EXISTS `wx_qrcode`;
CREATE TABLE `wx_qrcode` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `scene` varchar(64) NOT NULL COMMENT '场景值',
  `page` varchar(255) DEFAULT '' COMMENT '小程序页面路径',
  `qrcode_url` varchar(500) DEFAULT '' COMMENT '二维码URL',
  `qrcode_data` longblob DEFAULT NULL COMMENT '二维码图片数据',
  `expire_time` datetime DEFAULT NULL COMMENT '过期时间',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_scene` (`scene`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=100 COMMENT='小程序码记录表';

-- 初始化订阅消息模板（示例）
INSERT INTO `wx_subscribe_template` VALUES (1, 'TEMPLATE_ID_1', '订单状态通知', 1, '订单编号、订单状态、提醒内容', '{"thing1":"订单编号","phrase2":"已发货","thing3":"您的包裹已发出，请注意查收"}', 1, '订单发货、签收等通知', NOW(), NULL);
INSERT INTO `wx_subscribe_template` VALUES (2, 'TEMPLATE_ID_2', '支付成功通知', 1, '商品名称、支付金额、支付时间', '{"thing1":"商品名称","amount2":"99.00元","time3":"2024-01-01 12:00:00"}', 1, '支付成功后通知', NOW(), NULL);
