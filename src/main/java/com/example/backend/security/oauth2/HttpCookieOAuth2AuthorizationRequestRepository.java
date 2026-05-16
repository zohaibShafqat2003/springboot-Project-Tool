package com.example.backend.security.oauth2;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.client.web.AuthorizationRequestRepository;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.SerializationUtils;

import java.time.Duration;
import java.util.Base64;
import java.util.Optional;

/**
 * Stores the OAuth2AuthorizationRequest in HttpOnly / Secure cookies, with SameSite.
 */
@Component
public class HttpCookieOAuth2AuthorizationRequestRepository
        implements AuthorizationRequestRepository<OAuth2AuthorizationRequest> {

    private static final String OAUTH2_AUTH_REQUEST_COOKIE = "oauth2_auth_request";
    private static final String REDIRECT_URI_PARAM_COOKIE  = "redirect_uri";
    private static final int    COOKIE_EXPIRE_SECONDS     = (int) Duration.ofMinutes(3).getSeconds();

    @Override
    public OAuth2AuthorizationRequest loadAuthorizationRequest(HttpServletRequest request) {
        return getCookieValue(request, OAUTH2_AUTH_REQUEST_COOKIE)
                .map(this::decode)
                .orElse(null);
    }

    @Override
    public void saveAuthorizationRequest(OAuth2AuthorizationRequest authRequest,
                                         HttpServletRequest request,
                                         HttpServletResponse response) {
        if (authRequest == null) {
            removeAuthorizationRequest(request, response);
            return;
        }

        // 1) store the serialized OAuth2AuthorizationRequest
        String serialized = Base64.getUrlEncoder()
                .encodeToString(SerializationUtils.serialize(authRequest));
        addCookie(response, OAUTH2_AUTH_REQUEST_COOKIE, serialized, COOKIE_EXPIRE_SECONDS);

        // 2) optionally store an incoming redirect_uri param
        String redirectUri = request.getParameter(REDIRECT_URI_PARAM_COOKIE);
        if (redirectUri != null && !redirectUri.isBlank()) {
            addCookie(response, REDIRECT_URI_PARAM_COOKIE, redirectUri, COOKIE_EXPIRE_SECONDS);
        }
    }

    @Override
    public OAuth2AuthorizationRequest removeAuthorizationRequest(HttpServletRequest request,
                                                                 HttpServletResponse response) {
        OAuth2AuthorizationRequest req = loadAuthorizationRequest(request);
        // remove both cookies
        deleteCookie(request, response, OAUTH2_AUTH_REQUEST_COOKIE);
        deleteCookie(request, response, REDIRECT_URI_PARAM_COOKIE);
        return req;
    }

    // ——— Helpers ———

    private Optional<String> getCookieValue(HttpServletRequest request, String name) {
        if (request.getCookies() == null) return Optional.empty();
        for (var c : request.getCookies()) {
            if (c.getName().equals(name)) {
                return Optional.of(c.getValue());
            }
        }
        return Optional.empty();
    }

    private void addCookie(HttpServletResponse response,
                           String name,
                           String value,
                           int maxAge) {
        // Build Set-Cookie header manually to include SameSite
        StringBuilder sb = new StringBuilder()
                .append(name).append("=").append(value)
                .append("; Max-Age=").append(maxAge)
                .append("; Path=/")
                .append("; HttpOnly")
                .append("; Secure")
                .append("; SameSite=Lax");    // or "Strict"
        response.addHeader(HttpHeaders.SET_COOKIE, sb.toString());
    }

    private void deleteCookie(HttpServletRequest request,
                              HttpServletResponse response,
                              String name) {
        if (getCookieValue(request, name).isPresent()) {
            // Set Max-Age=0 to delete
            StringBuilder sb = new StringBuilder()
                    .append(name).append("=")
                    .append("; Max-Age=0")
                    .append("; Path=/")
                    .append("; HttpOnly")
                    .append("; Secure")
                    .append("; SameSite=Lax");
            response.addHeader(HttpHeaders.SET_COOKIE, sb.toString());
        }
    }

    @SuppressWarnings("unchecked")
    private OAuth2AuthorizationRequest decode(String base64) {
        byte[] bytes = Base64.getUrlDecoder().decode(base64);
        return (OAuth2AuthorizationRequest) SerializationUtils.deserialize(bytes);
    }
}
