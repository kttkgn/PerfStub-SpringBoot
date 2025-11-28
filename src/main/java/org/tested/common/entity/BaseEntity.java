package org.tested.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;

/**
 * 通用实体父类（封装所有Entity的通用字段）
 * 所有业务Entity继承此类，无需重复定义通用字段
 */
@Data
public class BaseEntity {
    /**
     * 主键（雪花算法自动生成，分布式唯一）
     */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 乐观锁版本号（解决并发更新）
     */
    @Version
    private Integer version;

    /**
     * 创建时间（MP自动填充）
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /**
     * 更新时间（MP自动填充）
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    /**
     * 逻辑删除字段（MP自动处理，查询时自动加deleted=0条件）
     */
    @TableLogic
    private Integer deleted;
}
