package cm.monlogement.backend.dto.auth;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO pour le refresh token
 */
public class RefreshTokenRequest {
    
    @NotBlank(message = "Le refresh token est requis")
    private String refreshToken;

    public RefreshTokenRequest() {}

    public RefreshTokenRequest(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public String getRefreshToken() { return refreshToken; }
    public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }

    @Override
    public String toString() {
        return "RefreshTokenRequest{refreshToken présent=" + (refreshToken != null) + '}';
    }
}
