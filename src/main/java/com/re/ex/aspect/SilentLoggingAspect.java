package com.re.ex.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class SilentLoggingAspect {

    @AfterThrowing(pointcut = "execution(* com.re.ex.service..*(..))", throwing = "ex")
    public void logServiceException(JoinPoint joinPoint, Throwable ex) {
        String className = joinPoint.getTarget().getClass().getName();
        String methodName = joinPoint.getSignature().getName();
        String message = ex.getMessage();

        System.out.println("========== [SECURE LOG] Service Exception caught by Aspect ==========");
        System.out.println("Class Name  : " + className);
        System.out.println("Method Name : " + methodName);
        System.out.println("Error Msg   : " + message);
        System.out.println("====================================================================");
    }
}
