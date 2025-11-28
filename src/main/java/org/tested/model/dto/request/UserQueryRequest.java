package org.tested.model.dto.request;

import lombok.Data;

/**
 * 用户分页查询DTO
 */
@Data
public class UserQueryRequest {
    private String username; // 模糊查询用户名

    private Integer age; // 精确查询年龄

    private Integer pageNum = 1; // 页码，默认1

    private Integer pageSize = 10; // 页大小，默认10
}
