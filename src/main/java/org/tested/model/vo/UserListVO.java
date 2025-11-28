package org.tested.model.vo;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 用户详情返回VO（包含通用字段+业务字段）
 */
@Data
@ApiModel(value = "UserVO", description = "用户详情返回结果")
public class UserListVO {
    /**
     * 用户ID（字符串类型，避免精度丢失）
     */
    @ApiModelProperty(value = "用户ID", example = "1993686714897334273")
    private String id;


    /**
     * 逻辑删除标识（0=未删除，1=已删除）
     */
    @ApiModelProperty(value = "逻辑删除标识（0=未删除，1=已删除）", example = "0")
    private Integer deleted;

    /**
     * 用户名
     */
    @ApiModelProperty(value = "用户名", example = "test_user1004")
    private String username;


}