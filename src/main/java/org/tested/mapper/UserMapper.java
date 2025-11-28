package org.tested.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.tested.model.entity.SysUser;
import org.tested.model.dto.request.UserQueryRequest;

/**
 * Mapper 最佳实践：
 * 1. 继承BaseMapper，复用CRUD
 * 2. 复杂查询用注解/XML，简单查询用LambdaQueryWrapper
 */
public interface UserMapper extends BaseMapper<SysUser> {

    /**
     * 自定义分页查询（复杂条件，XML/注解实现）
     * 注：MP分页插件自动处理分页，只需返回IPage
     */
    IPage<SysUser> selectUserPage(IPage<SysUser> page, @Param("query") UserQueryRequest queryDTO);
}