package com.example.labequipmentbookingsystem.mapper;

import com.example.labequipmentbookingsystem.dto.UserQuery;
import com.example.labequipmentbookingsystem.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {

    User selectByUsername(@Param("username") String username);

    User selectById(@Param("id") Long id);

    long countByQuery(UserQuery query);

    List<User> selectByQuery(UserQuery query);

    int insert(User user);

    int update(User user);

    int updateProfile(User user);

    int updatePassword(@Param("id") Long id, @Param("password") String password);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int deleteById(@Param("id") Long id);
}
