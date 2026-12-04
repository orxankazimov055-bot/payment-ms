package az.iktex.paymentms.client;

import az.iktex.paymentms.exception.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.RequestInterceptor;
import feign.Response;
import feign.codec.ErrorDecoder;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Slf4j
public class AccountClientConfig {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Bean
    public RequestInterceptor authRelayInterceptor() {
        return template -> {
            HttpServletRequest request = currentRequest();

            if (request != null) {
                String authHeader = request.getHeader("Authorization");
                if (StringUtils.hasText(authHeader)) {
                    template.header("Authorization", authHeader);
                }
            }

            String requestId = (request != null && StringUtils.hasText(request.getHeader("X-Request-Id")))
                    ? request.getHeader("X-Request-Id")
                    : MDC.get("requestId");

            if (!StringUtils.hasText(requestId)) {
                requestId = UUID.randomUUID().toString();
            }

            template.header("X-Request-Id", requestId);
            log.info("Feign sorğusu ötürülür -> {} {} [X-Request-Id={}]",
                    template.method(), template.url(), requestId);
        };
    }

    @Bean
    public ErrorDecoder accountErrorDecoder() {
        return (methodKey, response) -> {
            String extractedMessage = extractMessage(response);
            int status = response.status();

            return switch (status) {
                case 404 -> new AccountNotFoundException(
                        StringUtils.hasText(extractedMessage) ? extractedMessage : "Hesab tapılmadı"
                );
                case 401 -> new UnauthorizedException(
                        StringUtils.hasText(extractedMessage) ? extractedMessage : "Autentifikasiya uğursuz oldu"
                );
                case 403 -> new ForbiddenException(
                        StringUtils.hasText(extractedMessage) ? extractedMessage : "İcazə yoxdur"
                );
                default -> {
                    if (status >= 500) {
                        yield new AccountServiceUnavailableException(
                                StringUtils.hasText(extractedMessage)
                                        ? extractedMessage
                                        : "Account servisində daxili xəta baş verdi"
                        );
                    }
                    yield new feign.FeignException.FeignClientException(
                            status,
                            StringUtils.hasText(extractedMessage) ? extractedMessage : "Feign xətası",
                            response.request(),
                            null,
                            null
                    );
                }
            };
        };
    }

    private HttpServletRequest currentRequest() {
        var attrs = RequestContextHolder.getRequestAttributes();
        if (attrs instanceof ServletRequestAttributes servletAttrs) {
            return servletAttrs.getRequest();
        }
        return null;
    }

    private String extractMessage(Response response) {
        if (response.body() == null) {
            return null;
        }
        try {
            String raw = new String(response.body().asInputStream().readAllBytes(), StandardCharsets.UTF_8);
            if (!StringUtils.hasText(raw)) {
                return null;
            }
            JsonNode node = MAPPER.readTree(raw);
            if (node.has("message") && !node.get("message").isNull()) {
                return node.get("message").asText();
            }
            return raw;
        } catch (IOException e) {
            return null;
        }
    }
}