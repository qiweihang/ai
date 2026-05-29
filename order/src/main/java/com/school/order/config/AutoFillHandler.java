package com.school.order.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.school.order.utils.UserContext;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class AutoFillHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        Long userId = UserContext.getUser();
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, LocalDateTime.now());
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
        this.strictInsertFill(metaObject, "creater", Long.class, userId);
        this.strictInsertFill(metaObject, "updater", Long.class, userId);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        Long userId = UserContext.getUser();
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
        this.strictUpdateFill(metaObject, "updater", Long.class, userId);
    }
}
