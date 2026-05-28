package com.haohao.entity.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户信息VO
 *
 * @author haohao
 */
@Data
public class UserVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private Long id;

    /** 用户名 */
    private String username;

    /** 昵称 */
    private String nickname;

    /** 邮箱 */
    private String email;

    /** 手机号 */
    private String phone;

    /** 头像 */
    private String avatar;

    /** 性别 */
    private Integer gender;

    /** 生日 */
    private LocalDate birthday;

    /** 个性签名 */
    private String signature;

    /** 状态 */
    private Integer status;

    /** 角色列表 */
    private List<String> roles;

    /** 权限列表 */
    private List<String> permissions;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 关注数 */
    private Long followCount;

    /** 粉丝数 */
    private Long followerCount;

    /** 获赞数 */
    private Long likeCount;
}
