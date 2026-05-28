package com.haohao.service;

import com.haohao.entity.dto.SectionCreateDTO;
import com.haohao.entity.dto.SectionUpdateDTO;
import com.haohao.entity.vo.SectionVO;

import java.util.List;

/**
 * 板块服务接口
 *
 * @author haohao
 */
public interface SectionService {

    /**
     * 创建板块
     *
     * @param userId    操作用户ID
     * @param createDTO 创建信息
     * @return 板块ID
     */
    Long createSection(Long userId, SectionCreateDTO createDTO);

    /**
     * 更新板块
     *
     * @param updateDTO 更新信息
     */
    void updateSection(SectionUpdateDTO updateDTO);

    /**
     * 删除板块
     *
     * @param sectionId 板块ID
     */
    void deleteSection(Long sectionId);

    /**
     * 获取板块详情
     *
     * @param sectionId 板块ID
     * @return 板块信息
     */
    SectionVO getSectionById(Long sectionId);

    /**
     * 获取板块列表
     *
     * @param status 状态（可为空，查询全部）
     * @return 板块列表
     */
    List<SectionVO> getSectionList(Integer status);

    /**
     * 获取板块树形结构
     *
     * @return 板块树
     */
    List<SectionVO> getSectionTree();
}
