package com.haohao.service.impl;

import com.haohao.entity.po.Notice;
import com.haohao.exception.BusinessException;
import com.haohao.mapper.NoticeMapper;
import com.haohao.entity.vo.PageVO;
import com.haohao.service.NoticeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NoticeServiceImpl implements NoticeService {

    private final NoticeMapper noticeMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishNotice(Long adminUserId, String title, String content, Integer type) {
        if (!StringUtils.hasText(title)) {
            throw new BusinessException("公告标题不能为空");
        }
        if (!StringUtils.hasText(content)) {
            throw new BusinessException("公告内容不能为空");
        }
        if (type == null) {
            type = 1; // 默认系统公告
        }
        Notice notice = new Notice();
        notice.setTitle(title.trim());
        notice.setContent(content.trim());
        notice.setType(type);
        notice.setStatus(1);
        notice.setCreateUserId(adminUserId);
        notice.setCreateTime(LocalDateTime.now());
        notice.setUpdateTime(LocalDateTime.now());
        noticeMapper.insert(notice);
        log.info("发布公告成功, noticeId: {}, adminId: {}", notice.getId(), adminUserId);
    }

    @Override
    public PageVO<Notice> listNotices(Integer pageNum, Integer pageSize, String keyword, Integer type) {
        // 简单分页查询，按创建时间倒序，支持标题/内容模糊
        int offset = (pageNum - 1) * pageSize;
        List<Notice> list = noticeMapper.selectPage(offset, pageSize, keyword, type);
        long total = noticeMapper.count(keyword, type);
        return new PageVO<>(pageNum, pageSize, total, list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateNotice(Long adminUserId, Long id, String title, String content, Integer status, Integer type) {
        Notice notice = noticeMapper.selectById(id);
        if (notice == null) {
            throw new BusinessException("公告不存在");
        }
        if (StringUtils.hasText(title)) {
            notice.setTitle(title.trim());
        }
        if (StringUtils.hasText(content)) {
            notice.setContent(content.trim());
        }
        if (status != null) {
            notice.setStatus(status);
        }
        if (type != null) {
            notice.setType(type);
        }
        notice.setUpdateTime(LocalDateTime.now());
        noticeMapper.update(notice);
        log.info("更新公告成功, noticeId: {}, adminId: {}", id, adminUserId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteNotice(Long id) {
        noticeMapper.delete(id);
    }
}

