package com.fvh.sw.azure.engine;

import com.azure.core.credential.TokenCredential;
import com.azure.identity.DefaultAzureCredentialBuilder;
import com.azure.identity.ManagedIdentityCredentialBuilder;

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

	public static AzureCredentialEngine managedIdentity(String clientId) {
		return new AzureCredentialEngine(new ManagedIdentityCredentialBuilder().clientId(clientId).build());
	}
}
