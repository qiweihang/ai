package com.school.ask.controller;

import com.school.ask.service.ChatSessionService;
import com.school.ask.vo.MessageVO;
import com.school.ask.vo.SessionVO;
import com.school.ask.common.annotations.NoWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/session")
@RequiredArgsConstructor
public class SessionController {

    private final ChatSessionService chatSessionService;
    /**
     * 新建会话
     */
    @PostMapping
    public SessionVO createSession(@RequestParam(value = "n", defaultValue = "3") Integer num) {
        return this.chatSessionService.createSession(num);
    }
    /**
     * 获取热门会话
     *
     * @return 热门会话列表
     */
    @GetMapping("/hot")
    public List<SessionVO.Example> hotExamples(@RequestParam(value = "n", defaultValue = "3") Integer num) {
        return this.chatSessionService.hotExamples(num);
    }
    /**
     * 查询单个历史对话详情
     *
     * @return 对话记录列表
     */
    @NoWrapper
    @GetMapping("/{sessionId}")
    public List<MessageVO> queryBySessionId(@PathVariable("sessionId") String sessionId) {
        return this.chatSessionService.queryBySessionId(sessionId);
    }

    @GetMapping("/list")
    public List<SessionVO> listSessions() {
        return this.chatSessionService.listSessions();
    }

    @DeleteMapping("/{sessionId}")
    public boolean deleteSession(@PathVariable("sessionId") String sessionId) {
        this.chatSessionService.deleteSession(sessionId);
        return true;
    }
}