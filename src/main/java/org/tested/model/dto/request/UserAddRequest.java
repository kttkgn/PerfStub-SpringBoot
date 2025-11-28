package org.tested.model.dto.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import javax.validation.constraints.Size;

/**
 *
 */
@ApiModel(value = "UserAddDTO", description = "用户新增参数DTO")
@Data
public class UserAddRequest {
    @ApiModelProperty(value = "用户名", required = true, example = "test_user1001", notes = "长度4-20位，唯一")
    @NotBlank(message = "用户名不能为空")
    @Size(min = 4, max = 20, message = "用户名长度需在4-20位之间")
    private String username;

    @ApiModelProperty(value = "昵称", required = true, example = "测试用户1001")
    @NotBlank(message = "昵称不能为空")
    private String nickname;

    @ApiModelProperty(value = "手机号", required = true, example = "13800001001")
    @NotBlank(message = "手机号不能为空")
    private String phone;

    @ApiModelProperty(value = "年龄", required = true, example = "25")
    @NotNull(message = "年龄不能为空")
    @Positive(message = "年龄必须为正整数")
    private Integer age;

    @ApiModelProperty(value = "密码", required = true, example = "13800001001")
    @NotBlank(message = "密码不能为空")
    private String password;
}