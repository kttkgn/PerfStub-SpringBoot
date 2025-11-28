package org.tested.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.tested.common.Result;
import org.tested.model.entity.SysUser;
import org.tested.model.dto.request.UserAddRequest;
import org.tested.model.dto.request.UserQueryRequest;
import org.tested.model.vo.UserAddVO;
import org.tested.model.vo.UserListVO;
import org.tested.service.UserService;

import javax.annotation.Resource;

/**
 * @Api：接口类说明（tags分组，value描述）
 */
@Slf4j
@Api(tags = "用户服务接口", value = "用户CRUD操作（性能测试核心接口）")
@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private UserService userService;

    /**
     * @ApiOperation：接口方法说明（notes补充性能测试要点）
     * @ApiParam：路径/请求参数说明
     */
    @ApiOperation(value = "新增用户", notes = "性能测试-写性能场景，校验用户名唯一性，无缓存操作")
    @PostMapping("/add")
    public Result<UserAddVO> addUser(
            @ApiParam(name = "addDTO", value = "用户新增参数", required = true)
            @Validated @RequestBody UserAddRequest addDTO) {
        String userId = userService.addUser(addDTO);
        log.info("用户新增成功，ID：{}", userId);
        UserAddVO vo = new UserAddVO();
        vo.setId(userId);

        return Result.success(vo);
    }

    @ApiOperation(value = "根据ID查询用户", notes = "性能测试-读性能场景，Redis缓存优先，缓存过期时间30分钟")
    @GetMapping("/{id}")
    public Result<UserListVO> getUserById(
            @ApiParam(name = "id", value = "用户ID", required = true, example = "1001")
            @PathVariable Long id) {
        SysUser sysUser = userService.getUserById(id);

        UserListVO userVO = BeanUtil.copyProperties(sysUser, UserListVO.class);

        log.info("查询用户成功，ID：{}，用户名：{}", id, sysUser.getUsername());

        return Result.success(userVO);
    }

    @ApiOperation(value = "分页查询用户", notes = "性能测试-分页查询场景，无缓存，测试数据库索引性能")
    @PostMapping("/page")
    public Result<IPage<SysUser>> getUserPage(
            @ApiParam(name = "queryDTO", value = "分页查询参数", required = true)
            @Validated @RequestBody UserQueryRequest queryDTO) {
        IPage<SysUser> page = userService.getUserPage(queryDTO);
        return Result.success(page);
    }

    @ApiOperation(value = "删除用户", notes = "性能测试-删除性能场景，同步删除数据库和Redis缓存")
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteUser(
            @ApiParam(name = "id", value = "用户ID", required = true, example = "1001")
            @PathVariable Long id) {
        Boolean success = userService.deleteUser(id);
        return Result.success(success);
    }
}