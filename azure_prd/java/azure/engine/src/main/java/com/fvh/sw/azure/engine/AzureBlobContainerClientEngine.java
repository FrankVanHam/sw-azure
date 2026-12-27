package com.fvh.sw.azure.engine;

import java.util.ArrayList;
import java.util.List;

import com.azure.core.util.BinaryData;
import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.models.BlobItem;

public class AzureBlobContainerClientEngine {
	private final BlobContainerClient client;

	AzureBlobContainerClientEngine(BlobContainerClient client) {
		this.client = client;
	}

	public AzureBlobClientEngine getBlobClient(String name) {
		return new AzureBlobClientEngine(client.getBlobClient(name));
	}

	public void createDirectory(String directory) {
		BlobClient placeholderClient = client.getBlobClient(directory + "/.keep");
		placeholderClient.upload(BinaryData.fromBytes(new byte[0]), true);
	}

	public List<AzureBlobItemEngine> listBlobs() {
		return wrap(client.listBlobs());
	}

	public List<AzureBlobItemEngine> listBlobsByHierarchy(String directory) {
		if (!directory.isEmpty() && !directory.endsWith("/")) {
			directory += "/";
		}
		return wrap(client.listBlobsByHierarchy(directory));
	}

	private List<AzureBlobItemEngine> wrap(Iterable<BlobItem> blobItems) {
		List<AzureBlobItemEngine> result = new ArrayList<>();
		for (BlobItem item : blobItems) {
			result.add(new AzureBlobItemEngine(item));
		}
		return result;
	}
}
