package com.haohao.service.impl;

import com.haohao.CommunityForumApplication;
import com.haohao.common.ResultCode;
import com.haohao.common.CacheConstants;
import com.haohao.entity.dto.SectionCreateDTO;
import com.haohao.entity.dto.SectionUpdateDTO;
import com.haohao.entity.po.ForumSection;
import com.haohao.entity.vo.SectionVO;
import com.haohao.exception.BusinessException;
import com.haohao.mapper.ForumSectionMapper;
import com.haohao.service.SectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 板块服务实现类
 *
 * @author haohao
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SectionServiceImpl implements SectionService {

    private final ForumSectionMapper sectionMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createSection(Long userId, SectionCreateDTO createDTO) {
        // 如果有父板块，检查父板块是否存在
        if (createDTO.getParentId() != null && createDTO.getParentId() > 0) {
            ForumSection parent = sectionMapper.selectById(createDTO.getParentId());
            if (parent == null) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "父板块不存在");
            }
        }

        // 创建板块
        ForumSection section = new ForumSection();
        section.setParentId(createDTO.getParentId() != null ? createDTO.getParentId() : 0L);
        section.setSectionName(createDTO.getSectionName());
        section.setDescription(createDTO.getDescription());
        section.setIcon(createDTO.getIcon());
        section.setSort(createDTO.getSort() != null ? createDTO.getSort() : 0);
        section.setPostCount(0);
        section.setStatus(createDTO.getStatus() != null ? createDTO.getStatus() : 1);
        section.setCreateBy(userId);
        section.setCreateTime(LocalDateTime.now());
        section.setUpdateTime(LocalDateTime.now());
        section.setDeleted(0);

        sectionMapper.insert(section);
        log.info("创建板块成功: {}", section.getId());
        clearSectionCache();
        return section.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSection(SectionUpdateDTO updateDTO) {
        // 检查板块是否存在
        ForumSection section = sectionMapper.selectById(updateDTO.getId());
        if (section == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "板块不存在");
        }

        // 如果修改了父板块，检查父板块是否存在
        if (updateDTO.getParentId() != null && updateDTO.getParentId() > 0) {
            // 不能设置自己为父板块
            if (updateDTO.getParentId().equals(updateDTO.getId())) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "不能设置自己为父板块");
            }
            ForumSection parent = sectionMapper.selectById(updateDTO.getParentId());
            if (parent == null) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "父板块不存在");
            }
        }

        // 更新板块
        ForumSection update = new ForumSection();
        update.setId(updateDTO.getId());
        update.setParentId(updateDTO.getParentId());
        update.setSectionName(updateDTO.getSectionName());
        update.setDescription(updateDTO.getDescription());
        update.setIcon(updateDTO.getIcon());
        update.setSort(updateDTO.getSort());
        update.setStatus(updateDTO.getStatus());
        update.setUpdateTime(LocalDateTime.now());

        sectionMapper.updateById(update);
        log.info("更新板块成功: {}", updateDTO.getId());
        clearSectionCache();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSection(Long sectionId) {
        // 检查板块是否存在
        ForumSection section = sectionMapper.selectById(sectionId);
        if (section == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "板块不存在");
        }

        // 检查是否有子板块
        List<SectionVO> children = sectionMapper.selectList(null);
        boolean hasChildren = children.stream()
                .anyMatch(s -> sectionId.equals(s.getParentId()));
        if (hasChildren) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "该板块下有子板块，无法删除");
        }

        // 检查是否有帖子
        if (section.getPostCount() != null && section.getPostCount() > 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "该板块下有帖子，无法删除");
        }

        sectionMapper.deleteById(sectionId);
        log.info("删除板块成功: {}", sectionId);
        clearSectionCache();
    }

    @Override
    public SectionVO getSectionById(Long sectionId) {
        ForumSection section = sectionMapper.selectById(sectionId);
        if (section == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "板块不存在");
        }

        SectionVO vo = new SectionVO();
        BeanUtils.copyProperties(section, vo);
        return vo;
    }

    @Override
    public List<SectionVO> getSectionList(Integer status) {
        String key = CacheConstants.SECTION_LIST_KEY + (status == null ? "all" : status);
        @SuppressWarnings("unchecked")
        List<SectionVO> cached = CommunityForumApplication.CacheHelper.getValue(redisTemplate, key, List.class);
        if (cached != null) {
            return cached;
        }
        List<SectionVO> list = sectionMapper.selectList(status);
        CommunityForumApplication.CacheHelper.setValue(redisTemplate, key, list, CacheConstants.SECTION_TTL, 30);
        return list;
    }

    @Override
    public List<SectionVO> getSectionTree() {
        @SuppressWarnings("unchecked")
        List<SectionVO> cached = CommunityForumApplication.CacheHelper.getValue(redisTemplate, CacheConstants.SECTION_TREE_KEY, List.class);
        if (cached != null) {
            return cached;
        }
        // 查询所有启用的板块
        List<SectionVO> allSections = sectionMapper.selectList(1);

        // 按父ID分组
        Map<Long, List<SectionVO>> parentMap = allSections.stream()
                .collect(Collectors.groupingBy(s -> s.getParentId() != null ? s.getParentId() : 0L));

        // 构建树形结构
        List<SectionVO> tree = new ArrayList<>();
        for (SectionVO section : allSections) {
            if (section.getParentId() == null || section.getParentId() == 0) {
                // 顶级板块
                section.setChildren(buildChildren(section.getId(), parentMap));
                tree.add(section);
            }
        }

        CommunityForumApplication.CacheHelper.setValue(redisTemplate, CacheConstants.SECTION_TREE_KEY, tree, CacheConstants.SECTION_TTL, 30);
        return tree;
    }

    /**
     * 递归构建子板块
     */
    private List<SectionVO> buildChildren(Long parentId, Map<Long, List<SectionVO>> parentMap) {
        List<SectionVO> children = parentMap.get(parentId);
        if (children == null || children.isEmpty()) {
            return null;
        }

        for (SectionVO child : children) {
            child.setChildren(buildChildren(child.getId(), parentMap));
        }
        return children;
    }

    private void clearSectionCache() {
        var keys = redisTemplate.keys(CacheConstants.SECTION_LIST_KEY + "*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
        redisTemplate.delete(CacheConstants.SECTION_TREE_KEY);
    }
}
