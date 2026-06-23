package com.iam.common.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iam.common.annotation.OperationLog;
import com.iam.mapper.OperationLogMapper;
import com.iam.security.JwtTokenProvider;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final OperationLogMapper operationLogMapper;
    private final JwtTokenProvider jwtTokenProvider;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Around("@annotation(com.iam.common.annotation.OperationLog)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        com.iam.entity.OperationLog logEntity = new com.iam.entity.OperationLog();
        logEntity.setStatus(1);

        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            OperationLog opLog = method.getAnnotation(OperationLog.class);
            logEntity.setModule(opLog.module());
            logEntity.setAction(opLog.action());
            logEntity.setMethod(method.getDeclaringClass().getSimpleName() + "." + method.getName());

            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                logEntity.setRequestUri(request.getRequestURI());
                logEntity.setIp(getClientIp(request));

                String token = resolveToken(request);
                if (StringUtils.hasText(token) && jwtTokenProvider.validateToken(token)) {
                    logEntity.setUserId(jwtTokenProvider.getUserId(token));
                    logEntity.setUsername(jwtTokenProvider.getUsername(token));
                }
            }

            Object[] args = joinPoint.getArgs();
            try {
                // Filter out HttpServletRequest/Response args
                Object[] filtered = java.util.Arrays.stream(args)
                        .filter(a -> !(a instanceof HttpServletRequest))
                        .toArray();
                logEntity.setRequestParams(objectMapper.writeValueAsString(filtered));
            } catch (Exception e) {
                logEntity.setRequestParams("serialization error");
            }

            Object result = joinPoint.proceed();
            logEntity.setDuration(System.currentTimeMillis() - startTime);
            return result;
        } catch (Throwable e) {
            logEntity.setStatus(0);
            logEntity.setErrorMsg(e.getMessage());
            logEntity.setDuration(System.currentTimeMillis() - startTime);
            throw e;
        } finally {
            try {
                operationLogMapper.insert(logEntity);
            } catch (Exception e) {
                log.error("Failed to save operation log", e);
            }
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    private String resolveToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
