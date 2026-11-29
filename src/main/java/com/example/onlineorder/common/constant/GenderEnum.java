package com.example.onlineorder.common.constant;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.example.onlineorder.common.exception.BusinessException;
import com.fasterxml.jackson.annotation.JsonValue;

public enum GenderEnum {

    UNKNOWN(0,"未知"),
    MALE(1,"男"),
    FEMALE(2,"女");

    /** 存到数据库的值（对应 TINYINT） */
    @EnumValue
    @JsonValue
    private final int code;

    /** 状态描述 */
    private final String description;

    GenderEnum(int code, String description) {
        this.code = code;
        this.description = description;
    }

    /** 根据 code 反查枚举，找不到抛出 BusinessException */
    public static GenderEnum of(int code) {
        for (GenderEnum e : values()) {
            if (e.code == code) return e;
        }
        throw new BusinessException("未知的性别：" + code);
    }
}
