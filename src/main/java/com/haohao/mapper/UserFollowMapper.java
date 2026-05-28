package com.haohao.mapper;

import com.haohao.entity.po.SysUser;
import com.haohao.entity.po.UserFollow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户关注 Mapper
 */
@Mapper
public interface UserFollowMapper {

    int insert(UserFollow follow);

    int delete(@Param("userId") Long userId, @Param("targetUserId") Long targetUserId);

    int countExisting(@Param("userId") Long userId, @Param("targetUserId") Long targetUserId);

    Long countFollowings(@Param("userId") Long userId);

    Long countFollowers(@Param("targetUserId") Long targetUserId);

    List<UserFollow> selectByUser(@Param("userId") Long userId);

    /**
     * 查询关注当前用户的人（粉丝）
     */
    List<UserFollow> selectFollowers(@Param("targetUserId") Long targetUserId);

    /**
     * 分页查询用户关注的人
     */
    List<SysUser> selectFollowingUsers(@Param("userId") Long userId,
                                       @Param("offset") int offset,
                                       @Param("limit") int limit);

    /**
     * 分页查询关注该用户的粉丝
     */
    List<SysUser> selectFollowerUsers(@Param("targetUserId") Long targetUserId,
                                      @Param("offset") int offset,
                                      @Param("limit") int limit);
}

