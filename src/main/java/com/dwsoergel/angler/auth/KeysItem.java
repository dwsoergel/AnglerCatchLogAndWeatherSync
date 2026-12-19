package com.dwsoergel.angler.auth;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a single JSON Web Key entry inside a Cognito JWKS response,
 * carrying the RSA modulus, exponent, algorithm, and key ID needed to
 * reconstruct an RSAPublicKey for JWT signature verification.
 */
public class KeysItem{

	@JsonProperty("kty")
	private String kty;

	@JsonProperty("e")
	private String E;

	@JsonProperty("use")
	private String use;

	@JsonProperty("kid")
	private String kid;

	@JsonProperty("alg")
	private String alg;

	@JsonProperty("n")
	private String N;

	/**
	 * Returns the cryptographic key type family, such as RSA.
	 *
	 * @return the key type string
	 */
	public String getKty(){
		return kty;
	}

	/**
	 * Returns the Base64URL-encoded RSA public exponent used to build the public key.
	 *
	 * @return the encoded public exponent string
	 */
	public String getE(){
		return E;
	}

	/**
	 * Returns the intended key usage, typically sig for signature verification.
	 *
	 * @return the key usage indicator
	 */
	public String getUse(){
		return use;
	}

	/**
	 * Returns the unique key ID used to match this key against a JWT header.
	 *
	 * @return the key ID string
	 */
	public String getKid(){
		return kid;
	}

	/**
	 * Returns the signing algorithm intended for use with this key, such as RS256.
	 *
	 * @return the algorithm identifier
	 */
	public String getAlg(){
		return alg;
	}

	/**
	 * Returns the Base64URL-encoded RSA modulus used to reconstruct the public key.
	 *
	 * @return the encoded modulus string
	 */
	public String getN(){
		return N;
	}
}