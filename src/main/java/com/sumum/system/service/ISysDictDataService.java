package com.sumum.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sumum.system.domain.SysDictData;

import java.util.List;

/**
 * 字典数据 服务层
 *
 * @author sumum
 */
public interface ISysDictDataService extends IService<SysDictData> {

    /**
     * 根据字典类型查询字典数据
     *
     * @param dictType 字典类型
     * @return 字典数据集合
     */
    List<SysDictData> selectDictDataByType(String dictType);

    /**
     * 根据字典数据ID查询信息
     *
     * @param dictCode 字典数据ID
     * @return 字典数据
     */
    SysDictData selectDictDataById(Long dictCode);

    /**
     * 新增字典数据
     *
     * @param data 字典数据
     * @return 结果
     */
    int insertDictData(SysDictData data);

    /**
     * 修改字典数据
     *
     * @param data 字典数据
     * @return 结果
     */
    int updateDictData(SysDictData data);

    /**
     * 批量删除字典数据
     *
     * @param dictCodes 需要删除的字典编码
     * @return 结果
     */
    int deleteDictDataByIds(Long[] dictCodes);
}
