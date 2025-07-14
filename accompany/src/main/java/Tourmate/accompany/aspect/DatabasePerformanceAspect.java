package Tourmate.accompany.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class DatabasePerformanceAspect {

    private static final Logger logger = LoggerFactory.getLogger(DatabasePerformanceAspect.class);


    @Around("execution(public * Tourmate.accompany.repository.*Repository.*(..))")
    public Object measureRepositoryMethodExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis(); // 메소드 실행 시작 시간 기록

        Object result = null;
        try {
            result = joinPoint.proceed(); // 실제 Repository 메소드 실행
        } catch (Exception e) {
            // 예외 발생 시 로그 기록 (필요에 따라 상세화)
            logger.error("Error executing repository method {}: {}", joinPoint.getSignature().toShortString(), e.getMessage());
            throw e; // 예외를 다시 던져 원래 로직이 중단되지 않도록 함
        } finally {
            long endTime = System.currentTimeMillis(); // 메소드 실행 종료 시간 기록
            long executionTime = endTime - startTime; // 총 실행 시간 계산

            String className = joinPoint.getSignature().getDeclaringTypeName();
            String methodName = joinPoint.getSignature().getName();

            // 데이터베이스 통신 시간 로그 출력
            logger.info("[DB Performance] {}.{} executed in {} ms", className, methodName, executionTime);
        }

        return result;
    }
}
