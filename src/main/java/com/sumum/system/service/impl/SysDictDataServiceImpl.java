package com.sumum.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sumum.system.domain.SysDictData;
import com.sumum.system.mapper.SysDictDataMapper;
import com.sumum.system.service.ISysDictDataService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * 字典数据 服务实现
 *
 * @author sumum
 */
@Service
public class SysDictDataServiceImpl extends ServiceImpl<SysDictDataMapper, SysDictData> implements ISysDictDataService {

    @Override
    public List<SysDictData> selectDictDataByType(String dictType) {
        LambdaQueryWrapper<SysDictData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDictData::getDictType, dictType);
        wrapper.eq(SysDictData::getStatus, "0");
        wrapper.orderByAsc(SysDictData::getDictSort);
        return list(wrapper);
    }

    @Override
    public SysDictData selectDictDataById(Long dictCode) {
        return getById(dictCode);
    }

    @Override
    public int insertDictData(SysDictData data) {
        data.setCreateTime(LocalDateTime.now());
        return save(data) ? 1 : 0;
    }

    @Override
    public int updateDictData(SysDictData data) {
        data.setUpdateTime(LocalDateTime.now());
        return updateById(data) ? 1 : 0;
    }

    @Override
    public int deleteDictDataByIds(Long[] dictCodes) {
        return removeByIds(Arrays.asList(dictCodes)) ? 1 : 0;
    }
}
