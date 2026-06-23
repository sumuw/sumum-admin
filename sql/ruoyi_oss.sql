-- =============================================
-- 阿里云OSS模块数据库脚本
-- =============================================

USE `sumum`;

-- ----------------------------
-- OSS配置表
-- ----------------------------
DROP TABLE IF EXISTS `sys_oss_config`;
CREATE TABLE `sys_oss_config` (
  `oss_id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `config_key` varchar(64) NOT NULL COMMENT '配置key',
  `access_key_id` varchar(255) DEFAULT '' COMMENT 'accessKey',
  `access_key_secret` varchar(255) DEFAULT '' COMMENT '秘钥',
  `bucket_name` varchar(255) DEFAULT '' COMMENT '桶名称',
  `prefix` varchar(255) DEFAULT '' COMMENT '前缀',
  `endpoint` varchar(255) DEFAULT '' COMMENT '访问站点',
  `domain` varchar(255) DEFAULT '' COMMENT '自定义域名',
  `is_https` char(1) DEFAULT 'N' COMMENT '是否https（Y是 N否）',
  `region` varchar(255) DEFAULT '' COMMENT '域',
  `access_policy` char(1) DEFAULT '1' COMMENT '存储桶权限（0private 1public 2custom）',
  `status` char(1) DEFAULT '1' COMMENT '是否默认（0是 1否）',
  `config_mode` varchar(16) DEFAULT 'FILE' COMMENT '配置模式（DB数据库/FILE配置文件）',
  `remark` varchar(500) DEFAULT '' COMMENT '备注',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`oss_id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB AUTO_INCREMENT=100 COMMENT='OSS配置表';

-- 初始化OSS配置
INSERT INTO `sys_oss_config` VALUES (1, 'aliyun', '', '', '', '', 'oss-cn-hangzhou.aliyuncs.com', '', 'N', '', '1', '0', 'FILE', '阿里云', 'admin', NOW(), '', NULL);
INSERT INTO `sys_oss_config` VALUES (2, 'qcloud', '', '', '', '', 'cos.ap-guangzhou.myqcloud.com', '', 'N', '', '1', '1', 'FILE', '腾讯云', 'admin', NOW(), '', NULL);
INSERT INTO `sys_oss_config` VALUES (3, 'minio', '', '', '', '', 'http://localhost:9000', '', 'N', '', '1', '1', 'FILE', 'MinIO', 'admin', NOW(), '', NULL);

-- ----------------------------
-- 文件上传记录表
-- ----------------------------
DROP TABLE IF EXISTS `sys_oss`;
CREATE TABLE `sys_oss` (
  `oss_id` bigint NOT NULL AUTO_INCREMENT COMMENT '对象存储主键',
  `file_name` varchar(255) NOT NULL COMMENT '文件名',
  `original_name` varchar(255) NOT NULL COMMENT '原名',
  `file_suffix` varchar(10) NOT NULL COMMENT '文件后缀名',
  `file_size` bigint DEFAULT 0 COMMENT '文件大小（字节）',
  `file_url` varchar(500) NOT NULL COMMENT '文件路径/URL',
  `bucket_name` varchar(255) DEFAULT '' COMMENT '桶名称',
  `storage_type` varchar(32) DEFAULT 'aliyun' COMMENT '存储类型（aliyun/qcloud/minio/local）',
  `service_name` varchar(100) DEFAULT '' COMMENT '服务名称',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`oss_id`)
) ENGINE=InnoDB AUTO_INCREMENT=100 COMMENT='文件上传记录表';
