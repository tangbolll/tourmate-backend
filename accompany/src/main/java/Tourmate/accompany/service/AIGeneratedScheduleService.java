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
        // 1. AI 응답 생성 (관광지 정보 + AI의 팁, 체류시간 등)
        List<AIGeneratedScheduleResponse> aiAttractions = createAIResponse(aiRequest);

        // 2. 기존 일정 조회
        List<TravelSchedule> existingSchedulesFromDb = travelScheduleRepository.findByTravelId(aiRequest.getTravelId());
        List<ExistingScheduleDto> existingSchedules = existingSchedulesFromDb.stream()
                .map(this::convertTravelScheduleToExistingScheduleDto)
                .collect(Collectors.toList());

        // 3. 일정 배치 로직 적용
        SchedulePlanner planner = new SchedulePlanner();
        return planner.generateFinalSchedule(
                aiRequest.getDates(),
                existingSchedules,
                aiAttractions,
                aiRequest.getStyle()
        );
    }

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

    private List<AIGeneratedScheduleResponse> createAIResponse(AIGeneratedScheduleRequest aiRequest) {
        String prompt = buildPrompt(aiRequest);
        try {
            ChatCompletionRequest request = ChatCompletionRequest.builder()
                    .model("gpt-3.5-turbo")
                    .messages(List.of(new ChatMessage("user", prompt)))
                    .build();
            String aiResponse = openAiService.createChatCompletion(request)
                    .getChoices()
                    .get(0)
                    .getMessage()
                    .getContent();
            List<AIGeneratedScheduleResponse> aiList = objectMapper.readValue(
                    aiResponse,
                    new com.fasterxml.jackson.core.type.TypeReference<List<AIGeneratedScheduleResponse>>() {}
            );
            Map<String, AIGeneratedScheduleResponse> baseMap = prefillFromSelected(aiRequest.getAttractionList());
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

    private Map<String, AIGeneratedScheduleResponse> prefillFromSelected(List<SelectedAttraction> selected) {
        Map<String, AIGeneratedScheduleResponse> map = new HashMap<>();
        for (SelectedAttraction a : selected) {
            AIGeneratedScheduleResponse base = AIGeneratedScheduleResponse.fromAttraction(a);
            map.put(a.getAttractionName(), base);
        }
        return map;
    }

    public class ScheduleUtils {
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

        public static int getMaxSchedulesPerDay(TravelStyle style) {
            switch (style) {
                case RELAXED:
                    return 4;
                case TIGHT:
                    return 7;
            }
            throw new IllegalArgumentException("Unhandled TravelStyle: " + style);
        }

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

    public class SchedulePlanner {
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
}