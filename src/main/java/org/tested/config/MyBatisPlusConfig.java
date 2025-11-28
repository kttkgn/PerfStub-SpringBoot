package org.tested.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.BlockAttackInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Date;

/**
 * MyBatis-Plus 最佳配置（分页+乐观锁+防全表更新/删除+自动填充）
 */
@Configuration
public class MyBatisPlusConfig {

    /**
     * 核心插件集（分页+乐观锁+防全表操作）
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        // 1. 分页插件（适配MySQL，支持多种数据库）
        PaginationInnerInterceptor paginationInterceptor = new PaginationInnerInterceptor(DbType.MYSQL);
        // 分页溢出处理：默认返回最后一页（避免空页）
        paginationInterceptor.setOverflow(true);
        // 单页最大条数限制（防止恶意分页，如pageSize=10000）
        paginationInterceptor.setMaxLimit(1000L);
        interceptor.addInnerInterceptor(paginationInterceptor);

        // 2. 乐观锁插件（解决并发更新问题）
        interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());

        // 3. 防全表更新/删除插件（生产必备，避免误操作）
        interceptor.addInnerInterceptor(new BlockAttackInnerInterceptor());

        return interceptor;
    }

    /**
     * 自动填充创建/更新时间（无需手动set，简化业务代码）
     */
    @Bean
    public MetaObjectHandler metaObjectHandler() {
        return new MetaObjectHandler() {
            // 插入时自动填充
            @Override
            public void insertFill(MetaObject metaObject) {
                // 匹配实体类的 createTime/updateTime 字段
                strictInsertFill(metaObject, "createTime", Date.class, new Date());
                strictInsertFill(metaObject, "updateTime", Date.class, new Date());
            }

            // 更新时自动填充
            @Override
            public void updateFill(MetaObject metaObject) {
                strictUpdateFill(metaObject, "updateTime", Date.class, new Date());
            }
        };
    }

    
}