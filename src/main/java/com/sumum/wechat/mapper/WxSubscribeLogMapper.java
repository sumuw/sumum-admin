package com.sumum.wechat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sumum.wechat.domain.WxSubscribeLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订阅消息日志 Mapper
 *
 * @author sumum
 */
@Mapper
public interface WxSubscribeLogMapper extends BaseMapper<WxSubscribeLog> {
}
