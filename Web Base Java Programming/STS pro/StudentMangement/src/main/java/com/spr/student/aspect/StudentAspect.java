package com.spr.student.aspect;

import java.util.Arrays;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class StudentAspect {
	private static final Logger Logger = LoggerFactory.getLogger(StudentAspect.class);

	@Pointcut("execution(* com.spr.student.service.*.*(..))")
	public void serviceLayerMethods() {
	}

	@Pointcut("execution(* com.spr.student.controller.*.*(..))")
	public void controllerLayerMethods() {
	}

	@Before("serviceLayerMethods()")
	public void beforeAdvice(JoinPoint joinPoint) {
		String methodname = joinPoint.getSignature().getName();
		Logger.info("Service Method Started: {}", methodname);
		Logger.info("Arguments: {}", Arrays.toString(joinPoint.getArgs()));
	}

	@After("serviceLayerMethods()")
	public void afterAdvice(JoinPoint joinPoint) {
		String methodname = joinPoint.getSignature().getName();
		Logger.info("Service Method completed  : {}", methodname);
	}

	@AfterReturning(value = "serviceLayerMethods()", returning = "result")
	public void afterReturningAdvice(JoinPoint joinPoint, Object result) {
		String methodname = joinPoint.getSignature().getName();
		Logger.info("Service Method completed successfully : {}", methodname);
		Logger.info("Returned Value: {}", result);
	}

	@AfterThrowing(value = "serviceLayerMethods()", throwing = "exception")
	public void afterThrowingAdvice(JoinPoint joinPoint, Exception exception) {
		String methodname = joinPoint.getSignature().getName();
		Logger.error("Exception occured in service: {}", methodname);
		Logger.info("Exception: {}", exception);
	}

	@Around("controllerLayerMethods()")
	public Object aroundAdvice(ProceedingJoinPoint joinPoint) throws Throwable {
		System.out.println("\n***********************************");
		String methodname = joinPoint.getSignature().getName();
		Logger.info("Controller Method Started: {}", methodname);
		long startTime = System.currentTimeMillis();
		try {
			Object result = joinPoint.proceed(); // Actual Method(Join Point) execute
			Logger.info("Controller Method completed: {}", methodname);
			return result;
		} catch (Exception e) {
			Logger.error("Exception occured in controller: {}", methodname);
			Logger.error("Exception:{}", e);
			throw e;
		} finally {
			long endTime = System.currentTimeMillis();
			Logger.info("Execution time:{} ms", endTime - startTime);
			System.out.println("\n***********************************");
		}
	}
}
