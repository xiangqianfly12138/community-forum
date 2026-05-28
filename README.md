## 社区论坛管理系统接口文档

基于 SpringBoot + Vue3 的前后端分离社区论坛管理系统。本文件为当前实现对应的后端接口说明，覆盖 `admin-frontend` 与 `home-frontend` 所用全部 API。

---

### 总说明

- **服务基础路径**：后端统一以 `/api` 作为网关前缀（前端 `request` 已配置），下文接口路径均为**后端 Controller 上的原始路径**，实际调用时为：`/api + 接口路径`。  
  - 例如：文档里的 `GET /posts`，前端实际请求为 `GET /api/posts`。
- **统一返回结构**：所有接口返回 `Result<T>`：
  - **字段**：
    - `code`：业务状态码，`0` 表示成功
    - `msg`：提示信息
    - `data`：业务数据
- **鉴权**：
  - 未标注说明的接口默认需登录（基于 JWT），登录后通过 `@AuthenticationPrincipal LoginUser` 获取当前用户。
  - 标有 `@PreAuthorize` 的接口为**后台管理权限**。

---

## 一、认证与用户模块

### 1.1 认证

- **用户注册**
  - **接口**：`POST /auth/register`
  - **说明**：用户注册
  - **请求体**：`RegisterDTO`
  - **响应**：`Result<Void>`

- **用户登录**
  - **接口**：`POST /auth/login`
  - **说明**：用户登录，返回 token 等信息
  - **请求体**：`LoginDTO`
  - **响应**：`Result<LoginVO>`

- **刷新 Token**
  - **接口**：`POST /auth/refresh`
  - **说明**：使用 `refreshToken` 换新 `accessToken`
  - **查询参数**：`refreshToken` 字符串
  - **响应**：`Result<LoginVO>`

- **用户登出**
  - **接口**：`POST /user/logout`
  - **说明**：注销当前登录用户
  - **响应**：`Result<Void>`

### 1.2 用户信息（前台）

- **获取当前用户信息**
  - **接口**：`GET /user/info`
  - **说明**：获取当前登录用户信息
  - **响应**：`Result<UserVO>`

- **更新当前用户基础信息（昵称、头像等）**
  - **接口**：`PUT /user/info`
  - **请求体**：`UserUpdateDTO`
  - **响应**：`Result<Void>`

- **更新个人资料（个性签名等）**
  - **接口**：`PUT /user/profile`
  - **请求体**：`UserProfileUpdateDTO`
  - **响应**：`Result<Void>`

- **获取个人主页用户信息**
  - **接口**：`GET /user/profile/{userId}`
  - **路径参数**：`userId` 用户 ID
  - **响应**：`Result<UserVO>`

- **修改密码**
  - **接口**：`PUT /user/password`
  - **请求体**：`PasswordDTO`
  - **响应**：`Result<Void>`

### 1.3 用户关系 / 关注

- **关注用户**
  - **接口**：`POST /user/follow/{targetUserId}`
  - **路径参数**：`targetUserId`
  - **响应**：`Result<Void>`

- **取消关注**
  - **接口**：`DELETE /user/follow/{targetUserId}`
  - **响应**：`Result<Void>`

- **查询是否已关注**
  - **接口**：`GET /user/follow/{targetUserId}/status`
  - **响应**：`Result<Boolean>`

- **获取互相关注好友列表**
  - **接口**：`GET /user/friends`
  - **响应**：`Result<List<UserVO>>`

- **当前用户的关注列表（分页，仅本人可见）**
  - **接口**：`GET /user/profile/{userId}/followings`
  - **查询参数**：`pageNum`（默认 1）、`pageSize`（默认 10）
  - **响应**：`Result<PageVO<UserVO>>`

- **当前用户的粉丝列表（分页，仅本人可见）**
  - **接口**：`GET /user/profile/{userId}/followers`
  - **参数同上**
  - **响应**：`Result<PageVO<UserVO>>`

### 1.4 个人主页数据

- **用户帖子列表（个人主页）**
  - **接口**：`GET /user/profile/{userId}/posts`
  - **查询参数**：`pageNum`、`pageSize`
  - **响应**：`Result<PageVO<PostListVO>>`

- **用户收藏列表（个人主页）**
  - **接口**：`GET /user/profile/{userId}/collections`
  - **查询参数**：`pageNum`、`pageSize`
  - **响应**：`Result<PageVO<PostListVO>>`

- **用户评论列表（个人主页）**
  - **接口**：`GET /user/profile/{userId}/comments`
  - **查询参数**：`pageNum`、`pageSize`
  - **响应**：`Result<PageVO<CommentVO>>`

### 1.5 菜单 / 权限（前台/后台共用）

- **获取当前用户菜单（用于 admin-frontend 左侧菜单）**
  - **接口**：`GET /user/menus`
  - **说明**：根据当前用户角色返回菜单树
  - **响应**：`Result<List<MenuVO>>`

---

## 二、帖子模块

### 2.1 前台帖子接口

- **创建帖子**
  - **接口**：`POST /post`
  - **请求体**：`PostCreateDTO`（标题、内容、板块 ID 等）
  - **响应**：`Result<Long>`（新帖子 ID）

- **更新帖子**
  - **接口**：`PUT /post`
  - **说明**：只能编辑自己的帖子
  - **请求体**：`PostUpdateDTO`
  - **响应**：`Result<Void>`

- **删除帖子**
  - **接口**：`DELETE /post/{postId}`
  - **说明**：删除本人帖子
  - **响应**：`Result<Void>`

- **获取帖子详情**
  - **接口**：`GET /post/{postId}`
  - **说明**：返回 `PostVO`，同时内部会自增浏览量
  - **响应**：`Result<PostVO>`

- **分页查询帖子列表（首页 / 搜索）**
  - **接口**：`GET /posts`
  - **说明**：默认只查已发布且审核通过的帖子
  - **查询参数**（`PostQueryDTO` 中常用字段）：
    - `pageNum`、`pageSize`
    - `sectionId` / `subSectionId`
    - `keyword`
    - `status`（不传默认 1）
    - `auditStatus`（不传默认 1）
  - **响应**：`Result<PageVO<PostListVO>>`

- **获取当前用户的帖子列表（“我的帖子”）**
  - **接口**：`GET /user/posts`
  - **查询参数**：`status`（可选）
  - **响应**：`Result<List<PostListVO>>`

- **获取指定用户的帖子列表（公开）**
  - **接口**：`GET /user/{userId}/posts`
  - **说明**：只返回已发布的帖子
  - **响应**：`Result<List<PostListVO>>`

- **获取关注用户的帖子（动态流）**
  - **接口**：`GET /posts/following`
  - **查询参数**：`pageNum`（默认 1）、`pageSize`（默认 10）
  - **响应**：`Result<PageVO<PostListVO>>`

### 2.2 点赞 / 收藏（帖子）

> 这些接口在 `CommentController` 中实现。

- **点赞 / 取消点赞帖子**
  - **接口**：`POST /post/{postId}/like`
  - **响应**：`Result<Boolean>`（操作后是否为“已点赞”状态）

- **查询是否已点赞帖子**
  - **接口**：`GET /post/{postId}/liked`
  - **响应**：`Result<Boolean>`

- **收藏 / 取消收藏帖子**
  - **接口**：`POST /post/{postId}/collect`
  - **响应**：`Result<Boolean>`（操作后是否为“已收藏”）

- **查询是否已收藏帖子**
  - **接口**：`GET /post/{postId}/collected`
  - **响应**：`Result<Boolean>`

- **获取我的收藏帖子列表**
  - **接口**：`GET /user/collects`
  - **响应**：`Result<List<PostListVO>>`

### 2.3 后台帖子管理（admin-frontend）

- **管理员查询帖子列表（含未审核）**
  - **接口**：`GET /admin/posts`
  - **权限**：`ROLE_ADMIN` 或 `ROLE_MODERATOR`
  - **说明**：与 `PostQueryDTO` 一致（支持关键字、状态、审核状态等），**不走缓存，实时查询**
  - **响应**：`Result<PageVO<PostListVO>>`

- **设置帖子置顶状态**
  - **接口**：`PUT /admin/post/{postId}/top`
  - **查询参数**：`isTop`：0 否 / 1 是
  - **响应**：`Result<Void>`

- **设置帖子精华状态**
  - **接口**：`PUT /admin/post/{postId}/essence`
  - **查询参数**：`isEssence`：0 否 / 1 是
  - **响应**：`Result<Void>`

- **审核帖子（快捷入口）**
  - **接口**：`PUT /admin/post/{postId}/audit`
  - **查询参数**：
    - `auditStatus`：1 通过 / 2 不通过
    - `auditRemark`：审核备注（可空）
  - **响应**：`Result<Void>`

---

## 三、评论与互动模块

### 3.1 评论（前台）

- **发表评论 / 回复**
  - **接口**：`POST /comment`
  - **请求体**：`CommentCreateDTO`（包含 `postId`、`content`、`parentId`、`replyUserId` 等）
  - **说明**：
    - 顶级评论：`parentId` 为空或 0
    - 子评论：`parentId` 为顶级评论 ID，`replyUserId` 为被回复用户 ID
  - **响应**：`Result<Long>`（评论 ID）

- **删除评论（本人）**
  - **接口**：`DELETE /comment/{commentId}`
  - **响应**：`Result<Void>`

- **获取帖子评论列表（分页，顶级评论）**
  - **接口**：`GET /post/{postId}/comments`
  - **查询参数**：`pageNum`（默认 1）、`pageSize`（默认 10）
  - **响应**：`Result<PageVO<CommentVO>>`

- **获取子评论列表（分页）**
  - **接口**：`GET /comment/{commentId}/replies`
  - **查询参数**：`pageNum`（默认 1）、`pageSize`（默认 5）
  - **响应**：`Result<PageVO<CommentVO>>`

- **获取我的评论列表**
  - **接口**：`GET /user/comments`
  - **响应**：`Result<List<CommentVO>>`

### 3.2 点赞（评论）

- **点赞 / 取消点赞评论**
  - **接口**：`POST /comment/{commentId}/like`
  - **响应**：`Result<Boolean>`

### 3.3 后台评论管理

- **管理员获取评论列表**
  - **接口**：`GET /admin/comments`
  - **权限**：`ADMIN` / `MODERATOR`
  - **查询参数**：
    - `keyword`：搜索关键字
    - `auditStatus`：审核状态
    - `pageNum`、`pageSize`
  - **响应**：`Result<PageVO<CommentVO>>`

- **管理员删除评论**
  - **接口**：`DELETE /admin/comment/{commentId}`
  - **响应**：`Result<Void>`

---

## 四、通知模块（评论、点赞、系统通知）

### 4.1 用户通知（home-frontend 使用）

> `NotificationController`，基础路径：`/notification`

- **获取用户通知列表**
  - **接口**：`GET /notification/list`
  - **查询参数**：
    - `isRead`：0 未读 / 1 已读（可选）
    - `pageNum`（默认 1）
    - `pageSize`（默认 50）
  - **响应**：`Result<List<NotificationVO>>`

- **获取未读通知数量**
  - **接口**：`GET /notification/unread-count`
  - **响应**：`Result<Long>`

- **标记单条通知为已读**
  - **接口**：`PUT /notification/{id}/read`
  - **响应**：`Result<Void>`

- **标记全部通知为已读**
  - **接口**：`PUT /notification/read-all`
  - **响应**：`Result<Void>`

- **删除通知**
  - **接口**：`DELETE /notification/{id}`
  - **响应**：`Result<Void>`

- **删除所有已读通知**
  - **接口**：`DELETE /notification/read`
  - **响应**：`Result<Void>`

### 4.2 管理端通知管理（系统通知）

> `NotificationAdminController`，基础路径：`/admin/notifications`；admin-frontend 的 “通知管理” 页面使用。

- **分页查询通知**
  - **接口**：`GET /admin/notifications`
  - **权限**：`ADMIN` / `MODERATOR`
  - **查询参数**：
    - `keyword`：关键字（匹配内容）
    - `sendType`：发送方式（1 广播，2 单发，可空）
    - `pageNum`（默认 1）
    - `pageSize`（默认 10）
  - **响应**：`Result<PageVO<NotificationVO>>`（广播一批在列表里聚合为一条）

- **创建通知（广播或单发）**
  - **接口**：`POST /admin/notifications`
  - **权限**：`ADMIN` / `MODERATOR`
  - **请求体**：`AdminNotificationDTO`
    - `title`：标题（可空）
    - `content`：内容（必填）
    - `sendType`：1 广播（除超管） / 2 单发
    - `targetUserId`：单发时必填
  - **响应**：`Result<Void>`

- **更新通知内容**
  - **接口**：`PUT /admin/notifications/{id}`
  - **权限**：`ADMIN` / `MODERATOR`
  - **请求体**：`AdminNotificationDTO`（只用到 `title`、`content`）
  - **响应**：`Result<Void>`

---

## 五、私信模块

> `PrivateMessageController`，基础路径：`/message`

- **发送私信**
  - **接口**：`POST /message/send`
  - **查询参数**：
    - `toUserId`：接收人
    - `content`：内容
  - **响应**：`Result<Void>`

- **获取与指定好友的消息列表（分页）**
  - **接口**：`GET /message/list`
  - **查询参数**：
    - `friendId`：对方用户 ID
    - `pageNum`（默认 1）
    - `pageSize`（默认 20）
  - **响应**：`Result<PageVO<PrivateMessageVO>>`

- **会话列表**
  - **接口**：`GET /message/sessions`
  - **说明**：返回互相关注好友 + 最近一条消息
  - **响应**：`Result<List<SessionVO>>`

- **将与某好友的消息全部标记为已读**
  - **接口**：`PUT /message/read`
  - **查询参数**：`friendId`
  - **响应**：`Result<Void>`

- **未读统计（按好友分组）**
  - **接口**：`GET /message/unread-stats`
  - **响应**：`Result<List<UnreadStat>>`

- **删除消息**
  - **接口**：`DELETE /message/delete`
  - **查询参数**：`messageId`
  - **响应**：`Result<Void>`

- **撤回消息（2 分钟内）**
  - **接口**：`PUT /message/recall`
  - **查询参数**：`messageId`
  - **响应**：`Result<Void>`

---

## 六、板块（版块）模块

> `SectionController`

### 6.1 前台板块接口

- **获取板块列表**
  - **接口**：`GET /sections`
  - **查询参数**：`status`：0 禁用 / 1 启用，可空
  - **响应**：`Result<List<SectionVO>>`

- **获取板块树形结构**
  - **接口**：`GET /sections/tree`
  - **响应**：`Result<List<SectionVO>>`

- **获取板块详情**
  - **接口**：`GET /section/{sectionId}`
  - **响应**：`Result<SectionVO>`

### 6.2 后台板块管理

- **管理员获取所有板块列表**
  - **接口**：`GET /admin/sections`
  - **权限**：`ADMIN` / `MODERATOR`
  - **查询参数**：`status`（可选）
  - **响应**：`Result<List<SectionVO>>`

- **创建板块**
  - **接口**：`POST /admin/section`
  - **权限**：`ADMIN`
  - **请求体**：`SectionCreateDTO`
  - **响应**：`Result<Long>`（新板块 ID）

- **更新板块**
  - **接口**：`PUT /admin/section`
  - **权限**：`ADMIN`
  - **请求体**：`SectionUpdateDTO`
  - **响应**：`Result<Void>`

- **删除板块**
  - **接口**：`DELETE /admin/section/{sectionId}`
  - **权限**：`ADMIN`
  - **响应**：`Result<Void>`

---

## 七、文件上传模块

> `FileController`，基础路径：`/file`

- **上传头像**
  - **接口**：`POST /file/upload/avatar`
  - **说明**：表单上传，字段名 `file`
  - **响应**：`Result<String>`（图片访问 URL）

- **上传帖子图片**
  - **接口**：`POST /file/upload/post`
  - **说明**：表单上传，字段名 `file`，用于帖子富文本图片
  - **响应**：`Result<String>`（图片访问 URL）

---

## 八、公告管理（后台）

> `NoticeController`，基础路径：`/admin/notice`

- **发布公告**
  - **接口**：`POST /admin/notice`
  - **权限**：`ADMIN` / `MODERATOR`
  - **请求体**：`Map<String,String>`，常用字段：
    - `title`：标题
    - `content`：内容
    - `type`：类型（数字，可空，默认 1）
  - **响应**：`Result<Void>`

- **公告列表（分页）**
  - **接口**：`GET /admin/notice`
  - **查询参数**：
    - `pageNum`（默认 1）
    - `pageSize`（默认 10）
    - `keyword`（可选）
    - `type`（可选）
  - **响应**：`Result<PageVO<Notice>>`

- **更新公告**
  - **接口**：`PUT /admin/notice/{id}`
  - **权限**：`ADMIN` / `MODERATOR`
  - **请求体**：同发布公告，额外：
    - `status`：状态
  - **响应**：`Result<Void>`

- **删除公告**
  - **接口**：`DELETE /admin/notice/{id}`
  - **响应**：`Result<Void>`

---

## 九、审核管理 + 敏感词（后台）

> `AuditController`，基础路径：`/admin/audit`；权限：`ADMIN` / `MODERATOR`

### 9.1 审核帖子（带记录）

- **接口**：`PUT /admin/audit/post/{postId}`
- **查询参数**：
  - `auditStatus`：1 通过 / 2 不通过
  - `auditRemark`：备注（可空）
- **说明**：会同时调用 `PostService.auditPost` 和 `AuditService.auditPost` 记录日志
- **响应**：`Result<Void>`

### 9.2 审核评论

- **接口**：`PUT /admin/audit/comment`
- **请求体**：`CommentAuditDTO`
- **响应**：`Result<Void>`

### 9.3 查询审核记录（分页）

- **接口**：`GET /admin/audit/records`
- **查询参数**：`AuditQueryDTO`（时间范围、审核类型等）
- **响应**：`Result<PageVO<AuditRecordVO>>`

### 9.4 获取待审核数量统计

- **接口**：`GET /admin/audit/pending-count`
- **响应**：`Result<Map<String, Long>>`
  - `postCount`：待审核帖子数量
  - `commentCount`：待审核评论数量

### 9.5 敏感词管理

- **获取敏感词列表**
  - **接口**：`GET /admin/audit/sensitive-words`
  - **查询参数**：`status`：0 禁用 / 1 启用（可空）
  - **响应**：`Result<List<SensitiveWord>>`

- **添加敏感词**
  - **接口**：`POST /admin/audit/sensitive-word`
  - **权限**：`ADMIN`
  - **请求体**：`SensitiveWordDTO`
  - **响应**：`Result<Long>`（敏感词 ID）

- **更新敏感词**
  - **接口**：`PUT /admin/audit/sensitive-word`
  - **权限**：`ADMIN`
  - **请求体**：`SensitiveWordDTO`
  - **响应**：`Result<Void>`

- **删除敏感词**
  - **接口**：`DELETE /admin/audit/sensitive-word/{id}`
  - **权限**：`ADMIN`
  - **响应**：`Result<Void>`

- **批量导入敏感词**
  - **接口**：`POST /admin/audit/sensitive-words/batch`
  - **权限**：`ADMIN`
  - **请求体**：`List<SensitiveWordDTO>`
  - **响应**：`Result<Integer>`（导入数量）

- **刷新敏感词缓存**
  - **接口**：`POST /admin/audit/sensitive-words/refresh`
  - **权限**：`ADMIN`
  - **响应**：`Result<Void>`

- **检测文本中的敏感词（工具接口）**
  - **接口**：`POST /admin/audit/detect`
  - **查询参数**：`content` 要检测的文本
  - **响应**：`Result<List<String>>`（命中的敏感词）

---

## 十、权限与菜单管理（后台）

> `PermissionController`，基础路径：`/admin/permission`

- **可管理的角色列表（不含超级管理员）**
  - **接口**：`GET /admin/permission/roles`
  - **权限**：`ADMIN`
  - **响应**：`Result<List<SysRole>>`

- **所有菜单**
  - **接口**：`GET /admin/permission/menus`
  - **权限**：`ADMIN`
  - **响应**：`Result<List<SysMenu>>`

- **获取角色的菜单 ID 列表**
  - **接口**：`GET /admin/permission/roles/{roleId}/menus`
  - **权限**：`ADMIN`
  - **响应**：`Result<List<Long>>`

- **更新角色菜单权限**
  - **接口**：`PUT /admin/permission/roles/{roleId}/menus`
  - **权限**：`ADMIN`
  - **请求体**：`RoleMenuUpdateDTO`（内含 `menuIds` 列表）
  - **响应**：`Result<Void>`

---

## 十一、数据统计模块（后台）

> `StatisticsController`，基础路径：`/admin/statistics`；权限：`ADMIN` / `MODERATOR`

- **总览统计**
  - **接口**：`GET /admin/statistics/overview`
  - **响应**：`Result<OverviewStatisticsVO>`

- **用户统计**
  - **接口**：`GET /admin/statistics/user`
  - **响应**：`Result<UserStatisticsVO>`

- **用户增长趋势**
  - **接口**：`GET /admin/statistics/user/trend`
  - **查询参数**：`days`：天数，默认 7
  - **响应**：`Result<List<TrendDataVO>>`

- **帖子统计**
  - **接口**：`GET /admin/statistics/post`
  - **响应**：`Result<PostStatisticsVO>`

- **帖子增长趋势**
  - **接口**：`GET /admin/statistics/post/trend`
  - **查询参数**：`days`：默认 7
  - **响应**：`Result<List<TrendDataVO>>`

- **板块统计列表**
  - **接口**：`GET /admin/statistics/section`
  - **响应**：`Result<List<SectionStatisticsVO>>`

- **板块帖子趋势**
  - **接口**：`GET /admin/statistics/section/{sectionId}/trend`
  - **查询参数**：`days`：默认 7
  - **响应**：`Result<List<TrendDataVO>>`

---
