package Tourmate.accompany.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import jakarta.persistence.*;

public class Accompany {
    private Long id;
    private Long userId;

    private String title;
    private String location;
    private String meetingPoint; // 변수명 통일

    private LocalDate travelStartDate;
    private LocalDate travelEndDate;

    private LocalDate recruitmentStartDate;
    private LocalDate recruitmentEndDate;

    private String description;
    private List<String> images;
    private String gender;
    private List<String> ageRange;

    private List<String> category;
    private List<String> tags;
    private List<Long> member;
    private List<Long> applyMember;

    private LocalDateTime createdAt; // 자동 설정
    private String createdBy;
    private Long views = 0L; // 기본값 설정

    //기본 생성자
    public Accompany() {
        this.createdAt = LocalDateTime.now(); // 생성 시 현재 시간 자동 설정
    }

    //전체 필드 생성자
    public Accompany(String title, String location, String meetingPoint,
                     LocalDate travelStartDate, LocalDate travelEndDate,
                     LocalDate recruitmentStartDate, LocalDate recruitmentEndDate,
                     String description, List<String> images, String gender,
                     List<String> ageRange, List<String> category, List<String> tags,
                     List<Long> member, String createdBy) {
        this.title = title;
        this.location = location;
        this.meetingPoint = meetingPoint;
        this.travelStartDate = travelStartDate;
        this.travelEndDate = travelEndDate;
        this.recruitmentStartDate = recruitmentStartDate;
        this.recruitmentEndDate = recruitmentEndDate;
        this.description = description;
        this.images = images;
        this.gender = gender;
        this.ageRange = ageRange;
        this.category = category;
        this.tags = tags;
        this.member = member;
        this.createdBy = createdBy;
        this.createdAt = LocalDateTime.now(); // 자동 생성
        this.views = 0L; // 초기 조회수 설정
    }
    public Long getId(){
        return id;
    }

    public void setId(Long id){
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getMeetingPoint() {
        return meetingPoint;
    }

    public void setMeetingPoint(String meeting_point) {
        this.meetingPoint = meeting_point;
    }

    public LocalDate getTravelStartDate() {
        return travelStartDate;
    }

    public void setTravelStartDate(LocalDate travel_startDate) {
        this.travelStartDate = travel_startDate;
    }

    public LocalDate getTravelEndDate() {
        return travelEndDate;
    }

    public void setTravelEndDate(LocalDate travel_endDate) {
        this.travelEndDate = travel_endDate;
    }

    public LocalDate getRecruitmentStartDate() {
        return recruitmentStartDate;
    }

    public void setRecruitmentStartDate(LocalDate recruitment_startDate) {
        this.recruitmentStartDate = recruitment_startDate;
    }

    public LocalDate getRecruitmentEndDate() {
        return recruitmentEndDate;
    }

    public void setRecruitmentEndDate(LocalDate recruitment_endDate) {
        this.recruitmentEndDate = recruitment_endDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getImages() {
        return images;
    }

    public void setImages(List<String> images) {
        this.images = images;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public List<String> getAgeRange() {
        return ageRange;
    }

    public void setAgeRange(List<String> ageRange) {
        this.ageRange = ageRange;
    }

    public List<String> getCategory() {
        return category;
    }

    public void setCategory(List<String> category) {
        this.category = category;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public List<Long> getMember() {
        return member;
    }

    public void setMember(List<Long> member) {
        this.member = member;
    }

    public List<Long> getApplyMember() {
        return applyMember;
    }

    public void setApplyMember(List<Long> applyMember) {
        this.applyMember = applyMember;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void increaseViews() {
        this.views++;
    }
    public Long getViews() {
        return views;
    }
}