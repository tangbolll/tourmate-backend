package Tourmate.accompany.dto;

public enum PostcardImageType {
    TYPE1(1L, "../postcardType/1.png"),
    TYPE2(2L, "../postcardType/2.png"),
    TYPE3(3L, "../postcardType/3.png"),
    TYPE4(4L, "../postcardType/4.png"),
    TYPE5(5L, "../postcardType/5.png"),
    TYPE6(6L, "../postcardType/6.png"),
    TYPE7(7L, "../postcardType/7.png"),
    TYPE8(8L, "../postcardType/8.png"),
    TYPE9(9L, "../postcardType/9.png"),
    TYPE10(10L, "../postcardType/10.png"),
    TYPE11(11L, "../postcardType/11.png"),
    TYPE12(12L, "../postcardType/12.png"),
    TYPE13(13L, "../postcardType/13.png"),
    TYPE14(14L, "../postcardType/14.png"),
    TYPE15(15L, "../postcardType/15.png");

    private final Long code;
    private final String imageUrl;

    PostcardImageType(Long code, String imageUrl) {
        this.code = code;
        this.imageUrl = imageUrl;
    }

    public Long getCode() { return code; }
    public String getImageUrl() { return imageUrl; }

    // code로 Enum 찾기
    public static PostcardImageType fromCode(Long code) {
        for (PostcardImageType type : values()) {
            if (type.code.equals(code)) return type;
        }
        // 못 찾으면 기본 이미지 타입 반환 (필요에 따라 변경)
        return TYPE1;
    }
}
