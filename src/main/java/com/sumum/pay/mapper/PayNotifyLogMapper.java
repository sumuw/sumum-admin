package com.sumum.pay.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sumum.pay.domain.PayNotifyLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 支付回调日志 Mapper
 *
 * @author sumum
 */
@Mapper
public interface PayNotifyLogMapper extends BaseMapper<PayNotifyLog> {
}
