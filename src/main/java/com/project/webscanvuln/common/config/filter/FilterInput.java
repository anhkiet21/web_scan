package com.project.webscanvuln.common.config.filter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class FilterInput extends OncePerRequestFilter {

	private static final List<Pattern> DANGEROUS_PATTERNS = List.of(
			Pattern.compile("(?i)<script(.*?)>(.*?)</script>"),
			Pattern.compile("(?i)<script(.*?)>"),
			Pattern.compile("(?i)</script>"),
			Pattern.compile("(?i)javascript:"),
			Pattern.compile("(?i)on\\w+\\s*="),
			Pattern.compile("(?i)<iframe(.*?)>(.*?)</iframe>"),
			Pattern.compile("(?i)<object(.*?)>(.*?)</object>"),
			Pattern.compile("(?i)<embed(.*?)>(.*?)</embed>"),
			Pattern.compile("(?i)document\\.cookie"),
			Pattern.compile("(?i)eval\\((.*?)\\)")
	);

	private final ObjectMapper objectMapper;

	public FilterInput(ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
	}

	@Override
	protected void doFilterInternal(
			HttpServletRequest request,
			HttpServletResponse response,
			FilterChain filterChain) throws ServletException, IOException {
		if (isMultipartRequest(request)) {
			filterChain.doFilter(request, response);
			return;
		}

		SanitizedRequestWrapper sanitizedRequest = new SanitizedRequestWrapper(request, objectMapper);
		filterChain.doFilter(sanitizedRequest, response);
	}

	private static boolean isMultipartRequest(HttpServletRequest request) {
		String contentType = request.getContentType();
		return contentType != null && contentType.toLowerCase().startsWith("multipart/");
	}

	private static boolean isJsonRequest(HttpServletRequest request) {
		String contentType = request.getContentType();
		return contentType != null && contentType.toLowerCase().contains("application/json");
	}

	private static String sanitizeText(String value) {
		if (value == null || value.isEmpty()) {
			return value;
		}

		String sanitizedValue = value.replace("\u0000", "");
		for (Pattern pattern : DANGEROUS_PATTERNS) {
			sanitizedValue = pattern.matcher(sanitizedValue).replaceAll("");
		}
		return sanitizedValue;
	}

	private static JsonNode sanitizeJsonNode(JsonNode jsonNode) {
		if (jsonNode == null) {
			return null;
		}

		if (jsonNode.isTextual()) {
			return TextNode.valueOf(sanitizeText(jsonNode.asText()));
		}

		if (jsonNode.isObject()) {
			ObjectNode objectNode = (ObjectNode) jsonNode;
			objectNode.fieldNames().forEachRemaining(field -> {
				JsonNode child = objectNode.get(field);
				objectNode.set(field, sanitizeJsonNode(child));
			});
			return objectNode;
		}

		if (jsonNode.isArray()) {
			ArrayNode arrayNode = (ArrayNode) jsonNode;
			for (int i = 0; i < arrayNode.size(); i++) {
				arrayNode.set(i, sanitizeJsonNode(arrayNode.get(i)));
			}
			return arrayNode;
		}

		return jsonNode;
	}

	private static class SanitizedRequestWrapper extends HttpServletRequestWrapper {

		private final byte[] sanitizedBody;

		SanitizedRequestWrapper(HttpServletRequest request, ObjectMapper objectMapper) throws IOException {
			super(request);
			this.sanitizedBody = sanitizeJsonBodyIfNeeded(request, objectMapper);
		}

		@Override
		public String getParameter(String name) {
			return sanitizeText(super.getParameter(name));
		}

		@Override
		public String[] getParameterValues(String name) {
			String[] values = super.getParameterValues(name);
			if (values == null) {
				return null;
			}
			return Arrays.stream(values)
					.map(FilterInput::sanitizeText)
					.toArray(String[]::new);
		}

		@Override
		public Map<String, String[]> getParameterMap() {
			Map<String, String[]> originalMap = super.getParameterMap();
			Map<String, String[]> sanitizedMap = new HashMap<>();
			for (Map.Entry<String, String[]> entry : originalMap.entrySet()) {
				String[] values = entry.getValue();
				String[] sanitizedValues = values == null
						? null
						: Arrays.stream(values)
								.map(FilterInput::sanitizeText)
								.toArray(String[]::new);
				sanitizedMap.put(entry.getKey(), sanitizedValues);
			}
			return sanitizedMap;
		}

		@Override
		public BufferedReader getReader() throws IOException {
			if (sanitizedBody == null) {
				return super.getReader();
			}
			return new BufferedReader(new InputStreamReader(getInputStream(), StandardCharsets.UTF_8));
		}

		@Override
		public ServletInputStream getInputStream() throws IOException {
			if (sanitizedBody == null) {
				return super.getInputStream();
			}
			return new CachedBodyServletInputStream(this.sanitizedBody);
		}

		@Override
		public int getContentLength() {
			if (sanitizedBody == null) {
				return super.getContentLength();
			}
			return sanitizedBody.length;
		}

		@Override
		public long getContentLengthLong() {
			if (sanitizedBody == null) {
				return super.getContentLengthLong();
			}
			return sanitizedBody.length;
		}

		private static byte[] sanitizeJsonBodyIfNeeded(HttpServletRequest request, ObjectMapper objectMapper) throws IOException {
			if (!isJsonRequest(request)) {
				return null;
			}

			String requestBody = StreamUtils.copyToString(request.getInputStream(), StandardCharsets.UTF_8);
			if (requestBody == null || requestBody.isBlank()) {
				return new byte[0];
			}

			try {
				JsonNode jsonNode = objectMapper.readTree(requestBody);
				JsonNode sanitizedNode = sanitizeJsonNode(jsonNode);
				return objectMapper.writeValueAsBytes(sanitizedNode);
			} catch (Exception ignored) {
				return sanitizeText(requestBody).getBytes(StandardCharsets.UTF_8);
			}
		}
	}

	private static class CachedBodyServletInputStream extends ServletInputStream {

		private final ByteArrayInputStream cachedBodyInputStream;

		CachedBodyServletInputStream(byte[] cachedBody) {
			this.cachedBodyInputStream = new ByteArrayInputStream(cachedBody);
		}

		@Override
		public boolean isFinished() {
			return cachedBodyInputStream.available() == 0;
		}

		@Override
		public boolean isReady() {
			return true;
		}

		@Override
		public void setReadListener(ReadListener readListener) {
			throw new UnsupportedOperationException();
		}

		@Override
		public int read() {
			return cachedBodyInputStream.read();
		}
	}
}
