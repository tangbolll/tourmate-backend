package Tourmate.accompany.controller;

import Tourmate.accompany.dto.AIGeneratedScheduleRequest;
import Tourmate.accompany.dto.AIGeneratedScheduleResponse;
import Tourmate.accompany.dto.ScheduleConfirmationRequest;
import Tourmate.accompany.service.AIGeneratedScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AIController {

    private final AIGeneratedScheduleService aiGeneratedScheduleService;

    /**
     * AI에게 일정 추천을 요청합니다.
     * 사용자가 처음 추천을 받거나, "다시 생성"을 누를 때 이 API를 호출합니다.
     *
     * @param aiRequest 사용자가 선택한 관광지, 여행 스타일 등의 정보
     * @return AI가 생성하고 배치한 추천 일정 리스트 (DB 저장 전 상태)
     */
    @PostMapping("/generate-suggestions")
    public ResponseEntity<Map<LocalDate, List<AIGeneratedScheduleResponse>>> generateSuggestions(@RequestBody AIGeneratedScheduleRequest aiRequest) {
        Map<LocalDate, List<AIGeneratedScheduleResponse>> suggestions = aiGeneratedScheduleService.generateAISuggestions(aiRequest);
        return ResponseEntity.ok(suggestions);
    }

    /**
     * 사용자가 확정한 일정을 DB에 최종 저장합니다.
     *
     * @param travelId 일정을 저장할 여행 ID
     * @param confirmedSchedules 사용자가 확정한 일정 데이터 리스트
     * @return 성공 메시지
     */
    @PostMapping("/{travelId}/confirm-schedules")
    public ResponseEntity<String> confirmSchedules(@PathVariable Long travelId, @RequestBody List<ScheduleConfirmationRequest> confirmedSchedules) {
        aiGeneratedScheduleService.confirmSchedules(travelId, confirmedSchedules);
        return ResponseEntity.ok("일정이 성공적으로 저장되었습니다.");
    }
}