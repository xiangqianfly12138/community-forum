package com.haohao.entity.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * 用户信息更新DTO
 *
 * @author haohao
 */
@Data
public class UserUpdateDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 昵称 */
    @Size(max = 20, message = "昵称长度不能超过20个字符")
    private String nickname;

    /** 邮箱 */
    @Email(message = "邮箱格式不正确")
    private String email;

    /** 手机号 */
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /** 头像 */
    private String avatar;

    /** 性别 */
    private Integer gender;

    /** 生日 */
    private LocalDate birthday;

    /** 个性签名 */
    @Size(max = 200, message = "签名长度不能超过200个字符")
    private String signature;
}
