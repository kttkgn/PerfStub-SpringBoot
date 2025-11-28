package org.tested.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.tested.common.entity.BaseEntity;

/**
 * 实体类最佳规范（适配MP自动填充/乐观锁/逻辑删除）
 */
@Data
@EqualsAndHashCode(callSuper = true) // 必须加，否则Lombok会忽略父类字段
@TableName("sys_user") // 指定数据库表名（避免类名和表名不一致）
public class SysUser extends BaseEntity {
    /**
     * 主键：雪花算法自动生成（分布式唯一）
     */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 用户名（非空）
     */
    private String username;

    /**
     * 密码（加密存储）
     */
    private String password;

}