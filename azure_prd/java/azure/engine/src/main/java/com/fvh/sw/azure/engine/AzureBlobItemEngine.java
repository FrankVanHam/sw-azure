package com.fvh.sw.azure.engine;

import com.azure.storage.blob.models.BlobItem;

public class AzureBlobItemEngine {
	private final BlobItem item;

	AzureBlobItemEngine(BlobItem item) {
		this.item = item;
	}

	public String getName() {
		return item.getName();
	}

	public Boolean getIsPrefix() {
		return item.isPrefix();
	}
}
