# Storage

The `azure_blob_storage` module provides clients for Azure Blob Storage accounts,
containers, directories, and blobs.

### Creating a storage account and container

Preparation:
* Create the storage account `stswdevpubblobgwc001` and, for the server
  smoke test, `stswdevprivblobgwc001`.
* Create a container named `data` in each account used.
* Assign the required Azure role at account or container scope:
  * use "Storage Blob Data Contributor" to read, write, and delete blobs;
  * use "Storage Blob Data Reader" for read-only access.

Load the module:

```
sw_module_manager.load_module(:azure_blob_storage)
```

Create the credential and clients for the public smoke-test account:

```
_global cred << azure_credential.new_with_default_identity()
_global storage << azure_blob_service_client.new(
	cred,
	"stswdevpubblobgwc001")
_global container << storage.get_blob_container_client("data")
```

### Uploading and downloading a blob

Create a blob client from a container and a blob name. Uploading replaces an
existing block blob:

```
_global blob << container.get_blob_client("README.md")
blob.upload_from_file("README.md")
```

The upload path is relative to the Smallworld process's working directory;
run it from the repository root or use the absolute path to its `README.md`.
This overwrites the `README.md` blob if it already exists.

Download the blob to a local file:

```
blob.download_to_file("C:\temp\downloaded-example.txt")
```

The local file must be accessible to the Smallworld runtime. Downloading
overwrites an existing local file.

### Checking and deleting blobs

```
_if blob.exists()
_then
	write("Blob version: ", blob.get_version_id())
_endif

blob.delete()
```

`exists()` returns `_true` or `_false`. `get_version_id()` returns the blob
version ID or `_unset` if no version ID is available. `delete()` raises a
Java error if Azure rejects the delete operation.

### Listing blobs

List every blob in a container:

```
_for item _over container.list_blobs().fast_elements()
_loop
	write(item.name())
_endloop
```

List the immediate blobs and prefixes below a virtual directory:

```
_for item _over container.list_blobs_by_hierarchy("child").fast_elements()
_loop
	write(item.name(), " is prefix: ", item.is_prefix?())
_endloop
```

`list_blobs_by_hierarchy()` can be called without an argument to list the
container root. A trailing slash in the directory path is optional.
`azure_blob_item.name()` returns the blob name or hierarchy prefix.
`azure_blob_item.is_prefix?()` identifies whether an item is a prefix.

### Working with virtual directories

Azure Blob Storage does not maintain a physical directory hierarchy. The module
creates and removes virtual directories using a `.keep` placeholder blob.

Create a virtual directory:

```
container.create_directory("child/grandchild/grandgrandchild/")
```

The directory path must be relative to the container root, slash-separated,
and must not contain empty segments, "." or "..", or an absolute-path prefix.
An existing `.keep` blob is overwritten.

Delete an empty virtual directory:

```
container.delete_directory("child/grandchild/grandgrandchild/")
```

The directory can be deleted only when it contains no blobs other than its
optional `.keep` placeholder. Deleting an absent directory is a no-op.
Attempting to delete a non-empty directory raises
`:azure_blob_directory_not_empty`.

