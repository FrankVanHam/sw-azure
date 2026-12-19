package com.fvh.sw.azure.support;

import com.azure.storage.blob.models.BlobItem;
import com.gesmallworld.magik.commons.interop.annotations.ExemplarInstance;
import com.gesmallworld.magik.commons.interop.annotations.MagikExemplar;
import com.gesmallworld.magik.commons.interop.annotations.MagikMethod;
import com.gesmallworld.magik.commons.interop.annotations.Name;
import com.gesmallworld.magik.interop.MagikInteropUtils;

/**
 * Wraps an Azure Blob Storage listing item.
 */
@MagikExemplar(@Name("az_blob_item"))
public class AzureBlobItem {
	private final BlobItem _blobItem;

	AzureBlobItem(BlobItem blobItem) {
		_blobItem = blobItem;
	}

	@ExemplarInstance
	public static AzureBlobItem initialiseExemplar() {
		return new AzureBlobItem(null);
	}

	@MagikMethod("get_name()")
	public final Object getName() {
		return MagikInteropUtils.toMagikString(_blobItem.getName());
	}

	@MagikMethod("get_is_prefix()")
	public final Object getIsPrefix() {
		Boolean isPrefix = _blobItem.isPrefix();
		return isPrefix == null ? null : MagikInteropUtils.toMagikBoolean(isPrefix);
	}
}
