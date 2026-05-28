package com.haohao.service;

import com.haohao.entity.po.Notice;
import com.haohao.entity.vo.PageVO;

public interface NoticeService {

    /**
     * 发布公告
     *
     * @param adminUserId 管理员ID
     * @param title       标题
     * @param content     内容
     */
    void publishNotice(Long adminUserId, String title, String content, Integer type);

    /**
     * 公告列表
     */
    PageVO<Notice> listNotices(Integer pageNum, Integer pageSize, String keyword, Integer type);

    /**
     * 更新公告
     */
    void updateNotice(Long adminUserId, Long id, String title, String content, Integer status, Integer type);

    /**
     * 删除公告
     */
    void deleteNotice(Long id);
}

