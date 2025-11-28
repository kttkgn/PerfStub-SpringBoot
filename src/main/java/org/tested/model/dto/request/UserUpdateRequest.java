package org.tested.model.dto.request;


import lombok.Data;

/**
 * 用户更新DTO
 */
@Data
public class UserUpdateRequest {
    /**
     * 用户ID（必填）
     */
    private Long id;

    /**
     * 用户名（选填）
     */
    private String username;

    /**
     * 密码（选填）
     */
    private String password;

    // 其他可更新字段...
}