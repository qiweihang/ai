package com.school.ask.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.stream.StreamUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.school.ask.common.enums.MessageTypeEnum;
import com.school.ask.config.SessionProperties;
import com.school.ask.entity.ChatSession;
import com.school.ask.mapper.ChatSessionMapper;
import com.school.ask.service.ChatService;
import com.school.ask.service.ChatSessionService;
import com.school.ask.vo.MessageVO;
import com.school.ask.vo.SessionVO;
import com.school.ask.common.utils.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatSessionServiceImpl extends ServiceImpl<ChatSessionMapper, ChatSession> implements ChatSessionService {

    private final SessionProperties sessionProperties;
    private final ChatMemory chatMemory;
    @Override
    public SessionVO createSession(Integer num) {
        var sessionVO = BeanUtil.toBean(sessionProperties, SessionVO.class);
        // 随机获取examples
        sessionVO.setExamples(RandomUtil.randomEleList(sessionProperties.getExamples(), num));

        // 随机生成sessionId
        sessionVO.setSessionId(RandomUtil.randomNumbers(4));

        // 构建持久化对象，并持久化
        var chatSession = ChatSession.builder()
                .sessionId(sessionVO.getSessionId())
                .userId(UserContext.getUser())
                .build();
        super.save(chatSession);

        return sessionVO;
    }

    @Override
    public List<SessionVO.Example> hotExamples(Integer num) {
        return RandomUtil.randomEleList(sessionProperties.getExamples(), num);
    }

    @Override
    public List<MessageVO> queryBySessionId(String sessionId) {
        // 根据会话ID获取对话ID
        String conversationId = ChatService.getConversationId(sessionId).toString();
        // 从Redis中获取历史消息
        List<Message> messageList = this.chatMemory.get(conversationId);
        // 过滤并转换消息列表
        return StreamUtil.of(messageList)
                // 过滤掉非用户消息和助手消息
                .filter(message -> message.getMessageType() == MessageType.ASSISTANT || message.getMessageType() == MessageType.USER)
                // 转换为MessageVO对象
                .map(message -> MessageVO.builder()
                        .content(message.getText())
                        .type(MessageTypeEnum.valueOf(message.getMessageType().name()))
                        .build())
                .toList();
    }

    @Override
    public List<SessionVO> listSessions() {
        // 查询当前用户所有会话，按创建时间倒序
        LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(ChatSession::getCreateTime);
        List<ChatSession> sessions = super.list(wrapper);

        return sessions.stream().map(s -> {
            String title = s.getTitle();
            // 如果没有标题，从 Redis 取第一条用户消息作为标题
            if (title == null || title.isBlank()) {
                List<MessageVO> messages = queryBySessionId(s.getSessionId());
                title = messages.stream()
                        .filter(m -> m.getType() == MessageTypeEnum.USER)
                        .map(MessageVO::getContent)
                        .findFirst()
                        .orElse("新会话");
            }
            return SessionVO.builder()
                    .sessionId(s.getSessionId())
                    .title(title)
                    .build();
        }).toList();
    }

    @Override
    public void deleteSession(String sessionId) {
        // 删除 MySQL 记录
        LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatSession::getSessionId, sessionId);
        super.remove(wrapper);
        // 删除 Redis 聊天记忆
        String conversationId = ChatService.getConversationId(sessionId).toString();
        this.chatMemory.clear(conversationId);
    }

}

