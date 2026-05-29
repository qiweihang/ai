package com.school.ask.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.school.ask.common.utils.UserContext;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class AutoFillHandler implements MetaObjectHandler {

    private static final Long DEFAULT_USER = 0L;

    @Override
    public void insertFill(MetaObject metaObject) {
        Long userId = UserContext.getUser();
        if (userId == null) {
            userId = DEFAULT_USER;
        }
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, LocalDateTime.now());
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
        this.strictInsertFill(metaObject, "creater", Long.class, userId);
        this.strictInsertFill(metaObject, "updater", Long.class, userId);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        Long userId = UserContext.getUser();
        if (userId == null) {
            userId = DEFAULT_USER;
        }
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
        this.strictUpdateFill(metaObject, "updater", Long.class, userId);
    }
}
