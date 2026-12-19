package com.dwsoergel.angler.auth;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents the decoded header segment of an Amazon Cognito JWT, mapped by
 * Jackson so the Auth servlet can inspect the signing algorithm and key ID
 * before looking up the matching public key in the user pool JWKS.
 */
public class CognitoTokenHeader{

	@JsonProperty("kid")
	private String kid;

	@JsonProperty("alg")
	private String alg;

	/**
	 * Returns the key ID (kid) identifying which JWKS public key signed the token.
	 *
	 * @return the JWT key ID string
	 */
	public String getKid(){
		return kid;
	}

	/**
	 * Returns the cryptographic signing algorithm used to sign the token, such as RS256.
	 *
	 * @return the signing algorithm name
	 */
	public String getAlg(){
		return alg;
	}
}