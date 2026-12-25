package com.fvh.sw.azure.engine;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.azure.security.keyvault.certificates.CertificateClient;
import com.azure.security.keyvault.certificates.CertificateClientBuilder;

public class AzureCertificateClientEngine {
	private final CertificateClient client;

	AzureCertificateClientEngine(CertificateClient client) {
		this.client = client;
	}

	public static AzureCertificateClientEngine create(AzureCredentialEngine credential, String vaultName) {
		var client = new CertificateClientBuilder()
			.vaultUrl("https://" + vaultName + ".vault.azure.net")
			.credential(credential.credential())
			.buildClient();
		return new AzureCertificateClientEngine(client);
	}

	public void downloadCertificate(String name, String fileName) throws IOException {
		Files.write(Path.of(fileName), client.getCertificate(name).getCer());
	}
}
