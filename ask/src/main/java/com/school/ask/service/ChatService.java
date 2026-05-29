package com.school.ask.service;

import com.school.ask.common.utils.UserContext;
import com.school.ask.vo.ChatEventVO;
import reactor.core.publisher.Flux;

public interface ChatService {

    static Object getConversationId(String sessionId) {
        return UserContext.getUser() + "_" + sessionId;
    }

    Flux<ChatEventVO> chat(String question, String sessionId);
    /**
     * 停止生成
     *
     * @param sessionId 会话id
     */
    void stop(String sessionId);
}
