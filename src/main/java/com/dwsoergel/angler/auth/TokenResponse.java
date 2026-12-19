package com.dwsoergel.angler.auth;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents the JSON token payload returned by the Amazon Cognito OAuth2
 * token endpoint after exchanging an authorization code. Provides access to
 * the ID token used to authenticate and identify the angler locally.
 */
public class TokenResponse {

	@JsonProperty("access_token")
	private String accessToken;

	@JsonProperty("refresh_token")
	private String refreshToken;

	@JsonProperty("id_token")
	private String idToken;

	@JsonProperty("token_type")
	private String tokenType;

	@JsonProperty("expires_in")
	private int expiresIn;

	/**
	 * Returns the OAuth2 access token issued by Cognito for authorized API calls.
	 *
	 * @return the access token string
	 */
	public String getAccessToken(){
		return accessToken;
	}

	/**
	 * Returns the refresh token that can be used to obtain new tokens after expiration.
	 *
	 * @return the refresh token string
	 */
	public String getRefreshToken(){
		return refreshToken;
	}

	/**
	 * Returns the signed OpenID Connect ID token containing the authenticated user's claims.
	 *
	 * @return the ID token JWT string
	 */
	public String getIdToken(){
		return idToken;
	}

	/**
	 * Returns the token type indicator returned by Cognito, typically Bearer.
	 *
	 * @return the token type string
	 */
	public String getTokenType(){
		return tokenType;
	}

	/**
	 * Returns the lifetime of the issued access and ID tokens in seconds.
	 *
	 * @return token expiration duration in seconds
	 */
	public int getExpiresIn(){
		return expiresIn;
	}
}