package com.dwsoergel.angler.auth;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Wrapper DTO representing the JSON Web Key Set (JWKS) response fetched from
 * Amazon Cognito's well-known jwks.json endpoint. Holds the list of public
 * keys available to verify signed Cognito ID tokens.
 */
public class Keys{

	@JsonProperty("keys")
	private List<KeysItem> keys;

	/**
	 * Returns the list of public key entries published for the Cognito user pool.
	 *
	 * @return list of KeysItem entries parsed from the JWKS payload
	 */
	public List<KeysItem> getKeys(){
		return keys;
	}
}