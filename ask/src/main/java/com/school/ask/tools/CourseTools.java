package com.school.ask.tools;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import com.school.api.course.CourseDTO;
import com.school.ask.config.ToolResultHolder;
import com.school.ask.constants.Constant;
import com.school.ask.common.result.CourseInfo;
import com.school.api.course.CourseClient;
import com.school.api.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CourseTools {

    private final CourseClient courseClient;
    private static final String FIELD_NAME_FORMAT = "{}_{}";  // 提取格式字符串常量
//  通过id查询课程信息
    @Tool(description = Constant.Tools.QUERY_COURSE_BY_ID)
    public CourseInfo queryCourseById(@ToolParam(description = Constant.ToolParams.COURSE_ID) Long courseId, ToolContext toolContext) {
        return Optional.ofNullable(courseId)
//                TODO : .map啥意思
                .map(id -> {
                    Result<CourseDTO> result = this.courseClient.getById(id);
                    if (result == null || result.getData() == null) {
                        return null;
                    }
                    return BeanUtil.toBean(result.getData(), CourseInfo.class);
                })
                .map(courseInfo -> {
                    String field = StrUtil.format(FIELD_NAME_FORMAT,
                            StrUtil.lowerFirst(CourseInfo.class.getSimpleName()),
                            courseInfo.getId());
                    var requestId = Convert.toStr(toolContext.getContext().get(Constant.REQUEST_ID));
                    ToolResultHolder.put(requestId, field, courseInfo);
                    CourseInfo forAI = BeanUtil.toBean(courseInfo, CourseInfo.class);
                    forAI.setImageUrl(null);
                    return forAI;
                })
                .orElse(null);
    }
}
