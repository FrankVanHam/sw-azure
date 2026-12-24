package com.fvh.sw.azure.engine;

import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.BlobServiceClientBuilder;

public class AzureBlobServiceClientEngine {
	private final BlobServiceClient client;

	AzureBlobServiceClientEngine(BlobServiceClient client) {
		this.client = client;
	}

	public static AzureBlobServiceClientEngine create(AzureCredentialEngine credential, String storageAccount) {
		var client = new BlobServiceClientBuilder()
			.endpoint("https://" + storageAccount + ".blob.core.windows.net/")
			.credential(credential.credential())
			.buildClient();
		return new AzureBlobServiceClientEngine(client);
	}

	public AzureBlobContainerClientEngine getBlobContainerClient(String name) {
		return new AzureBlobContainerClientEngine(client.getBlobContainerClient(name));
	}
}
