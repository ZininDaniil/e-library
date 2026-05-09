package org.example.elibrary.aspect;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.example.elibrary.model.BookResponse;
import org.example.elibrary.model.LoanResponse;
import org.example.elibrary.model.ReaderResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;
import java.util.regex.Pattern;

@Aspect
@Slf4j
@Component
public class ApplicationLoggingAspect {

    private static final Logger AUDIT_LOG = LoggerFactory.getLogger("AUDIT");
    private static final Logger PERFORMANCE_LOG = LoggerFactory.getLogger("PERFORMANCE");
    private static final Logger HTTP_LOG = LoggerFactory.getLogger("HTTP");

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}"
    );
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "\\+?\\d[\\d\\-() ]{5,}\\d"
    );

    @Pointcut("within(org.example.elibrary.service..*)")
    public void serviceLayer() {
    }

    @Pointcut("within(org.example.elibrary.controller..*)")
    public void controllerLayer() {
    }

    @Around("serviceLayer()")
    public Object logServiceMethod(ProceedingJoinPoint joinPoint) throws Throwable {
        long startedAt = System.currentTimeMillis();
        String methodName = methodName(joinPoint);
        String arguments = maskSensitiveData(Arrays.toString(joinPoint.getArgs()));

        log.info("Service method started: method={}, args={}", methodName, arguments);

        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startedAt;

            log.info("Service method completed: method={}, durationMs={}", methodName, duration);
            PERFORMANCE_LOG.info("method={} durationMs={} status=SUCCESS", methodName, duration);

            return result;
        } catch (Throwable ex) {
            long duration = System.currentTimeMillis() - startedAt;

            log.error(
                    "Service method failed: method={}, durationMs={}, args={}",
                    methodName,
                    duration,
                    arguments,
                    ex
            );
            PERFORMANCE_LOG.info("method={} durationMs={} status=ERROR", methodName, duration);

            throw ex;
        }
    }

    @Around("controllerLayer()")
    public Object logHttpRequest(ProceedingJoinPoint joinPoint) throws Throwable {
        HttpServletRequest request = currentRequest();
        if (request == null) {
            return joinPoint.proceed();
        }

        long startedAt = System.currentTimeMillis();
        String methodName = methodName(joinPoint);
        String httpMethod = request.getMethod();
        String uri = request.getRequestURI();
        String queryString = maskSensitiveData(request.getQueryString());

        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startedAt;

            HTTP_LOG.info(
                    "method={} uri={} query={} handler={} durationMs={} status=SUCCESS",
                    httpMethod,
                    uri,
                    queryString,
                    methodName,
                    duration
            );

            return result;
        } catch (Throwable ex) {
            long duration = System.currentTimeMillis() - startedAt;

            HTTP_LOG.error(
                    "method={} uri={} query={} handler={} durationMs={} status=ERROR",
                    httpMethod,
                    uri,
                    queryString,
                    methodName,
                    duration,
                    ex
            );

            throw ex;
        }
    }

    @AfterReturning(
            pointcut = "execution(* org.example.elibrary.service.ReaderService.createReader(..))",
            returning = "response"
    )
    public void auditReaderRegistration(ReaderResponse response) {
        AUDIT_LOG.info(
                "action=READER_CREATED readerId={} email={}",
                response.id(),
                maskSensitiveData(response.email())
        );
    }

    @AfterReturning(
            pointcut = "execution(* org.example.elibrary.service.BookService.createBook(..))",
            returning = "response"
    )
    public void auditBookCreation(BookResponse response) {
        AUDIT_LOG.info(
                "action=BOOK_CREATED bookId={} isbn={} title={}",
                response.id(),
                response.isbn(),
                response.title()
        );
    }

    @AfterReturning(
            pointcut = "execution(* org.example.elibrary.service.LoanService.loanBook(..))",
            returning = "response"
    )
    public void auditBookLoan(LoanResponse response) {
        AUDIT_LOG.info(
                "action=BOOK_LOANED loanId={} bookId={} readerId={} dueDate={}",
                response.id(),
                response.bookId(),
                response.readerId(),
                response.dueDate()
        );
    }

    @AfterReturning(
            pointcut = "execution(* org.example.elibrary.service.LoanService.returnBook(..))",
            returning = "response"
    )
    public void auditBookReturn(LoanResponse response) {
        AUDIT_LOG.info(
                "action=BOOK_RETURNED loanId={} bookId={} readerId={} returnDate={}",
                response.id(),
                response.bookId(),
                response.readerId(),
                response.returnDate()
        );
    }

    private String methodName(ProceedingJoinPoint joinPoint) {
        return joinPoint.getSignature().getDeclaringType().getSimpleName()
                + "."
                + joinPoint.getSignature().getName();
    }

    private HttpServletRequest currentRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return attributes.getRequest();
        }
        return null;
    }

    private String maskSensitiveData(String value) {
        if (value == null) {
            return null;
        }

        String masked = EMAIL_PATTERN.matcher(value).replaceAll("***@***");
        return PHONE_PATTERN.matcher(masked).replaceAll("***");
    }
}
