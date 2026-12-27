package com.fvh.sw.azure.engine;

import com.azure.storage.blob.BlobClient;

public class AzureBlobClientEngine {
	private final BlobClient client;

	AzureBlobClientEngine(BlobClient client) {
		this.client = client;
	}

	public void uploadFromFile(String filePath) {
		client.uploadFromFile(filePath);
	}

	public void downloadToFile(String filePath) {
		client.downloadToFile(filePath);
	}

	public boolean exists() {
		return client.exists();
	}

	public void delete() {
		client.delete();
	}

	public String getVersionId() {
		return client.getVersionId();
	}
}
