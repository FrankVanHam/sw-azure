package com.fvh.sw.azure.support;

import java.util.ArrayList;
import java.util.List;

import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.models.BlobItem;
import com.gesmallworld.magik.commons.interop.annotations.ExemplarInstance;
import com.gesmallworld.magik.commons.interop.annotations.MagikExemplar;
import com.gesmallworld.magik.commons.interop.annotations.MagikMethod;
import com.gesmallworld.magik.commons.interop.annotations.Name;
import com.gesmallworld.magik.commons.interop.annotations.Optional;
import com.gesmallworld.magik.interop.MagikInteropUtils;
import com.gesmallworld.magik.interop.MagikVectorUtils;

/**
 * Wraps an Azure Blob Storage container client.
 */
@MagikExemplar(@Name("az_blob_container_client"))
public class AzureBlobContainerClient {
	private final BlobContainerClient _blobContainerClient;

	AzureBlobContainerClient(BlobContainerClient blobContainerClient) {
		_blobContainerClient = blobContainerClient;
	}

	@ExemplarInstance
	public static AzureBlobContainerClient initialiseExemplar() {
		return new AzureBlobContainerClient(null);
	}

	@MagikMethod("get_blob_client()")
	public final AzureBlobClient getBlobClient(Object oBlobName) {
		var blobName = MagikInteropUtils.fromMagikString(oBlobName);
		return new AzureBlobClient(_blobContainerClient.getBlobClient(blobName));
	}

	@MagikMethod("list_blobs()")
	public final Object listBlobs() {
		return wrapBlobItems(_blobContainerClient.listBlobs());
	}

	@MagikMethod("list_blobs_by_hierarchy()")
	public final Object listBlobsByHierarchy(@Optional Object oDirectory) {
		var directory = MagikInteropUtils.fromMagikString(oDirectory, "");
		if (!directory.isEmpty() && !directory.endsWith("/")) {
			directory += "/";
		}
		return wrapBlobItems(_blobContainerClient.listBlobsByHierarchy(directory));
	}

	public final Object listBlobsByHierarchy() {
		return listBlobsByHierarchy(null);
	}

	private Object wrapBlobItems(Iterable<BlobItem> blobItems) {
		List<AzureBlobItem> items = new ArrayList<>();
		for (BlobItem blobItem : blobItems) {
			items.add(new AzureBlobItem(blobItem));
		}
		return MagikVectorUtils.createMagikVector(items.toArray());
	}
}
