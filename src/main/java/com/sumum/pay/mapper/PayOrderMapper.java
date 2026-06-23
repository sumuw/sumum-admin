package com.sumum.pay.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sumum.pay.domain.PayOrder;
import org.apache.ibatis.annotations.Mapper;

/**
 * 支付订单 Mapper
 *
 * @author sumum
 */
@Mapper
public interface PayOrderMapper extends BaseMapper<PayOrder> {
}
