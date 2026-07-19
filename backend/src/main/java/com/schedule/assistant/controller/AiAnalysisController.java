// ==================== 文件路径：backend/src/main/java/com/schedule/assistant/controller/AiAnalysisController.java ====================
package com.schedule.assistant.controller;

import com.schedule.assistant.common.Result;
import com.schedule.assistant.config.TokenService;
import com.schedule.assistant.dto.AiSuggestRequestDTO;
import com.schedule.assistant.dto.AiSuggestResponseDTO;
import com.schedule.assistant.service.AiAnalysisService;
import com.schedule.assistant.service.MemoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AiAnalysisController {

    private final AiAnalysisService aiAnalysisService;
    private final TokenService tokenService;

    @PostMapping("/suggest")
    public Result<AiSuggestResponseDTO> suggest(@RequestBody AiSuggestRequestDTO request) {
        Long userId = tokenService.getCurrentUserId();
        log.info("AI日程建议请求: userId={}, intent={}", userId, request.getUserIntent());
        AiSuggestResponseDTO response = aiAnalysisService.generateScheduleSuggestion(userId, request);
        return Result.success(response);
    }

    @PostMapping("/suggest/quick")
    public Result<AiSuggestResponseDTO> quickSuggest(@RequestParam String text) {
        Long userId = tokenService.getCurrentUserId();
        log.info("AI快速建议请求: userId={}, text={}", userId, text);
        AiSuggestRequestDTO request = new AiSuggestRequestDTO();
        request.setUserIntent(text);
        AiSuggestResponseDTO response = aiAnalysisService.generateScheduleSuggestion(userId, request);
        return Result.success(response);
    }
}
