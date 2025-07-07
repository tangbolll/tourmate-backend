package Tourmate.accompany.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // React Native 앱에서 이미지에 접근할 수 있도록 정적 파일 서빙 설정
        registry.addResourceHandler("/uploads/images/**")
                .addResourceLocations("file:uploads/images/");
                
        System.out.println("📱 앱용 이미지 서빙 설정 완료: /uploads/images/**");
    }
}