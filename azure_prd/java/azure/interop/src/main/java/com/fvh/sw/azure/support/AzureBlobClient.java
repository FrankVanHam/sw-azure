package com.fvh.sw.azure.support;

import com.fvh.sw.azure.engine.AzureBlobClientEngine;
import com.gesmallworld.magik.commons.interop.annotations.ExemplarInstance;
import com.gesmallworld.magik.commons.interop.annotations.MagikDocumentation;
import com.gesmallworld.magik.commons.interop.annotations.MagikExemplar;
import com.gesmallworld.magik.commons.interop.annotations.MagikMethod;
import com.gesmallworld.magik.commons.interop.annotations.MagikPragma;
import com.gesmallworld.magik.commons.interop.annotations.MagikPragma.ClassifyLevel;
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

	@MagikMethod("exists()")
	@MagikPragma(classifyLevel = ClassifyLevel.ADVANCED, topics = {"storage"})
	@MagikDocumentation(documentation = "Returns true if the blob exists, otherwise false. Azure failures are raised as java_error.")
	public final Object exists() {
		return MagikInteropUtils.toMagikBoolean(_blobClient.exists());
	}

	@MagikMethod("delete()")
	@MagikPragma(classifyLevel = ClassifyLevel.ADVANCED, topics = {"storage"})
	@MagikDocumentation(documentation = "Deletes the blob. Returns unset on success; Azure failures are raised as java_error.")
	public final void delete() {
		_blobClient.delete();
	}

	@MagikMethod("get_version_id()")
	@MagikPragma(classifyLevel = ClassifyLevel.ADVANCED, topics = {"storage"})
	@MagikDocumentation(documentation = "Returns the blob version ID, or unset if the blob has no version ID. Azure failures are raised as java_error.")
	public final Object getVersionId() {
		String versionId = _blobClient.getVersionId();
		return versionId == null ? null : MagikInteropUtils.toMagikString(versionId);
	}
}
