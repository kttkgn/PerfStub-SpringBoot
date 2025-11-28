package org.tested.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.tested.model.entity.SysUser;
import org.tested.model.dto.request.UserAddRequest;
import org.tested.model.dto.request.UserQueryRequest;

/**
 * 用户服务接口
 */
public interface UserService extends IService<SysUser> {
    /**
     * 新增用户
     */
    String addUser(UserAddRequest addDTO);

    /**
     * 根据ID查询用户（Redis缓存优先）
     */
    SysUser getUserById(Long id);

    /**
     * 分页查询用户（测试数据库分页性能）
     */
    IPage<SysUser> getUserPage(UserQueryRequest queryDTO);

    /**
     * 删除用户（数据库+缓存同步删除）
     */
    Boolean deleteUser(Long id);
}