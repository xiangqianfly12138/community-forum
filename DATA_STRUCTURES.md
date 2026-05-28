## 数据结构文档

本文件按模块整理了当前项目中主要的 DTO / VO / 实体字段，方便前后端对齐。

---

## 一、通用结构

### 1.1 `PageVO<T>`

| 字段名 | 类型 | 说明 |
|-------|------|------|
| `pageNum` | Integer | 当前页码 |
| `pageSize` | Integer | 每页数量 |
| `total` | Long | 总记录数 |
| `pages` | Integer | 总页数 |
| `list` | List\<T> | 数据列表 |

---

## 二、帖子相关

### 2.1 `PostCreateDTO`

| 字段名 | 类型 | 说明 |
|--------|------|------|
| `sectionId` | Long | 板块 ID（必填） |
| `title` | String | 帖子标题（必填，≤200 字） |
| `content` | String | 帖子内容（必填） |
| `coverImage` | String | 封面图片 URL |
| `status` | Integer | 状态：0 草稿，1 发布 |

### 2.2 `PostUpdateDTO`

| 字段名 | 类型 | 说明 |
|--------|------|------|
| `id` | Long | 帖子 ID（必填） |
| `sectionId` | Long | 板块 ID（可选修改） |
| `title` | String | 帖子标题（必填，≤200 字） |
| `content` | String | 帖子内容（必填） |
| `coverImage` | String | 封面图片 URL |

### 2.3 `PostQueryDTO`

| 字段名 | 类型 | 说明 |
|--------|------|------|
| `sectionId` | Long | 板块 ID |
| `userId` | Long | 作者 ID |
| `keyword` | String | 关键词（标题/内容） |
| `auditStatus` | Integer | 审核状态 |
| `status` | Integer | 状态 |
| `isTop` | Integer | 是否置顶：0/1 |
| `isEssence` | Integer | 是否精华：0/1 |
| `orderBy` | String | 排序字段 |
| `orderType` | String | 排序方式：asc/desc |
| `pageNum` | Integer | 页码，默认 1 |
| `pageSize` | Integer | 每页数量，默认 10 |
| `bypassCache` | Boolean | 是否绕过缓存（后台实时查询） |

### 2.4 `PostVO`（帖子详情）

| 字段名 | 类型 | 说明 |
|--------|------|------|
| `id` | Long | 帖子 ID |
| `sectionId` | Long | 板块 ID |
| `sectionName` | String | 板块名称 |
| `userId` | Long | 作者 ID |
| `username` | String | 作者用户名 |
| `nickname` | String | 作者昵称 |
| `avatar` | String | 作者头像 |
| `title` | String | 帖子标题 |
| `content` | String | 帖子内容（HTML） |
| `summary` | String | 内容摘要 |
| `coverImage` | String | 封面图片 |
| `viewCount` | Integer | 浏览量 |
| `likeCount` | Integer | 点赞数 |
| `commentCount` | Integer | 评论数 |
| `collectCount` | Integer | 收藏数 |
| `isTop` | Integer | 是否置顶 |
| `isEssence` | Integer | 是否精华 |
| `auditStatus` | Integer | 审核状态 |
| `status` | Integer | 状态 |
| `publishTime` | LocalDateTime | 发布时间 |
| `createTime` | LocalDateTime | 创建时间 |
| `liked` | Boolean | 当前用户是否已点赞 |
| `collected` | Boolean | 当前用户是否已收藏 |

### 2.5 `PostListVO`（帖子列表项）

| 字段名 | 类型 | 说明 |
|--------|------|------|
| `id` | Long | 帖子 ID |
| `sectionId` | Long | 板块 ID |
| `sectionName` | String | 板块名称 |
| `userId` | Long | 作者 ID |
| `username` | String | 作者用户名 |
| `nickname` | String | 作者昵称 |
| `avatar` | String | 作者头像 |
| `title` | String | 帖子标题 |
| `summary` | String | 摘要 |
| `coverImage` | String | 封面图片 |
| `viewCount` | Integer | 浏览量 |
| `likeCount` | Integer | 点赞数 |
| `commentCount` | Integer | 评论数 |
| `isTop` | Integer | 是否置顶 |
| `isEssence` | Integer | 是否精华 |
| `auditStatus` | Integer | 审核状态 |
| `collectCount` | Integer | 收藏数 |
| `liked` | Boolean | 当前用户是否已点赞 |
| `collected` | Boolean | 当前用户是否已收藏 |
| `publishTime` | LocalDateTime | 发布时间 |
| `createTime` | LocalDateTime | 创建时间 |

---

## 三、用户与菜单

### 3.1 `UserVO`

| 字段名 | 类型 | 说明 |
|--------|------|------|
| `id` | Long | 用户 ID |
| `username` | String | 用户名 |
| `nickname` | String | 昵称 |
| `email` | String | 邮箱 |
| `phone` | String | 手机号 |
| `avatar` | String | 头像 |
| `gender` | Integer | 性别 |
| `birthday` | LocalDate | 生日 |
| `signature` | String | 个性签名 |
| `status` | Integer | 状态 |
| `roles` | List\<String> | 角色标识（如 `ROLE_ADMIN`） |
| `permissions` | List\<String> | 权限标识列表 |
| `createTime` | LocalDateTime | 创建时间 |
| `followCount` | Long | 关注数 |
| `followerCount` | Long | 粉丝数 |
| `likeCount` | Long | 获赞数 |

### 3.2 `MenuVO`（用户菜单）

| 字段名 | 类型 | 说明 |
|--------|------|------|
| `id` | Long | 菜单 ID |
| `parentId` | Long | 父菜单 ID |
| `menuName` | String | 菜单名称 |
| `menuType` | String | 菜单类型 |
| `path` | String | 路由地址 |
| `component` | String | 组件路径 |
| `perms` | String | 权限标识 |
| `icon` | String | 菜单图标 |
| `sort` | Integer | 排序 |
| `children` | List\<MenuVO> | 子菜单 |

---

## 四、评论与互动

### 4.1 `CommentCreateDTO`

| 字段名 | 类型 | 说明 |
|--------|------|------|
| `postId` | Long | 帖子 ID（必填） |
| `parentId` | Long | 父评论 ID（一级评论为 0 或不填） |
| `replyUserId` | Long | 被回复用户 ID（回复评论时填写） |
| `content` | String | 评论内容（必填，≤1000 字） |

### 4.2 `CommentVO`

| 字段名 | 类型 | 说明 |
|--------|------|------|
| `id` | Long | 评论 ID |
| `postId` | Long | 帖子 ID |
| `postTitle` | String | 帖子标题 |
| `auditStatus` | Integer | 审核状态 |
| `userId` | Long | 评论用户 ID |
| `nickname` | String | 评论用户昵称 |
| `avatar` | String | 评论用户头像 |
| `parentId` | Long | 父评论 ID |
| `replyUserId` | Long | 被回复用户 ID |
| `replyNickname` | String | 被回复用户昵称 |
| `content` | String | 评论内容 |
| `likeCount` | Integer | 点赞数 |
| `ip` | String | 评论 IP |
| `ipLocation` | String | IP 归属地 |
| `createTime` | LocalDateTime | 创建时间 |
| `liked` | Boolean | 当前用户是否已点赞 |
| `replyCount` | Integer | 子评论数量 |
| `children` | List\<CommentVO> | 子评论列表（二级） |

---

## 五、通知与消息

### 5.1 `NotificationVO`

| 字段名 | 类型 | 说明 |
|--------|------|------|
| `id` | Long | 通知 ID |
| `type` | Integer | 通知类型：1 点赞，2 评论，3 回复，4 收藏，5 系统通知 |
| `typeName` | String | 通知类型名称 |
| `fromUserId` | Long | 触发用户 ID |
| `fromUserNickname` | String | 触发用户昵称 |
| `fromUserAvatar` | String | 触发用户头像 |
| `targetId` | Long | 关联内容 ID（帖子/评论） |
| `targetType` | Integer | 关联类型：1 帖子，2 评论 |
| `targetPostId` | Long | 关联帖子 ID（评论场景锚定帖子） |
| `targetPostTitle` | String | 关联帖子标题 |
| `targetParentId` | Long | 关联父评论 ID（用于展开） |
| `targetContent` | String | 关联评论内容等 |
| `content` | String | 通知文案 |
| `isRead` | Integer | 是否已读：0 未读，1 已读 |
| `createTime` | LocalDateTime | 创建时间 |
| `sendType` | Integer | 发送方式：1 广播，2 单发 |
| `targetUserId` | Long | 目标用户 ID（单发时） |
| `targetUserNickname` | String | 目标用户昵称（单发时） |

### 5.2 `AdminNotificationDTO`

| 字段名 | 类型 | 说明 |
|--------|------|------|
| `title` | String | 标题（可选） |
| `content` | String | 内容（必填） |
| `sendType` | Integer | 发送方式：1 广播（除超管），2 单发 |
| `targetUserId` | Long | 单发目标用户 ID（sendType=2 时必填） |

### 5.3 `PrivateMessageVO`

| 字段名 | 类型 | 说明 |
|--------|------|------|
| `id` | Long | 私信 ID |
| `fromUserId` | Long | 发送方 ID |
| `toUserId` | Long | 接收方 ID |
| `content` | String | 内容 |
| `isRead` | Integer | 是否已读 |
| `isDeleted` | Integer | 是否删除 |
| `isRecalled` | Integer | 是否撤回 |
| `createTime` | LocalDateTime | 创建时间 |

### 5.4 `SessionVO`（会话列表）

| 字段名 | 类型 | 说明 |
|--------|------|------|
| `friendId` | Long | 好友 ID |
| `friendNickname` | String | 好友昵称 |
| `friendAvatar` | String | 好友头像 |
| `lastContent` | String | 最近一条消息内容 |
| `lastTime` | LocalDateTime | 最近消息时间 |
| `unreadCount` | Long | 未读数量（对当前用户） |

### 5.5 `UnreadStat`

| 字段名 | 类型 | 说明 |
|--------|------|------|
| `friendId` | Long | 好友 ID |
| `unreadCount` | Long | 未读私信数量 |

---

## 六、板块与公告

### 6.1 `SectionVO`

| 字段名 | 类型 | 说明 |
|--------|------|------|
| `id` | Long | 板块 ID |
| `parentId` | Long | 父板块 ID |
| `sectionName` | String | 板块名称 |
| `description` | String | 描述 |
| `icon` | String | 图标 |
| `sort` | Integer | 排序 |
| `postCount` | Integer | 帖子数量 |
| `status` | Integer | 状态 |
| `children` | List\<SectionVO> | 子板块列表 |

### 6.2 `Notice`（公告实体）

| 字段名 | 类型 | 说明 |
|--------|------|------|
| `id` | Long | 公告 ID |
| `title` | String | 标题 |
| `content` | String | 内容 |
| `type` | Integer | 类型：1 系统公告，2 帖子公告 |
| `status` | Integer | 状态：1 启用，0 停用 |
| `createUserId` | Long | 创建人 ID |
| `createTime` | LocalDateTime | 创建时间 |
| `updateTime` | LocalDateTime | 更新时间 |

---

## 七、敏感词与审核

### 7.1 `SensitiveWord`

| 字段名 | 类型 | 说明 |
|--------|------|------|
| `id` | Long | 敏感词 ID |
| `word` | String | 敏感词 |
| `category` | String | 分类 |
| `level` | Integer | 严重等级：1 低，2 中，3 高 |
| `status` | Integer | 状态：0 禁用，1 启用 |
| `createTime` | LocalDateTime | 创建时间 |

### 7.2 `AuditRecordVO`

| 字段名 | 类型 | 说明 |
|--------|------|------|
| `id` | Long | 审核记录 ID |
| `targetId` | Long | 目标 ID |
| `targetType` | Integer | 目标类型：1 帖子，2 评论 |
| `targetTypeName` | String | 目标类型名称 |
| `targetContent` | String | 目标内容 |
| `targetTitle` | String | 目标标题（帖子时有） |
| `authorId` | Long | 作者 ID |
| `authorNickname` | String | 作者昵称 |
| `auditType` | Integer | 审核类型：1 自动，2 人工 |
| `auditTypeName` | String | 审核类型名称 |
| `auditUserId` | Long | 审核人 ID |
| `auditUserNickname` | String | 审核人昵称 |
| `auditStatus` | Integer | 审核结果：0 待审核，1 通过，2 不通过 |
| `auditStatusName` | String | 审核状态名称 |
| `auditRemark` | String | 审核备注 |
| `violationType` | String | 违规类型 |
| `createTime` | LocalDateTime | 创建时间 |

---

## 八、统计相关

### 8.1 `OverviewStatisticsVO`

| 字段名 | 类型 | 说明 |
|--------|------|------|
| `userStats` | UserStatisticsVO | 用户统计汇总 |
| `postStats` | PostStatisticsVO | 帖子统计汇总 |
| `todayData` | Map\<String, Long> | 今日数据（键值自定义） |
| `weekData` | Map\<String, Long> | 本周数据（键值自定义） |

### 8.2 `UserStatisticsVO`

| 字段名 | 类型 | 说明 |
|--------|------|------|
| `totalUsers` | Long | 总用户数 |
| `todayNewUsers` | Long | 今日新增 |
| `weekNewUsers` | Long | 本周新增 |
| `monthNewUsers` | Long | 本月新增 |
| `activeUsers` | Long | 近 7 天活跃用户数 |
| `disabledUsers` | Long | 禁用用户数 |

### 8.3 `PostStatisticsVO`

| 字段名 | 类型 | 说明 |
|--------|------|------|
| `totalPosts` | Long | 总帖子数 |
| `todayNewPosts` | Long | 今日新增 |
| `weekNewPosts` | Long | 本周新增 |
| `monthNewPosts` | Long | 本月新增 |
| `pendingPosts` | Long | 待审核帖子数 |
| `essencePosts` | Long | 精华帖数 |
| `topPosts` | Long | 置顶帖数 |
| `totalViews` | Long | 总浏览量 |
| `totalComments` | Long | 总评论数 |
| `totalLikes` | Long | 总点赞数 |

### 8.4 `SectionStatisticsVO`

| 字段名 | 类型 | 说明 |
|--------|------|------|
| `sectionId` | Long | 板块 ID |
| `sectionName` | String | 板块名称 |
| `postCount` | Long | 帖子数量 |
| `todayNewPosts` | Long | 今日新增帖子数 |
| `weekNewPosts` | Long | 本周新增帖子数 |
| `totalViews` | Long | 总浏览量 |
| `totalComments` | Long | 总评论数 |
| `totalLikes` | Long | 总点赞数 |

### 8.5 `TrendDataVO`

| 字段名 | 类型 | 说明 |
|--------|------|------|
| `date` | String | 日期（如 `2025-01-01`） |
| `count` | Long | 数量 |


