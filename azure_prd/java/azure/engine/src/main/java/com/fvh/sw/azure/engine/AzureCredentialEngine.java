package com.fvh.sw.azure.engine;

import com.azure.core.credential.TokenCredential;
import com.azure.core.credential.AccessToken;
import com.azure.core.credential.TokenRequestContext;
import com.azure.identity.DefaultAzureCredentialBuilder;
import com.azure.identity.InteractiveBrowserCredentialBuilder;
import com.azure.identity.ManagedIdentityCredentialBuilder;
import com.azure.identity.TokenCachePersistenceOptions;

public class AzureCredentialEngine {
	private final TokenCredential credential;

	AzureCredentialEngine(TokenCredential credential) {
		this.credential = credential;
	}

	TokenCredential credential() {
		return credential;
	}

	public static AzureCredentialEngine managedIdentity() {
		return new AzureCredentialEngine(new ManagedIdentityCredentialBuilder().build());
	}

	public static AzureCredentialEngine defaultIdentity() {
		return new AzureCredentialEngine(new DefaultAzureCredentialBuilder().build());
	}

	public static AzureCredentialEngine interactiveBrowser(String clientId, String tenantId, String redirectUrl) {
		return interactiveBrowser(clientId, tenantId, redirectUrl, null);
	}

	public static AzureCredentialEngine interactiveBrowser(
			String clientId, String tenantId, String redirectUrl, String tokenCacheName) {
		InteractiveBrowserCredentialBuilder builder = new InteractiveBrowserCredentialBuilder()
			.clientId(clientId)
			.tenantId(tenantId)
			.redirectUrl(redirectUrl);
		if (tokenCacheName != null) {
			builder.tokenCachePersistenceOptions(
				new TokenCachePersistenceOptions().setName(tokenCacheName));
		}
		return new AzureCredentialEngine(builder.build());
	}

	public static AzureCredentialEngine managedIdentity(String clientId) {
		return new AzureCredentialEngine(new ManagedIdentityCredentialBuilder().clientId(clientId).build());
	}

	public String getAccessToken(String apiResource) {
		AccessToken token = getToken(apiResource);
		return token.getToken();
	}

	AccessToken getToken(String apiResource) {
		AccessToken token = credential.getToken(
			new TokenRequestContext().addScopes(apiResource)).block();
		if (token == null) {
			throw new IllegalStateException("Could not obtain token");
		}
		return token;
	}
}
