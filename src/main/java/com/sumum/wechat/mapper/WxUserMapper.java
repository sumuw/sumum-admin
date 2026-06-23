package com.sumum.wechat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sumum.wechat.domain.WxUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 微信用户 Mapper
 *
 * @author sumum
 */
@Mapper
public interface WxUserMapper extends BaseMapper<WxUser> {
}
