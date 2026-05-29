package com.school.ask.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.school.ask.entity.ChatSession;
import com.school.ask.vo.MessageVO;
import com.school.ask.vo.SessionVO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ChatSessionService extends IService<ChatSession> {
    /**
     * 创建会话session
     *
     * @param num 热门问题的数量
     * @return 会话信息
     */
    SessionVO createSession(Integer num);

    List<SessionVO.Example> hotExamples(Integer num);
    /**
     * 根据会话id查询消息列表
     *
     * @param sessionId 会话id
     * @return 消息列表
     */
    List<MessageVO> queryBySessionId(String sessionId);

    List<SessionVO> listSessions();

    void deleteSession(String sessionId);
}
