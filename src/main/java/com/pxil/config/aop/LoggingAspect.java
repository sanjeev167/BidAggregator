package com.pxil.config.aop;

import java.util.Arrays;
import java.util.UUID;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

/**
 * ====================================================================================================
 * GLOBAL LOGGING ASPECT
 * ====================================================================================================
 *
 * <h2>Purpose</h2> Centralized logging for controller, service, and repository
 * layers using Spring AOP. Ensures observability, debugging convenience, and
 * log correlation via MDC trace data.
 *
 * <h2>Core Responsibilities</h2>
 * <ul>
 * <li>Method Entry: Logs class, method, argument summary</li>
 * <li>Method Exit: Logs duration and result (truncated for long outputs)</li>
 * <li>Exceptions: Logs exception with stack trace and correlation
 * identifiers</li>
 * <li>MDC Context: traceId, userId, sessionId, dynamicLogPath</li>
 * <li>Supports dynamic folder logging using <b>dynamicLogPath</b> in Logback
 * SiftingAppender</li>
 * </ul>
 *
 * <h2>MDC Keys Used</h2>
 * <ul>
 * <li>traceId – Correlation ID for request tracking</li>
 * <li>userId – Extracted from JWT via JwtAuthFilter</li>
 * <li>sessionId – HTTP Session ID or fallback to traceId</li>
 * <li>dynamicLogPath – Folder path for dynamic logs (date/ip/username)</li>
 * </ul>
 *
 * <h2>Thread Safety</h2> Uses ThreadLocal `isOuterCall` to detect outermost
 * method invocation and prevent redundant MDC logging for nested service →
 * repository calls.
 *
 * <h2>Author & Version</h2> Author : Sanjeev Kumar<br>
 * Version : 1.3<br>
 * Last Modified : 18-Dec-2025 Layer : AOP / Observability / Logging
 * ====================================================================================================
 */
@Aspect
@Component
public class LoggingAspect {

	/** Detects outermost method call to avoid duplicate logging */
	private static final ThreadLocal<Boolean> isOuterCall = ThreadLocal.withInitial(() -> Boolean.FALSE);

	// ================================================================================================
	// 1. AROUND ADVICE FOR ALL CONTROLLER, SERVICE & REPO METHODS
	// ================================================================================================
	@Around("execution(* com.pxil.services..*(..)) || " 
	      + "execution(* com.pxil.api.secure.ctrl..*(..)) || "
		  + "execution(* com.pxil.api.system.ctrl..*(..)) || " 
	      + "execution(* com.pxil.repo..*(..))")
	public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {

		boolean outerCall = !isOuterCall.get();
		if (outerCall)
			isOuterCall.set(Boolean.TRUE);

		String traceId = MDC.get("traceId");
		boolean newTraceGenerated = false;

		if (traceId == null || traceId.isBlank()) {
			traceId = UUID.randomUUID().toString();
			MDC.put("traceId", traceId);
			newTraceGenerated = true;
		}

		MethodSignature sig = (MethodSignature) joinPoint.getSignature();
		String className = sig.getDeclaringTypeName();
		String methodName = sig.getName();
		Object[] args = joinPoint.getArgs();

		Logger logger = LoggerFactory.getLogger(className);
		long start = System.currentTimeMillis();

		// Read MDC values
		String userId = MDC.get("userId");
		String sessionId = MDC.get("sessionId");
		if (sessionId == null || sessionId.isBlank()) {
			sessionId = traceId;
			MDC.put("sessionId", sessionId);
		}

		String dynamicLogPath = safe(MDC.get("dynamicLogPath"), "unknown");

		try {
			// --------------------------
			// METHOD ENTRY LOG
			// --------------------------
			logger.info("➡ [START] {}.{}() | args={}", className, methodName, summarizeArgs(args));

			if (outerCall)
				logMdc(logger, traceId, userId, sessionId, dynamicLogPath);

			// --------------------------
			// Method execution
			// --------------------------
			Object result = joinPoint.proceed();

			long duration = System.currentTimeMillis() - start;
			MDC.put("durationMs", String.valueOf(duration));

			// --------------------------
			// METHOD EXIT LOG
			// --------------------------
			logger.info("⬅ [END] {}.{}() | duration={} ms | result={}", className, methodName, duration,summarizeResult(result));
			//logger.info("⬅ [END] {}.{}() | duration={} ms ", className, methodName, duration);

			if (outerCall)
				logMdc(logger, traceId, userId, sessionId, dynamicLogPath);

			return result;

		} catch (Throwable ex) {
			logger.error("[EXCEPTION] {}.{}() | msg={} | cause={} | dynamicLogPath={}", className, methodName,
					ex.getMessage(), ex.getCause(), dynamicLogPath, ex);
			throw ex;
		} finally {
			// --------------------------
			// MDC CLEANUP
			// --------------------------
			MDC.remove("durationMs");
			if (newTraceGenerated) {
				MDC.clear();
			}
			if (outerCall)
				isOuterCall.remove();
		}
	}

	// ================================================================================================
	// 2. MDC LOGGING HELPER
	// ================================================================================================
	private void logMdc(Logger logger, String traceId, String userId, String sessionId, String dynamicLogPath) {
		logger.info("MDC traceId={} | userId={} | sessionId={} | dynamicLogPath={}", safe(traceId), safe(userId),
				safe(sessionId), safe(dynamicLogPath));
	}

	// ================================================================================================
	// 3. ARGUMENT & RESULT SUMMARIZATION
	// ================================================================================================
	private String summarizeResult(Object result) {
		if (result == null)
			return "null";
		String text = result.toString().replaceAll("\\s+", " ");
		return text.length() > 400 ? text.substring(0, 400) + "...(truncated)" : text;
	}

	private String summarizeArgs(Object[] args) {
		if (args == null || args.length == 0)
			return "[]";
		String summary = Arrays.stream(args).map(a -> a == null ? "null" : truncateString(a.toString(), 200))
				.reduce((a, b) -> a + ", " + b).orElse("");
		return "[" + summary + "]";
	}

	private String truncateString(String str, int maxLength) {
		String s = str.replaceAll("\\s+", " ");
		return s.length() > maxLength ? s.substring(0, maxLength) + "...(truncated)" : s;
	}

	// ================================================================================================
	// 4. SAFETY HELPER
	// ================================================================================================
	private String safe(String v) {
		return safe(v, "-");
	}

	private String safe(String v, String fallback) {
		return (v == null || v.isBlank()) ? fallback : v;
	}
}
