package org.tested.common.enums.error;


import lombok.Getter;

/**
 * 分页常量枚举
 */
@Getter
public enum PageConstantsEnum {
    /**
     * 默认页码
     */
    DEFAULT_PAGE_NUM(1),
    /**
     * 默认页大小
     */
    DEFAULT_PAGE_SIZE(10),
    /**
     * 单页最大条数限制
     */
    MAX_PAGE_SIZE(100),

    ;

    private final Integer value;

    PageConstantsEnum(Integer value) {
        this.value = value;
    }
}