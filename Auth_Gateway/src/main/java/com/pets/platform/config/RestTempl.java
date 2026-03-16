package com.pets.platform.config;

import java.time.Duration;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.core5.util.TimeValue;
import org.apache.hc.core5.util.Timeout;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTempl {
	
	@Bean
	CloseableHttpClient httpClient() {
	    return HttpClientBuilder.create()
	        .disableAutomaticRetries() // ★ POST 재시도 방지(부분 업로드 중복!)
	        .setConnectionManager(
	            PoolingHttpClientConnectionManagerBuilder.create()
	                .setMaxConnPerRoute(100)
	                .setMaxConnTotal(300)
	                .build()
	        )
	        .setDefaultRequestConfig(RequestConfig.custom()
	            .setExpectContinueEnabled(false)          // ★ 100-continue 비활성(프록시 지연/호환 이슈 예방)
	            .setConnectTimeout(Timeout.ofSeconds(15)) // 연결 타임아웃
	            .setConnectionRequestTimeout(Timeout.ofSeconds(15)) // 풀에서 대기
	            .setResponseTimeout(Timeout.DISABLED)     // ★ 스트리밍 응답(길게 열림) → 제한 해제
	            // .setResponseTimeout(Timeout.ofHours(1)) // ← 운영정책상 상한을 두고 싶으면 이렇게
	            .build()
	        )
	        .evictExpiredConnections()
	        .evictIdleConnections(TimeValue.ofSeconds(30))
	        .build();
	}

	@Bean
	HttpComponentsClientHttpRequestFactory factory(CloseableHttpClient httpClient) {
	    var factory = new HttpComponentsClientHttpRequestFactory(httpClient);
	    factory.setBufferRequestBody(false);              // ★ 핵심: 요청 버퍼링 금지 → 즉시 스트리밍
	    factory.setConnectTimeout(Duration.ofSeconds(15)); // (선택) 명시(위 HttpClient와 동일)
	    return factory;
	}

	@Bean
	RestTemplate restTemplate(HttpComponentsClientHttpRequestFactory factory) {
	    return new RestTemplate(factory); // 업로드 응답은 코드상 Void.class로 받는 걸 권장
	}
/*
	@Bean
	HttpClient httpClient() {
	    return HttpClientBuilder.create()
	        .setConnectionManager(
	            PoolingHttpClientConnectionManagerBuilder.create()
	                .setMaxConnPerRoute(100)
	                .setMaxConnTotal(300)
	                .build()
	        )
	        // ★ 여기서 타임아웃 설정 (HC5)
	        .setDefaultRequestConfig(RequestConfig.custom()
	            .setConnectTimeout(Timeout.ofSeconds(15))          // 연결 타임아웃
	            .setConnectionRequestTimeout(Timeout.ofSeconds(15))// 커넥션 풀 대기
	            .setResponseTimeout(Timeout.ofMinutes(10))         // ★ 읽기(응답) 타임아웃
	            .build())
	        .evictExpiredConnections()
	        .evictIdleConnections(TimeValue.ofSeconds(30))
	        .build();
	}

	@Bean
	HttpComponentsClientHttpRequestFactory factory(HttpClient httpClient) {
	    var factory = new HttpComponentsClientHttpRequestFactory(httpClient);
	    factory.setBufferRequestBody(false); // ★ 스트리밍 업로드 핵심 (버퍼링 금지)
	    // factory.setReadTimeout(...) 없음 → HttpClient의 responseTimeout이 대신 동작
	    // factory.setConnectTimeout(Duration.ofSeconds(15)); // 필요시 유지
	    return factory;
	}

	@Bean
	RestTemplate restTemplate(HttpComponentsClientHttpRequestFactory factory) {
	    return new RestTemplate(factory);
	}
*/
}
