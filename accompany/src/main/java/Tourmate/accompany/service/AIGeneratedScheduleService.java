package Tourmate.accompany.service;

import Tourmate.accompany.domain.MyTour;
import Tourmate.accompany.domain.TravelSchedule;
import Tourmate.accompany.dto.*;
import Tourmate.accompany.repository.MyTourRepository;
import Tourmate.accompany.repository.TravelScheduleRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.theokanning.openai.OpenAiService;
import com.theokanning.openai.completion.chat.ChatCompletionRequest;
import com.theokanning.openai.completion.chat.ChatMessage;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class AIGeneratedScheduleService {
    private final TravelScheduleRepository travelScheduleRepository;
    private final OpenAiService openAiService;
    private final ObjectMapper objectMapper;
    private final MyTourRepository myTourRepository;

    public AIGeneratedScheduleService(TravelScheduleRepository travelScheduleRepository, OpenAiService openAiService, MyTourRepository myTourRepository) {
        this.travelScheduleRepository = travelScheduleRepository;
        this.openAiService = openAiService;
        this.objectMapper = new ObjectMapper();
        this.myTourRepository = myTourRepository;
    }

    @Transactional(readOnly = true)
    public Map<LocalDate, List<AIGeneratedScheduleResponse>> generateAISuggestions(AIGeneratedScheduleRequest aiRequest) {
        // AI 호출을 단순화된 1단계로 변경: 사용자가 준 관광지에 대한 정보만 보강합니다.
        List<AIGeneratedScheduleResponse> aiAttractions = createAIResponse(aiRequest);

        List<TravelSchedule> existingSchedulesFromDb = travelScheduleRepository.findByTravelId(aiRequest.getTravelId());
        List<ExistingScheduleDto> existingSchedules = existingSchedulesFromDb.stream()
                .map(this::convertTravelScheduleToExistingScheduleDto)
                .collect(Collectors.toList());

        List<SelectedAttraction> selectedAttractions = aiRequest.getAttractionList();
        double startLat = 37.5665;
        double startLon = 126.9780;

        if (selectedAttractions != null && !selectedAttractions.isEmpty()) {
            SelectedAttraction firstAttraction = selectedAttractions.get(0);
            startLat = firstAttraction.getLatitude();
            startLon = firstAttraction.getLongitude();
        }

        // 수정된 SchedulePlanner가 일정을 날짜별로 올바르게 분배합니다.
        SchedulePlanner planner = new SchedulePlanner();
        return planner.generateFinalSchedule(
                aiRequest.getDates(),
                existingSchedules,
                aiAttractions,
                aiRequest.getStyle(),
                startLat,
                startLon
        );
    }

    // createAIResponse는 이제 정보 보강 역할만 수행합니다. (ID 기반 매칭은 유지)
    private List<AIGeneratedScheduleResponse> createAIResponse(AIGeneratedScheduleRequest aiRequest) {
        String prompt = buildEnrichmentPrompt(aiRequest); // 프롬프트 빌더 이름 변경
        try {
            ChatCompletionRequest request = ChatCompletionRequest.builder()
                    .model("gpt-3.5-turbo")
                    .messages(List.of(new ChatMessage("user", prompt)))
                    .build();
            String aiResponse = openAiService.createChatCompletion(request).getChoices().get(0).getMessage().getContent();
            List<AIGeneratedScheduleResponse> aiList = objectMapper.readValue(aiResponse, new com.fasterxml.jackson.core.type.TypeReference<List<AIGeneratedScheduleResponse>>() {});

            Map<String, AIGeneratedScheduleResponse> baseMap = prefillMapById(aiRequest.getAttractionList());
            List<AIGeneratedScheduleResponse> result = new ArrayList<>();

            for (AIGeneratedScheduleResponse ai : aiList) {
                AIGeneratedScheduleResponse base = baseMap.get(ai.getAttractionId());
                if (base != null) {
                    base.setScheduleTitle(ai.getScheduleTitle());
                    base.setTip(ai.getTip());
                    base.setStayDuration(ai.getStayDuration());
                    result.add(base);
                } else {
                    System.err.println("⚠️ 매칭 실패: ID '" + ai.getAttractionId() + "'에 해당하는 관광지를 찾을 수 없습니다.");
                }
            }
            return result;
        } catch (Exception e) {
            System.err.println("❌ AI 응답 처리 실패: " + e.getMessage());
            return aiRequest.getAttractionList().stream()
                    .map(AIGeneratedScheduleResponse::fromAttraction)
                    .collect(Collectors.toList());
        }
    }

    // 프롬프트 빌더를 정보 보강용(1단계)으로 단순화합니다.
    private String buildEnrichmentPrompt(AIGeneratedScheduleRequest aiRequest) {
        String attractionsJson;
        try {
            attractionsJson = objectMapper.writeValueAsString(aiRequest.getAttractionList());
        } catch (JsonProcessingException e) {
            attractionsJson = aiRequest.getAttractionList().stream()
                    .map(attr -> attr.getAttractionName() + "(ID: " + attr.getId() + ")")
                    .collect(Collectors.joining(", "));
        }
        return String.format(
                "당신은 한국 여행 전문가입니다. 주어진 관광지 목록에 대한 추가 정보를 생성해주세요.\n\n" +
                        "## 분석해야 할 관광지 목록 (JSON 형식):\n" +
                        "%s\n\n" +
                        "## 지시사항 (반드시 따라야 함):\n" +
                        "1. **오직** 위에 주어진 '관광지 목록'에 있는 장소들만 사용해야 합니다. 목록에 없는 장소를 절대로 추가하지 마세요.\n" +
                        "2. 응답 시, 각 관광지에 대해 주어진 'id' 값을 **변경하지 말고 그대로** `attractionId` 필드에 포함시켜야 합니다. 이것은 매우 중요합니다.\n" +
                        "3. 각 관광지에 대해 아래 출력 형식에 맞춰 흥미로운 활동(scheduleTitle), 유용한 팁(tip), 적절한 체류 시간(stayDuration)을 제안해주세요.\n\n" +
                        "## 출력 형식 규칙 (매우 중요):\n" +
                        "- 최종 응답은 반드시 JSON 배열(Array) 형식이어야 하며, `[`로 시작하고 `]`로 끝나야 합니다.\n" +
                        "- 배열 안의 각 JSON 객체는 반드시 다음 키를 포함해야 합니다:\n" +
                        "  - \"attractionId\": (String) - 주어진 목록에 있던 관광지 'id'와 정확히 일치해야 함\n" +
                        "  - \"attractionName\": (String) - 관광지 이름\n" +
                        "  - \"scheduleTitle\": (String) - 15자 내외의 흥미로운 활동 제목\n" +
                        "  - \"tip\": (String) - 1~2줄의 유용한 팁\n" +
                        "  - \"stayDuration\": (Integer) - 예상 체류 시간 (시간 단위, 숫자만 포함)",
                attractionsJson
        );
    }

    private Map<String, AIGeneratedScheduleResponse> prefillMapById(List<SelectedAttraction> selected) {
        Map<String, AIGeneratedScheduleResponse> map = new HashMap<>();
        for (SelectedAttraction a : selected) {
            AIGeneratedScheduleResponse base = AIGeneratedScheduleResponse.fromAttraction(a);
            map.put(a.getId(), base);
        }
        return map;
    }

    // --- 기존 유틸리티 및 확정 로직 (변경 없음) ---
    private ExistingScheduleDto convertTravelScheduleToExistingScheduleDto(TravelSchedule travelSchedule) {
        ExistingScheduleDto dto = new ExistingScheduleDto();
        dto.setDate(travelSchedule.getDate());
        dto.setTimeSlot(travelSchedule.getTimeSlot());
        dto.setTitle(travelSchedule.getTitle());
        dto.setLocation(travelSchedule.getLocation());
        dto.setLatitude(travelSchedule.getLatitude());
        dto.setLongitude(travelSchedule.getLongitude());
        return dto;
    }

    public void confirmSchedules(Long travelId, List<ScheduleConfirmationRequest> confirmedSchedules) {
        MyTour tour = myTourRepository.findById(travelId)
                .orElseThrow(() -> new IllegalArgumentException("해당 ID의 여행을 찾을 수 없습니다: " + travelId));

        List<TravelSchedule> schedulesToSave = new ArrayList<>();
        for (ScheduleConfirmationRequest scheduleReq : confirmedSchedules) {
            TravelSchedule entity = new TravelSchedule();
            entity.setTravel(tour);
            entity.setTitle(scheduleReq.getScheduleTitle());
            entity.setLocation(scheduleReq.getLocation());
            entity.setLatitude(scheduleReq.getLatitude());
            entity.setLongitude(scheduleReq.getLongitude());
            entity.setDate(scheduleReq.getDate());
            entity.setTimeSlot(scheduleReq.getTimeSlot());
            entity.setMemo(scheduleReq.getTip());
            schedulesToSave.add(entity);
        }
        travelScheduleRepository.saveAll(schedulesToSave);
    }

    // --- 내부 클래스 ---
    public class ScheduleUtils {
        // ... (내용 변경 없음)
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
                if (attractions == null) return Collections.emptyList();
                return attractions.stream()
                        .sorted(Comparator.comparingDouble(
                                a -> calculateDistance(baseLat, baseLon, a.getLatitude(), a.getLongitude())
                        ))
                        .collect(Collectors.toList());
            }
        }
    }

    public class SchedulePlanner {
        /**
         * 최종 일정을 생성하고 날짜별로 분배하는 로직을 수정합니다.
         */
        public Map<LocalDate, List<AIGeneratedScheduleResponse>> generateFinalSchedule(
                List<LocalDate> dates,
                List<ExistingScheduleDto> existingSchedules,
                List<AIGeneratedScheduleResponse> aiAttractions,
                TravelStyle style,
                double startLat,
                double startLon
        ) {
            Map<LocalDate, List<AIGeneratedScheduleResponse>> finalResult = new LinkedHashMap<>();
            for (LocalDate date : dates) {
                finalResult.put(date, new ArrayList<>()); // 날짜별로 빈 리스트를 순서대로 초기화
            }

            // AI가 제안한 전체 일정 목록 (사용자가 선택한 관광지만 포함)
            List<AIGeneratedScheduleResponse> sortedAttractions =
                    ScheduleUtils.DistanceUtils.sortByDistance(aiAttractions, startLat, startLon);

            // --- 새로운 일정 분배 로직 ---
            if (dates.isEmpty() || sortedAttractions.isEmpty()) {
                return finalResult; // 처리할 데이터가 없으면 빈 맵 반환
            }

            int totalAttractions = sortedAttractions.size();
            int totalDays = dates.size();
            int attractionIndex = 0;

            // 각 날짜에 일정을 순서대로 배분
            for (LocalDate date : dates) {
                // 하루에 할당할 일정 개수 계산 (기본 + 나머지)
                int attractionsForThisDay = totalAttractions / totalDays;
                if (date.toEpochDay() % totalDays < totalAttractions % totalDays) {
                    attractionsForThisDay++;
                }

                List<AIGeneratedScheduleResponse> dailySchedules = finalResult.get(date);
                for (int i = 0; i < attractionsForThisDay && attractionIndex < totalAttractions; i++) {
                    dailySchedules.add(sortedAttractions.get(attractionIndex++));
                }
            }

            return finalResult;
        }
    }
}

