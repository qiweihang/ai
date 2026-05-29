package com.school.ask.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.school.ask.common.enums.ChatEventTypeEnum;
import com.school.ask.config.SystemPromptConfig;
import com.school.ask.config.ToolResultHolder;
import com.school.ask.constants.Constant;
import com.school.ask.service.ChatService;
import com.school.ask.common.utils.UserContext;
import com.school.ask.vo.ChatEventVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ChatClient chatClient;
    private final SystemPromptConfig systemPromptConfig;
    private static final Map<String, Boolean> GENERATE_STATUS = new ConcurrentHashMap<>();
    // 记录被用户主动停止的会话
    private static final Map<String, Boolean> STOPPED_SESSIONS = new ConcurrentHashMap<>();
    private final ChatMemory chatMemory;
    // 输出结束的标记
    private static final ChatEventVO STOP_EVENT = ChatEventVO.builder().eventType(ChatEventTypeEnum.STOP.getCode()).build();
    @Override
    public Flux<ChatEventVO> chat(String question, String sessionId) {
        // 生成请求id
        var requestId = IdUtil.fastSimpleUUID();
        // 在Flux流开始前保存用户ID（因为拦截器会在响应后清除UserContext）
        Long currentUserId = UserContext.getUser();
        var conversationId = currentUserId + "_" + sessionId;
        // 大模型输出内容的缓存器，用于在输出中断后的数据存储
        var outputBuilder = new StringBuilder();
        return this.chatClient.prompt()
//                设置系统提示词
                .system(promptSystem -> promptSystem
                        .text(this.systemPromptConfig.getChatSystemMessage().get()) // 设置系统提示语
                        .param("now", DateUtil.now()) // 设置当前时间的参数
                )
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, conversationId))
                .toolContext(Map.of(Constant.REQUEST_ID, requestId)) //通过工具上下文传递参数
                .user(question)
                .stream()
                .chatResponse()
                .doFirst(() -> GENERATE_STATUS.put(sessionId, true)) // 第一次输出内容时执行
                .doOnError(throwable -> GENERATE_STATUS.remove(sessionId)) // 出现异常时，删除标识
                .doOnComplete(() -> {
                    GENERATE_STATUS.remove(sessionId);
                    // 如果是被用户主动停止的，则保存已输出的内容到历史记录
                    if (STOPPED_SESSIONS.remove(sessionId) != null) {
                        String content = outputBuilder.toString();
                        if (!content.isEmpty()) {
                            this.saveStopHistoryRecord((String) conversationId, content);
                        }
                    }
                })
                .doOnCancel(() -> {
                    // 客户端断开连接（如关闭网页）时，保存已输出的内容到历史记录
                    GENERATE_STATUS.remove(sessionId);
                    String content = outputBuilder.toString();
                    if (!content.isEmpty()) {
                        this.saveStopHistoryRecord((String) conversationId, content);
                    }
                })
//                 流不断推送 AI 生成的文字块时会频繁校验GENERATE_STATUS字段，根据字段值判断是否继续推送

                .takeWhile(response -> { // 通过返回值来控制Flux流是否继续，true：继续，false：终止
                    return GENERATE_STATUS.getOrDefault(sessionId, false);
                })
                .filter(chatResponse -> chatResponse.getResult().getOutput().getText() != null)
                .map(chatResponse -> {
                    // 获取大模型的输出的内容
                    String text = chatResponse.getResult().getOutput().getText();
                    outputBuilder.append(text);
                    // 封装响应对象
                    return ChatEventVO.builder()
                            .eventData(text)
                            .eventType(ChatEventTypeEnum.DATA.getCode())
                            .build();
                    // 追加到输出内容中
                })
                .concatWith(Flux.defer(() -> {
                    // 通过请求id获取到参数列表，如果不为空，就将其追加到返回结果中
                    var map = ToolResultHolder.get(requestId);
                    if (CollUtil.isNotEmpty(map)) {
                        ToolResultHolder.remove(requestId); // 清除参数列表

                        // 响应给前端的参数数据
                        var chatEventVO = ChatEventVO.builder()
                                .eventData(map)
                                .eventType(ChatEventTypeEnum.PARAM.getCode())
                                .build();
                        return Flux.just(chatEventVO, STOP_EVENT);
                    }
                    return Flux.just(STOP_EVENT);
                }));
    }

    @Override
    public void stop(String sessionId) {
        // 标记该会话是被用户主动停止的
        STOPPED_SESSIONS.put(sessionId, true);
        // 移除生成状态标记
        GENERATE_STATUS.remove(sessionId);
    }
    /**
     * 保存停止输出的记录
     *
     * @param conversationId 会话id
     * @param content        大模型输出的内容
     */
    private void saveStopHistoryRecord(String conversationId, String content) {
        this.chatMemory.add(conversationId, new AssistantMessage(content));
    }
}
