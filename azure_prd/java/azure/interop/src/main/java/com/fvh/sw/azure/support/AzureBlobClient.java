package com.fvh.sw.azure.support;

import com.fvh.sw.azure.engine.AzureBlobClientEngine;
import com.gesmallworld.magik.commons.interop.annotations.ExemplarInstance;
import com.gesmallworld.magik.commons.interop.annotations.MagikExemplar;
import com.gesmallworld.magik.commons.interop.annotations.MagikMethod;
import com.gesmallworld.magik.commons.interop.annotations.Name;
import com.gesmallworld.magik.interop.MagikInteropUtils;

/**
 * Wraps an Azure Blob Storage blob client.
 */
@MagikExemplar(@Name("az_blob_client"))
public class AzureBlobClient {
	private final AzureBlobClientEngine _blobClient;

	AzureBlobClient(AzureBlobClientEngine blobClient) {
		_blobClient = blobClient;
	}

	@ExemplarInstance
	public static AzureBlobClient initialiseExemplar() {
		return new AzureBlobClient(null);
	}

	@MagikMethod("upload_from_file()")
	public final void uploadFromFile(Object oFilePath) {
		var filePath = MagikInteropUtils.fromMagikString(oFilePath);
		_blobClient.uploadFromFile(filePath);
	}

	@MagikMethod("download_to_file()")
	public final void downloadToFile(Object oFilePath) {
		var filePath = MagikInteropUtils.fromMagikString(oFilePath);
		_blobClient.downloadToFile(filePath);
	}
}
