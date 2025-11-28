package org.tested.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.tested.common.constant.RedisConstants;


import org.tested.common.enums.error.BusinessErrorEnum;
import org.tested.common.enums.error.PageConstantsEnum;
import org.tested.common.exception.BusinessException;
import org.tested.mapper.UserMapper;
import org.tested.model.dto.request.UserAddRequest;
import org.tested.model.dto.request.UserQueryRequest;
import org.tested.model.dto.request.UserUpdateRequest;
import org.tested.model.entity.SysUser;
import org.tested.mq.producer.RocketMqProducer;
import org.tested.service.UserService;
import org.tested.common.util.RedisUtil;

import javax.annotation.Resource;

/**
 * 用户服务实现（MyBatis-Plus + Redis 最佳实践）
 * 核心规范：
 * 1. 复用MP内置方法，减少重复代码
 * 2. 缓存与数据库双写一致性
 * 3. 事务控制 + 自定义业务异常
 * 4. 逻辑删除 + 乐观锁
 * 5. 枚举统一管理常量/错误提示（消除魔法值）
 */
@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, SysUser> implements UserService {
    // ==================== 依赖注入（规范） ====================
    @Resource
    private UserMapper userMapper;

    @Resource
    private RedisUtil redisUtil;

    @Autowired
    private RocketMqProducer rocketMqProducer;


    // ==================== 接口实现（核心业务） ====================

    /**
     * 新增用户：唯一性校验 + 自动填充时间 + 事务
     */
    @Override
    @Transactional(rollbackFor = Exception.class) // 捕获所有异常回滚
    public String addUser(UserAddRequest addDTO) {
        // 1. 入参非空校验（前置防护）
        if (addDTO == null || addDTO.getUsername() == null) {
            throw new BusinessException(BusinessErrorEnum.USERNAME_NOT_NULL);
        }

        // 2. 用户名唯一性校验（LambdaQueryWrapper 避免硬编码）
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, addDTO.getUsername());
        if (this.count(wrapper) > 0) { // 复用MP的count方法
            throw new BusinessException(BusinessErrorEnum.USERNAME_EXIST, addDTO.getUsername());
        }

        // 3. DTO转Entity（Hutool工具类，适配JDK 1.8）
        SysUser sysUser = BeanUtil.copyProperties(addDTO, SysUser.class);

        // 4. 插入数据库（MP自动填充createTime/updateTime）
        boolean saveSuccess = this.save(sysUser);
        if (!saveSuccess) {
            throw new BusinessException(BusinessErrorEnum.USER_ADD_FAILED);
        }

        log.info("用户新增成功，ID：{}，用户名：{}", sysUser.getId(), sysUser.getUsername());
        rocketMqProducer.sendUserMessage("user_register", "用户注册测试消息");
        return sysUser.getId();
    }

    /**
     * 根据ID查询用户：Redis缓存优先（缓存穿透/雪崩防护）
     */
    @Override
    public SysUser getUserById(Long id) {
        // 1. 入参校验
        if (id == null || id <= 0) {
            throw new BusinessException(BusinessErrorEnum.USER_ID_ILLEGAL);
        }

        // 2. 构建缓存Key（改用枚举）
        String cacheKey = RedisConstants.USER_INFO_KEY_PREFIX + id;

        // 3. 查询Redis缓存（优先缓存）
        SysUser cacheSysUser = (SysUser) redisUtil.get(cacheKey);
        if (cacheSysUser != null) {
            log.info("缓存命中，用户ID：{}", id);
            return cacheSysUser;
        }

        // 4. 缓存未命中，查询数据库（MP内置逻辑删除过滤）
        SysUser dbSysUser = this.getById(id);

        if (dbSysUser == null) {
            // 缓存空值（防止缓存穿透，改用统一常量）
            redisUtil.set(cacheKey, null, RedisConstants.USER_NULL_VALUE_EXPIRE_MINUTES, RedisConstants.DEFAULT_TIME_UNIT);
            throw new BusinessException(BusinessErrorEnum.USER_NOT_EXIST, id);
        }

        // 5. 写入Redis缓存（设置过期时间，改用统一常量）
        redisUtil.set(cacheKey, dbSysUser, RedisConstants.USER_INFO_EXPIRE_MINUTES, RedisConstants.DEFAULT_TIME_UNIT);
        log.info("缓存未命中，查询数据库并写入缓存，用户ID：{}", id);
        return dbSysUser;
    }

    /**
     * 分页查询用户：MyBatis-Plus分页插件 + 动态条件
     */
    @Override
    public IPage<SysUser> getUserPage(UserQueryRequest queryDTO) {
        // 1. 入参校验（分页参数默认值，改用枚举）
        int pageNum = queryDTO.getPageNum() == null || queryDTO.getPageNum() <= 0
                ? PageConstantsEnum.DEFAULT_PAGE_NUM.getValue()
                : queryDTO.getPageNum();
        int pageSize = queryDTO.getPageSize() == null || queryDTO.getPageSize() <= 0
                ? PageConstantsEnum.DEFAULT_PAGE_SIZE.getValue()
                : queryDTO.getPageSize();
        // 单页最大条数限制（防止恶意分页，改用枚举）
        pageSize = Math.min(pageSize, PageConstantsEnum.MAX_PAGE_SIZE.getValue());

        // 2. 构建分页对象
        Page<SysUser> page = new Page<>(pageNum, pageSize);

        // 3. 调用Mapper自定义分页查询（复杂条件用XML实现）
        IPage<SysUser> userPage = userMapper.selectUserPage(page, queryDTO);

        log.info("分页查询用户完成，页码：{}，条数：{}，总条数：{}", pageNum, pageSize, userPage.getTotal());
        return userPage;
    }

    /**
     * 删除用户：逻辑删除 + 缓存同步清理 + 事务
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteUser(Long id) {
        // 1. 入参校验
        if (id == null || id <= 0) {
            throw new BusinessException(BusinessErrorEnum.USER_ID_ILLEGAL);
        }

        // 2. 检查用户是否存在（逻辑删除前校验）
        SysUser sysUser = this.getById(id);
        if (sysUser == null) {
            throw new BusinessException(BusinessErrorEnum.USER_NOT_EXIST, id);
        }

        // 3. 逻辑删除（MP自动处理，更新deleted=1）
        boolean deleteSuccess = this.removeById(id);
        if (!deleteSuccess) {
            throw new BusinessException(BusinessErrorEnum.USER_DELETE_FAILED);
        }

        // 4. 清理Redis缓存（改用枚举）
        String cacheKey = RedisConstants.USER_INFO_KEY_PREFIX + id;
        redisUtil.delete(cacheKey);

        log.info("用户删除成功，ID：{}", id);
        return true;
    }

    // ==================== 扩展方法（通用业务补充） ====================

    /**
     * 更新用户：更新数据库 + 刷新缓存 + 乐观锁
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateUser(UserUpdateRequest updateDTO) {
        // 1. 入参校验
        if (updateDTO.getId() == null || updateDTO.getId() <= 0) {
            throw new BusinessException(BusinessErrorEnum.USER_ID_ILLEGAL);
        }

        // 2. 检查用户是否存在
        SysUser oldSysUser = this.getById(updateDTO.getId());
        if (oldSysUser == null) {
            throw new BusinessException(BusinessErrorEnum.USER_NOT_EXIST, updateDTO.getId());
        }

        // 3. 用户名唯一性校验（如果修改了用户名）
        if (updateDTO.getUsername() != null && !updateDTO.getUsername().equals(oldSysUser.getUsername())) {
            LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysUser::getUsername, updateDTO.getUsername())
                    .ne(SysUser::getId, updateDTO.getId()); // 排除自身
            if (this.count(wrapper) > 0) {
                throw new BusinessException(BusinessErrorEnum.USERNAME_EXIST, updateDTO.getUsername());
            }
        }

        // 4. DTO转Entity（保留乐观锁版本号）
        SysUser updateSysUser = BeanUtil.copyProperties(updateDTO, SysUser.class);
        updateSysUser.setVersion(oldSysUser.getVersion()); // 乐观锁版本号

        // 5. 更新数据库（乐观锁生效，版本号不一致会更新失败）
        boolean updateSuccess = this.updateById(updateSysUser);
        if (!updateSuccess) {
            throw new BusinessException(BusinessErrorEnum.USER_UPDATE_CONFLICT);
        }


        String cacheKey = RedisConstants.USER_INFO_KEY_PREFIX + updateDTO.getId();
        redisUtil.delete(cacheKey);
        redisUtil.set(cacheKey, this.getById(updateDTO.getId()), RedisConstants.USER_INFO_EXPIRE_MINUTES, RedisConstants.DEFAULT_TIME_UNIT);

        log.info("用户更新成功，ID：{}", updateDTO.getId());
        return true;
    }
}