package com.fvh.sw.azure.engine;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import com.azure.security.keyvault.secrets.SecretClient;
import com.azure.security.keyvault.secrets.SecretClientBuilder;
import com.azure.security.keyvault.secrets.models.SecretProperties;

public class AzureSecretClientEngine {
	private final SecretClient client;

	AzureSecretClientEngine(SecretClient client) {
		this.client = client;
	}

	public static AzureSecretClientEngine create(AzureCredentialEngine credential, String vaultName) {
		var client = new SecretClientBuilder()
			.vaultUrl("https://" + vaultName + ".vault.azure.net")
			.credential(credential.credential())
			.buildClient();
		return new AzureSecretClientEngine(client);
	}

	public String getSecret(String name) {
		return client.getSecret(name).getValue();
	}

	public String getSecret(String name, String version) {
		return client.getSecret(name, version).getValue();
	}

	public List<String[]> listSecrets() {
		List<String[]> result = new ArrayList<>();
		for (SecretProperties secret : client.listPropertiesOfSecrets()) {
			result.add(new String[] {secret.getName(), secret.getVersion()});
		}
		return result;
	}

	public String downloadCertificate(String name, String directory, String fileName) throws IOException {
		var fileNamePath = Path.of(fileName);
		if (fileName.isEmpty() || fileNamePath.getRoot() != null || fileNamePath.getNameCount() != 1
				|| ".".equals(fileName) || "..".equals(fileName)) {
			throw new IllegalArgumentException("File name must be a single name without a directory");
		}

		var secret = client.getSecret(name);
		String contentType = secret.getProperties().getContentType();
		String secretValue = secret.getValue();
		Path writtenPath;
		if ("application/x-pkcs12".equalsIgnoreCase(contentType)) {
			writtenPath = Files.write(Path.of(directory).resolve(fileName + ".pfx"), Base64.getDecoder().decode(secretValue));
		} else if ("application/x-pem-file".equalsIgnoreCase(contentType)) {
			writtenPath = Files.writeString(Path.of(directory).resolve(fileName + ".pem"), secretValue, StandardCharsets.UTF_8);
		} else {
			throw new IllegalArgumentException("Unsupported certificate content type: " + contentType);
		}
		return writtenPath.toString();
	}

	public String getCertificateContentType(String name) {
		return client.getSecret(name).getProperties().getContentType();
	}
}
