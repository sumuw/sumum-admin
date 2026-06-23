package com.sumum.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sumum.system.domain.SysDictData;
import com.sumum.system.domain.SysDictType;

import java.util.List;

/**
 * 字典 服务层
 *
 * @author sumum
 */
public interface ISysDictTypeService extends IService<SysDictType> {

    /**
     * 根据条件分页查询字典类型
     *
     * @param dictType 字典类型信息
     * @return 字典类型集合
     */
    List<SysDictType> selectDictTypeList(SysDictType dictType);

    /**
     * 根据字典类型查询字典数据
     *
     * @param dictType 字典类型
     * @return 字典数据集合
     */
    List<SysDictData> selectDictDataByType(String dictType);

    /**
     * 根据字典类型ID查询信息
     *
     * @param dictId 字典类型ID
     * @return 字典类型
     */
    SysDictType selectDictTypeById(Long dictId);

    /**
     * 根据字典类型查询信息
     *
     * @param dictType 字典类型
     * @return 字典类型
     */
    SysDictType selectDictTypeByType(String dictType);

    /**
     * 新增字典类型
     *
     * @param dictType 字典类型
     * @return 结果
     */
    int insertDictType(SysDictType dictType);

    /**
     * 修改字典类型
     *
     * @param dictType 字典类型
     * @return 结果
     */
    int updateDictType(SysDictType dictType);

    /**
     * 批量删除字典类型
     *
     * @param dictIds 需要删除的字典ID
     * @return 结果
     */
    int deleteDictTypeByIds(Long[] dictIds);
}
