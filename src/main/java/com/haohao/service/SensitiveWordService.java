package com.haohao.service;

import com.haohao.entity.dto.SensitiveWordDTO;
import com.haohao.entity.po.SensitiveWord;

import java.util.List;

/**
 * 敏感词服务接口
 *
 * @author haohao
 */
public interface SensitiveWordService {

    /**
     * 检测内容是否包含敏感词
     *
     * @param content 内容
     * @return 检测到的敏感词列表
     */
    List<String> detectSensitiveWords(String content);

    /**
     * 将内容中的敏感词替换为指定掩码字符
     *
     * @param content 内容
     * @param mask    掩码字符，默认使用"*"
     * @return 替换后的内容
     */
    String replaceSensitiveWords(String content, String mask);

    /**
     * 刷新敏感词缓存
     */
    void refreshCache();

    /**
     * 获取所有敏感词
     *
     * @param status 状态（可为空）
     * @return 敏感词列表
     */
    List<SensitiveWord> getAllSensitiveWords(Integer status);

    /**
     * 添加敏感词
     *
     * @param dto 敏感词信息
     * @return 敏感词ID
     */
    Long addSensitiveWord(SensitiveWordDTO dto);

    /**
     * 更新敏感词
     *
     * @param dto 敏感词信息
     */
    void updateSensitiveWord(SensitiveWordDTO dto);

    /**
     * 删除敏感词
     *
     * @param id 敏感词ID
     */
    void deleteSensitiveWord(Long id);

    /**
     * 批量导入敏感词
     *
     * @param words 敏感词列表
     * @return 导入数量
     */
    int batchImport(List<SensitiveWordDTO> words);
}
