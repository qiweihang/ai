package com.school.ask.common.enums;

import lombok.Getter;
import lombok.Lombok;

/**
 * 聊天消息事件类型
 */
@Getter
public enum ChatEventTypeEnum implements BaseEnum {
    DATA(1001, "数据事件"),
    STOP(1002, "停止事件"),
    PARAM(1003, "参数事件");

    private final Integer code;
    private final String desc;

    ChatEventTypeEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    @Override
    public String toString() {
        return this.name();
    }

    @Override
    public Integer getCode() {
        return this.code;
    }
}
