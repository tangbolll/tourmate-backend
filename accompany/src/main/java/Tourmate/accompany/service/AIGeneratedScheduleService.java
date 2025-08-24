package Tourmate.accompany.service;

import Tourmate.accompany.dto.*;
import Tourmate.accompany.repository.DistanceCacheRepository;
import Tourmate.accompany.repository.MyTourRepository;
import Tourmate.accompany.repository.TravelScheduleRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.theokanning.openai.OpenAiService;
import com.theokanning.openai.completion.chat.ChatCompletionRequest;
import com.theokanning.openai.completion.chat.ChatMessage;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import Tourmate.accompany.dto.TimeSlot;


@Service
@Transactional
public class AIGeneratedScheduleService {
    private final TravelScheduleRepository travelScheduleRepository;
    private final OpenAiService openAiService;
    private final ObjectMapper objectMapper; // ObjectMapper 재사용


    public AIGeneratedScheduleService(TravelScheduleRepository travelScheduleRepository, OpenAiService openAiService) {
        this.travelScheduleRepository = travelScheduleRepository;
        this.openAiService = openAiService;
        this.objectMapper = new ObjectMapper(); // 서비스 생성 시 1회만 생성
    }

    // AI 답변 받기 + 관광지 기본 정보 합치기
    public List<AIGeneratedScheduleResponse> createAIResponse(AIGeneratedScheduleRequest aiRequest) {
        String prompt = buildPrompt(aiRequest);

        try {
            // 1. AI 호출
            ChatCompletionRequest request = ChatCompletionRequest.builder()
                    .model("gpt-3.5-turbo")
                    .messages(List.of(new ChatMessage("user", prompt)))
                    .build();

            String aiResponse = openAiService.createChatCompletion(request)
                    .getChoices()
                    .get(0)
                    .getMessage()
                    .getContent();

            // 2. AI 응답(JSON → DTO 리스트)
            List<AIGeneratedScheduleResponse> aiList = objectMapper.readValue(
                    aiResponse,
                    new com.fasterxml.jackson.core.type.TypeReference<List<AIGeneratedScheduleResponse>>() {
                    }
            );

            // 3. 선택된 관광지 → 기본 DTO map 생성
            Map<String, AIGeneratedScheduleResponse> baseMap = prefillFromSelected(aiRequest.getAttractionList());

            // 4. AI 결과 덮어쓰기
            List<AIGeneratedScheduleResponse> result = new ArrayList<>();
            for (AIGeneratedScheduleResponse ai : aiList) {
                AIGeneratedScheduleResponse base = baseMap.get(ai.getAttractionName());
                if (base != null) {
                    base.setScheduleTitle(ai.getScheduleTitle());
                    base.setTip(ai.getTip());
                    base.setStayDuration(ai.getStayDuration());
                    result.add(base);
                } else {
                    System.err.println("⚠️ 매칭 실패: " + ai.getAttractionName());
                }
            }

            return result;

        } catch (JsonProcessingException e) {
            System.err.println("❌ AI 응답 JSON 파싱 실패: " + e.getMessage());
            return Collections.emptyList();
        } catch (Exception e) {
            System.err.println("❌ AI 호출 오류: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    // 프롬프트 생성 메서드
    private String buildPrompt(AIGeneratedScheduleRequest aiRequest) {
        return "각 관광지마다 할만한 것을 고려한 일정 생성\n" +
                "리스트: " + aiRequest.getAttractionList()
                .stream()
                .map(SelectedAttraction::getAttractionName)
                .collect(Collectors.joining(", ")) + "\n" +
                "결과는 JSON으로 각 관광지에 다음만 포함:\n" +
                "- attractionName\n" +
                "- scheduleTitle (10자 내외)\n" +
                "- tip (1줄)\n" +
                "- stayDuration (1시간 단위)";
    }

    // 관광지 기본정보 미리 채워두기
    private Map<String, AIGeneratedScheduleResponse> prefillFromSelected(List<SelectedAttraction> selected) {
        Map<String, AIGeneratedScheduleResponse> map = new HashMap<>();
        for (SelectedAttraction a : selected) {
            AIGeneratedScheduleResponse base = AIGeneratedScheduleResponse.fromAttraction(a);
            map.put(a.getAttractionName(), base);
        }
        return map;
    }

    // AI 일정 배치 로직

    // 1. 도우미 클래스
    public class ScheduleUtils {

        // 날짜별 TimeSlot 생성
        public static Map<LocalDate, List<TimeSlot>> createSlotsForDates(
                List<LocalDate> dates, List<ExistingScheduleDto> existingSchedules) {

            Map<LocalDate, List<TimeSlot>> slotsPerDate = new HashMap<>();

            for (LocalDate date : dates) {
                List<TimeSlot> dailySlots = new ArrayList<>();
                for (int hour = 7; hour <= 24; hour++) {
                    TimeSlot slot = new TimeSlot();
                    slot.setDate(date);
                    slot.setHour(hour);
                    slot.setOccupied(false);

                    // 기존 일정과 겹치면 점유 처리
                    for (ExistingScheduleDto ex : existingSchedules) {
                        if (!date.equals(ex.getDate())) continue;
                        try {
                            String[] times = ex.getTimeSlot().split("-");
                            int startHour = Integer.parseInt(times[0].trim());
                            int endHour = Integer.parseInt(times[1].trim());
                            if (hour >= startHour && hour < endHour) {
                                slot.setOccupied(true);
                                break;
                            }
                        } catch (Exception e) {
                            System.err.println("Invalid timeSlot format: " + ex.getTimeSlot());
                        }
                    }
                    dailySlots.add(slot);
                }
                slotsPerDate.put(date, dailySlots);
            }
            return slotsPerDate;
        }

        // 하루 일정 최대 제한
        public static int getMaxSchedulesPerDay(TravelStyle style) {
            switch (style) {
                case RELAXED:
                    return 4;
                case TIGHT:
                    return 7;
            }
            throw new IllegalArgumentException("Unhandled TravelStyle: " + style);
        }

        // 거리 계산 및 정렬
        public static class DistanceUtils {
            public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
                final int R = 6371;
                double latDistance = Math.toRadians(lat2 - lat1);
                double lonDistance = Math.toRadians(lon2 - lon1);
                double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                        + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                        * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
                double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
                return R * c;
            }

            public static List<AIGeneratedScheduleResponse> sortByDistance(
                    List<AIGeneratedScheduleResponse> attractions, double baseLat, double baseLon) {
                return attractions.stream()
                        .sorted(Comparator.comparingDouble(
                                a -> calculateDistance(baseLat, baseLon, a.getLatitude(), a.getLongitude())
                        ))
                        .collect(Collectors.toList());
            }
        }
    }

    // 실제 일정 배치
    public class SchedulePlanner {

        private final ScheduleUtils scheduleUtils = new ScheduleUtils();

        // 최종 일정 생성
        public Map<LocalDate, List<AIGeneratedScheduleResponse>> generateFinalSchedule(
                List<LocalDate> dates,
                List<ExistingScheduleDto> existingSchedules,
                List<AIGeneratedScheduleResponse> aiAttractions,
                TravelStyle style) {

            Map<LocalDate, List<TimeSlot>> slotsPerDate =
                    ScheduleUtils.createSlotsForDates(dates, existingSchedules);

            Map<LocalDate, List<AIGeneratedScheduleResponse>> finalResult = new HashMap<>();

            for (LocalDate date : dates) {
                List<TimeSlot> slots = slotsPerDate.get(date);

                long existingCount = existingSchedules.stream()
                        .filter(e -> e.getDate().equals(date))
                        .count();

                int maxPerDay = ScheduleUtils.getMaxSchedulesPerDay(style);
                int remainingQuota = maxPerDay - (int) existingCount;

                List<TimeSlot> emptySlots = slots.stream()
                        .filter(s -> !s.isOccupied())
                        .collect(Collectors.toList());

                // 거리순 정렬 (임시: 서울시청 기준)
                List<AIGeneratedScheduleResponse> sortedByDistance =
                        ScheduleUtils.DistanceUtils.sortByDistance(aiAttractions, 37.5665, 126.9780);

                List<AIGeneratedScheduleResponse> assigned = new ArrayList<>();
                int attractionIndex = 0;

                for (TimeSlot slot : emptySlots) {
                    if (assigned.size() >= remainingQuota) break;
                    if (attractionIndex >= sortedByDistance.size()) break;
                    AIGeneratedScheduleResponse attraction = sortedByDistance.get(attractionIndex++);
                    slot.setAiSchedule(attraction);
                    assigned.add(attraction);
                }

                finalResult.put(date, assigned);
            }

            return finalResult;
        }
    }


    // AI 일정 조회
    //public AIGeneratedScheduleResponse getAIGeneratedSchedules(){

    //}


    // 일정 저장

    // 선택지 처리

}


