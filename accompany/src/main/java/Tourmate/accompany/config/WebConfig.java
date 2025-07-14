package Tourmate.accompany.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 한 단계 위로 올라가서 uploads 폴더 찾기
        registry.addResourceHandler("/uploads/images/**")
                .addResourceLocations("file:../uploads/images/");
                
        System.out.println("📱 앱용 이미지 서빙 설정 완료: /uploads/images/**");
        System.out.println("📁 실제 파일 경로: ../uploads/images/");
    }
}