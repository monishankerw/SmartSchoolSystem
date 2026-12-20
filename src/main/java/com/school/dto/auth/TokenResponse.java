package com.school.dto.auth;

import java.util.List;

/** Returned by login and refresh. {@code expiresIn} is the access-token lifetime in seconds. */
public record TokenResponse(String accessToken, String refreshToken, String tokenType, long expiresIn,
                            String username, List<String> roles) {
}
