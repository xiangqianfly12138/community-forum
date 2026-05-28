package com.haohao.service.impl;

import com.haohao.common.Constants;
import com.haohao.entity.dto.SensitiveWordDTO;
import com.haohao.entity.po.SensitiveWord;
import com.haohao.exception.BusinessException;
import com.haohao.mapper.SensitiveWordMapper;
import com.haohao.service.SensitiveWordService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 敏感词服务实现类
 * 使用DFA算法（确定有限状态自动机）实现敏感词过滤
 *
 * @author haohao
 */
@Slf4j
@Service
@RequiredArgsConstructor
@SuppressWarnings({"unchecked", "DataFlowIssue"})
public class SensitiveWordServiceImpl implements SensitiveWordService {

    private final SensitiveWordMapper sensitiveWordMapper;

    /**
     * 敏感词字典树（DFA算法）
     */
    private final Map<Character, Object> sensitiveWordMap = new HashMap<>();

    /**
     * 初始化敏感词库
     */
    @PostConstruct
    public void init() {
        refreshCache();
    }

    /**
     * 检测内容中的敏感词
     * @param content 内容
     * @return
     */
    @Override
    public List<String> detectSensitiveWords(String content) {
        if (content == null || content.isEmpty()) {
            return Collections.emptyList();
        }

        List<String> detectedWords = new ArrayList<>();
        int length = content.length();

        for (int i = 0; i < length; i++) {
            int matchLength = checkSensitiveWord(content, i);
            if (matchLength > 0) {
                String word = content.substring(i, i + matchLength);
                detectedWords.add(word);
                i += matchLength - 1; // 跳过已匹配的字符
            }
        }

        return detectedWords;
    }

    @Override
    public String replaceSensitiveWords(String content, String mask) {
        if (content == null || content.isEmpty()) {
            return content;
        }
        String maskChar = (mask == null || mask.isEmpty()) ? "*" : mask;
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < content.length()) {
            int matchLength = checkSensitiveWord(content, i);
            if (matchLength > 0) {
                sb.append(maskChar.repeat(matchLength));
                i += matchLength;
            } else {
                sb.append(content.charAt(i));
                i++;
            }
        }
        return sb.toString();
    }

    @Override
    public void refreshCache() {
        sensitiveWordMap.clear();
        List<SensitiveWord> words = sensitiveWordMapper.selectAllEnabled();
        for (SensitiveWord word : words) {
            addWordToMap(word.getWord());
        }
        log.info("敏感词库刷新完成，共加载{}个敏感词", words.size());
    }

    @Override
    public List<SensitiveWord> getAllSensitiveWords(Integer status) {
        return sensitiveWordMapper.selectAll(status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @SuppressWarnings("DataFlowIssue")
    public Long addSensitiveWord(SensitiveWordDTO dto) {
        SensitiveWord sensitiveWord = new SensitiveWord();
        BeanUtils.copyProperties(Objects.requireNonNull(dto), sensitiveWord);
        sensitiveWord.setStatus(dto.getStatus() != null ? dto.getStatus() : Constants.STATUS_NORMAL);

        sensitiveWordMapper.insert(sensitiveWord);

        // 如果是启用状态，刷新缓存
        if (Constants.STATUS_NORMAL.equals(sensitiveWord.getStatus())) {
            addWordToMap(sensitiveWord.getWord());
        }

        log.info("添加敏感词成功: {}", sensitiveWord.getWord());
        return sensitiveWord.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @SuppressWarnings("DataFlowIssue")
    public void updateSensitiveWord(SensitiveWordDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException("敏感词ID不能为空");
        }

        SensitiveWord existWord = sensitiveWordMapper.selectById(dto.getId());
        if (existWord == null) {
            throw new BusinessException("敏感词不存在");
        }

        SensitiveWord sensitiveWord = new SensitiveWord();
        BeanUtils.copyProperties(Objects.requireNonNull(dto), sensitiveWord);

        sensitiveWordMapper.updateById(sensitiveWord);

        // 刷新缓存
        refreshCache();

        log.info("更新敏感词成功: {}", dto.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSensitiveWord(Long id) {
        SensitiveWord sensitiveWord = sensitiveWordMapper.selectById(id);
        if (sensitiveWord == null) {
            throw new BusinessException("敏感词不存在");
        }

        sensitiveWordMapper.deleteById(id);

        // 刷新缓存
        refreshCache();

        log.info("删除敏感词成功: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @SuppressWarnings("DataFlowIssue")
    public int batchImport(List<SensitiveWordDTO> words) {
        if (words == null || words.isEmpty()) {
            return 0;
        }

        List<SensitiveWord> list = words.stream().map(dto -> {
            SensitiveWord word = new SensitiveWord();
            BeanUtils.copyProperties(Objects.requireNonNull(dto), word);
            word.setStatus(dto.getStatus() != null ? dto.getStatus() : Constants.STATUS_NORMAL);
            return word;
        }).collect(Collectors.toList());

        int count = sensitiveWordMapper.batchInsert(list);

        // 刷新缓存
        refreshCache();

        log.info("批量导入敏感词成功，共{}条", count);
        return count;
    }

    /**
     * 检查从指定位置开始是否包含敏感词
     *
     * @param content 内容
     * @param start   起始位置
     * @return 匹配的敏感词长度，0表示未匹配
     */
    private int checkSensitiveWord(String content, int start) {
        int matchLength = 0;
        Map<Character, Object> currentMap = sensitiveWordMap;

        for (int i = start; i < content.length(); i++) {
            char c = content.charAt(i);
            Object wordMap = currentMap.get(c);

            if (wordMap != null) {
                matchLength++;
                currentMap = (Map<Character, Object>) wordMap;

                // 检查是否到达敏感词末尾
                if (currentMap.containsKey(null)) {
                    return matchLength;
                }
            } else {
                break;
            }
        }

        return 0;
    }

    /**
     * 将敏感词加入到字典树中
     *
     * @param word 敏感词
     */
    private void addWordToMap(String word) {
        if (word == null || word.isEmpty()) {
            return;
        }

        Map<Character, Object> currentMap = sensitiveWordMap;

        for (int i = 0; i < word.length(); i++) {
            char c = word.charAt(i);
            Object tempMap = currentMap.get(c);

            if (tempMap == null) {
                tempMap = new HashMap<Character, Object>();
                currentMap.put(c, tempMap);
            }

            currentMap = (Map<Character, Object>) tempMap;

            // 最后一个字符，标记为敏感词结尾
            if (i == word.length() - 1) {
                currentMap.put(null, null);
            }
        }
    }
}
