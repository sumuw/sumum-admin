package com.sumum.common.excel.convert;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.sumum.common.excel.annotation.ExcelDictConvert;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Excel字典转换器
 * 实现字典值与字典标签的相互转换
 *
 * @author sumum
 */
@Slf4j
public class DictConvert implements Converter<String> {

    /** 字典缓存 */
    private static final Map<String, Map<String, String>> DICT_CACHE = new HashMap<>();

    @Override
    public Class<?> supportJavaTypeKey() {
        return String.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    /**
     * 读取时转换（Excel -> Java）
     * 将字典标签转换为字典值
     */
    @Override
    public String convertToJavaData(ReadCellData<?> cellData, ExcelContentProperty contentProperty,
                                    GlobalConfiguration globalConfiguration) throws Exception {
        String cellValue = cellData.getStringValue();
        if (StrUtil.isBlank(cellValue)) {
            return cellValue;
        }

        // 获取注解
        ExcelDictConvert dictConvert = getDictConvertAnnotation(contentProperty);
        if (dictConvert == null || !dictConvert.readConvert()) {
            return cellValue;
        }

        // 反向查找：标签 -> 值
        Map<String, String> dictMap = getDictMap(dictConvert.dictType());
        for (Map.Entry<String, String> entry : dictMap.entrySet()) {
            if (cellValue.equals(entry.getValue())) {
                return entry.getKey();
            }
        }

        return cellValue;
    }

    /**
     * 写入时转换（Java -> Excel）
     * 将字典值转换为字典标签
     */
    @Override
    public WriteCellData<String> convertToExcelData(String value, ExcelContentProperty contentProperty,
                                                    GlobalConfiguration globalConfiguration) throws Exception {
        if (StrUtil.isBlank(value)) {
            return new WriteCellData<>("");
        }

        // 获取注解
        ExcelDictConvert dictConvert = getDictConvertAnnotation(contentProperty);
        if (dictConvert == null) {
            return new WriteCellData<>(value);
        }

        // 处理多值情况
        String separator = dictConvert.separator();
        if (value.contains(separator)) {
            StringBuilder sb = new StringBuilder();
            String[] values = value.split(separator);
            Map<String, String> dictMap = getDictMap(dictConvert.dictType());
            for (int i = 0; i < values.length; i++) {
                if (i > 0) {
                    sb.append(separator);
                }
                String label = dictMap.get(values[i].trim());
                sb.append(label != null ? label : values[i]);
            }
            return new WriteCellData<>(sb.toString());
        }

        // 单值转换
        Map<String, String> dictMap = getDictMap(dictConvert.dictType());
        String label = dictMap.get(value);
        return new WriteCellData<>(label != null ? label : value);
    }

    /**
     * 获取字典转换注解
     */
    private ExcelDictConvert getDictConvertAnnotation(ExcelContentProperty contentProperty) {
        if (contentProperty == null || contentProperty.getField() == null) {
            return null;
        }
        return contentProperty.getField().getAnnotation(ExcelDictConvert.class);
    }

    /**
     * 获取字典Map（值 -> 标签）
     * 这里简化处理，实际项目中应从数据库或缓存获取
     */
    private Map<String, String> getDictMap(String dictType) {
        return DICT_CACHE.computeIfAbsent(dictType, key -> {
            // TODO: 从字典服务获取数据
            // 这里返回空Map，实际使用时需要注入DictService
            log.warn("字典类型 {} 未配置，返回空Map", dictType);
            return new HashMap<>();
        });
    }

    /**
     * 清除字典缓存
     */
    public static void clearCache() {
        DICT_CACHE.clear();
    }

    /**
     * 设置字典数据
     */
    public static void setDictData(String dictType, Map<String, String> dictMap) {
        DICT_CACHE.put(dictType, dictMap);
    }
}
