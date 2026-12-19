package com.fvh.sw.azure.support;

import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import com.gesmallworld.magik.commons.interop.annotations.ExemplarInstance;
import com.gesmallworld.magik.commons.interop.annotations.MagikExemplar;
import com.gesmallworld.magik.commons.interop.annotations.MagikMethod;
import com.gesmallworld.magik.commons.interop.annotations.Name;
import com.gesmallworld.magik.interop.MagikInteropUtils;

/**
 * The AzureBlobServiceClient class connects to a blob storage service account.
 */
@MagikExemplar(@Name("az_blob_service_client"))
public class AzureBlobServiceClient {
	private final BlobServiceClient  _blobServiceClient;

	public AzureBlobServiceClient(BlobServiceClient blobServiceClient) {
		_blobServiceClient = blobServiceClient;
	}

	@ExemplarInstance
	public static AzureBlobServiceClient initialiseExemplar() {
		return new AzureBlobServiceClient(null);
	}

	// This method returns a new instance of the blob service client on the storage account named oStorageAccount
	@MagikMethod("new()")
	public static AzureBlobServiceClient _new(Object self, Object oAzureCredential, Object oStorageAccount) {
		var storageAccount = MagikInteropUtils.fromMagikString(oStorageAccount);
		String keyVaultUri = "https://" + storageAccount + ".blob.core.windows.net/";
		var credentials = ((AzureCredential) oAzureCredential).getCredential();
		var blobServiceClient = new BlobServiceClientBuilder()
        .endpoint(keyVaultUri)
        .credential(credentials)
        .buildClient();
		return new AzureBlobServiceClient(blobServiceClient);
	}

	@MagikMethod("get_blob_container_client()")
	public final AzureBlobContainerClient getBlobContainerClient(Object oContainerName) {
        var containerName = MagikInteropUtils.fromMagikString(oContainerName);
        var containerClient = _blobServiceClient.getBlobContainerClient(containerName);
        return new AzureBlobContainerClient(containerClient);
	}
}
