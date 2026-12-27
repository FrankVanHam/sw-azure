package com.fvh.sw.azure.support;

import java.util.ArrayList;
import java.util.List;

import com.fvh.sw.azure.engine.AzureBlobContainerClientEngine;
import com.fvh.sw.azure.engine.AzureBlobItemEngine;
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
	private final AzureBlobContainerClientEngine _blobContainerClient;

	AzureBlobContainerClient(AzureBlobContainerClientEngine blobContainerClient) {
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

	@MagikMethod("create_directory()")
	public final void createDirectory(Object oDirectoryPath) {
		var directoryPath = MagikInteropUtils.fromMagikString(oDirectoryPath);
		_blobContainerClient.createDirectory(directoryPath);
	}

	@MagikMethod("list_blobs()")
	public final Object listBlobs() {
		return wrapBlobItems(_blobContainerClient.listBlobs());
	}

	@MagikMethod("list_blobs_by_hierarchy()")
	public final Object listBlobsByHierarchy(@Optional Object oDirectory) {
		var directory = MagikInteropUtils.fromMagikString(oDirectory, "");
		return wrapBlobItems(_blobContainerClient.listBlobsByHierarchy(directory));
	}

	public final Object listBlobsByHierarchy() {
		return listBlobsByHierarchy(null);
	}

	private Object wrapBlobItems(Iterable<AzureBlobItemEngine> blobItems) {
		List<AzureBlobItem> items = new ArrayList<>();
		for (AzureBlobItemEngine blobItem : blobItems) {
			items.add(new AzureBlobItem(blobItem));
		}
		return MagikVectorUtils.createMagikVector(items.toArray());
	}
}
