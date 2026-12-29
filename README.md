# sw-azure
Smallworld Azure integration

This repository contains tools for integrating Smallworld with Azure.
The azure_prd product is the main Smallworld product to load. This product is tested in release 5.3.6.1

## Loading the product
Load the product and modules in the normal Smallworld way:
```
smallworld_product.add_product("C:\Users\beheerder\Documents\GitHub\sw-azure\azure_prd")
sw_module_manager.load_module(:azure_keyvault)
sw_module_manager.load_module(:azure_blob_storage)
sw_module_manager.load_module(:azure_blob_storage)
sw_module_manager.load_module(:azure_apim)
```

The product contains the following modules:
* azure_credential: this module contains the code to identify with Azure. This is a base requirement for any interaction with Azure.
* azure_keyvault: this module provides support for reading, writing and listing secrets and certificates.
* azure_blob_storage: this module provides support for readling, writing and listing blobs (files) in the Azure blob storage.
* azure_apim: this module enables the java http module enabling access to APIs

# Identity

Azure services require an identity for authentication and the assigned roles or permissions determine authorization.
The `azure_credential` module provides credentials for Azure-hosted workloads and developer environments.

The following credential types are available:

* **Managed identity**: Uses the identity assigned to an Azure compute resource, such as a virtual machine, App Service, Function App, Cloud Shell, or AKS environment. This identity can be system-assigned or user-assigned.
* **Default identity**: Uses `DefaultAzureCredential` to select the first available identity. It can use environment variables or a managed identity, and it can fall back to developer credentials, including Azure CLI authentication through `az login`. The signed-in user or its group memberships may determine authorization. This credential works with Blob Storage, Key Vault, and APIM subscription-based authorization, but not with APIM app-role authorization.
* **Interactive app identity**: Uses an Azure App registration and interactive browser authentication. The credential identifies an Azure Application (representing your application) and delegates access to the signed-in user. This supports APIM authorization by app role as well as other delegated authorization scenarios.

## which one to use?
The general advice is that your sourcecode should detect if it is running in a VM server environment or in a local development environment.  
If you are running in a VM environment you should use **Managed identity**. In some companies even the developers work on a VM server, in that case this managed identity is all you need.  
If you are running in a development environment, that has no managed identity, then you could try to use **Default identity** and ask the Azure admin to assign appropriate rights for your group to access the resource in the development environment. If that works, fine. If security is more tight using app roles for fine authentication control, then you have ask the Azure admin to register an App in Azure for your application and set it up so you get delegated the roles and authentication you need.   
This document is not a Azure guideline document, so we trust your Azure admin to know how to handle this.

Typical use:
### System Managed Identity
Preparation: 
* In Azure create a VM.
* on the VM activate the system assigned managed identity
```
_global cred << azure_credential.new_with_managed_identity()
```

### User Managed Identity
Preparation:
* Create a user managed identity: id-sw-dev-gwc-001
* note the client id: e.g. "4f4297be-ae63-49ed-86cf-ac98d953a158"
* Add the user managed identity to the VM
```
cred << azure_credential.new_with_client_id("4f4297be-ae63-49ed-86cf-ac98d953a158")
```
### Developer Managed Identity (Default)
The default identity uses a chain of different ways to retrieve the identity, including a System Managed Identity. That means that during development the developer can provide their own credentials and when deployed the system managed identity will be used.  
Preparation:
* In Azure create a group e.g.: sg-sw-dev-smallworld-dev
* Add yourself to that group
* open command prompt
* login using the Azure cli:
1) "az login" or
2) "az login --username johndoe@contoso.com --password "VerySecret" or  
3) "az login --help" for assistance
* you can close the command prompt. The identity is stored in the windows session until you logoff

```
_global cred << azure_credential.new_with_default_identity()
```
### Interactive App Identity
The interactive app identity will popup a browser and let you use MFA and SSO to authenticate and further authorise as an Azure app that is representing your Smallworld application. 
Preparation:
* In Azure create an App registration for your Smallworld application.
* Assign your user (better: group) to it
* Assign delegation and user impersonations ar required

```
_global cred << azure_credential.new_for_interactive_browser(
		p_client_id,
		p_tenant_id,
		p_redirect_url,
		p_token_cache_name)
```
The token cache is optional. You could use it if you find that the browser authentication pops up too much during development.


# Key-vault integration
The module azure_keyvault contains clients for Key Vault secrets and certificates. A client is linked to a key vault.

## creating a demo keyvault
Preparation:
* add keyvault: e.g.: kv-sw-dev-gwc-001
* Permission model: Azure role-based access control
* Connectivity method: Public endpoint (all networks)
* Use Access control (IAM) to assign role "Key Vault Administrator" to yourself
* create a secret 'example-api-key' with value "AB1234567890YZ"

assign access using Access Control (IAM):
* for a system managed identity, assign that identity the role "Key Vault Secrets User"
* for a user managed identity, assign that identity the role "Key Vault Secrets User"
* for a developer, assign the development group the rol "Key Vault Secrets User"

Example:
```
# get the system assigned credentials of this virtual machine
_global cred << azure_credential.new_with_managed_identity()
# create client for the particular keyvault
_global cl << azure_secret_client.new(cred, "kv-sw-dev-gwc-001")
# get the secret
_global sec << cl.get_secret("example-api-key")
"AB1234567890YZ"
```

## Certificates
Preparation:
* create two self-signed certificate (as an example) with PKCS #12 and PEM as Content Type. Name them kv-sw-dev-gwc-001, kv-sw-dev-gwc-002.
assign access using Access Control (IAM):
* for a system managed identity, assign that identity the role "Key Vault Certificate User"
* for a user managed identity, assign that identity the role "Key Vault Certificate User"
* for a developer, assign the development group the rol "Key Vault Certificate User"

Load module `azure_keyvault` to download a public certificate:

```
sw_module_manager.load_module(:azure_keyvault)
_global cert_client << azure_certificate_client.new(cred, "kv-sw-dev-gwc-001")
cert_client.download_certificate("example-certificate", "C:\temp\certificate.cer")
```

The credential needs permission to read certificates. The download overwrites
an existing file.

The `azure_secret_client` can also inspect and download a certificate's
associated secret using `get_certificate_content_type(name)` and
`download_certificate(name, directory, file_name)`. Supply a file name without
an extension; the download returns the path including the directory and the
`.pfx` or `.pem` extension, according to the secret's content type. This
requires permission to read secrets. PKCS#12 and PEM secrets may contain
private keys; protect the downloaded file. The download overwrites an existing file and raises an error
for unsupported content types.

```
_global saved_name << cl.download_certificate("example-certificate", "C:\temp", "certificate")
```

# Storage

The `azure_blob_storage` module provides clients for Azure Blob Storage accounts,
containers, directories, and blobs.

### Creating a storage account and container

Preparation:
* Create a storage account, e.g.: stswdevgwc001
* Create a container in the storage account, e.g.: data
* Assign the required Azure role at account or container scope:
  * use "Storage Blob Data Contributor" to read, write, and delete blobs;
  * use "Storage Blob Data Reader" for read-only access.

Load the module:

```
sw_module_manager.load_module(:azure_blob_storage)
```

Create the credential and clients. Replace the account and container names in
the example with the names created in Azure:

```
_global cred << azure_credential.new_with_default_identity()
_global storage << azure_blob_service_client.new(
	cred,
	"stswdevgwc001")
_global container << storage.get_blob_container_client("data")
```

### Uploading and downloading a blob

Create a blob client from a container and a blob name. Uploading replaces an
existing block blob:

```
_global blob << container.get_blob_client("reports/example.txt")
blob.upload_from_file("C:\temp\example.txt")
```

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
_for item _over container.list_blobs_by_hierarchy("reports").fast_elements()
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
container.create_directory("reports/2026")
```

The directory path must be relative to the container root, slash-separated,
and must not contain empty segments, "." or "..", or an absolute-path prefix.
An existing `.keep` blob is overwritten.

Delete an empty virtual directory:

```
container.delete_directory("reports/2026")
```

The directory can be deleted only when it contains no blobs other than its
optional `.keep` placeholder. Deleting an absent directory is a no-op.
Attempting to delete a non-empty directory raises
`:azure_blob_directory_not_empty`.

# APIM
The module azure_apim does not contain magik code, it loads the core Smallworld HTTPS module.
Details of how to connect to you Azure API management system should be provided by your Azure admin.

Examples:
## Access using app roles
Note that we require an interactive browser login to authorise as an Azure app.
Use the api resource id to request delegated acccess to the API.
The API resource must include the permission at the end: use `/.default` when
no named permission is known, or a named permission such as
`/Calculator.Access`. The permission is mandatory and is not appended
automatically.
```
_pragma(classify_level=restricted, topic={testing})
_method azure_smoke_test.run_apim_app_role_tests(p_cred)
	##
	_local api_resource << "api://83b35f89-26d3-4806-8958-206af45ce186/Calculator.Access"
	_local accessToken << p_cred.get_access_token(api_resource)
	_local hses << http.new("https://apim-sw-dev-gwc-01.azure-api.net/calculator/Calculate?a=1&b=1&operation=add")
	_local json_string << hses.get({"Authorization", "Bearer "+ accessToken})
	_local json << json_decoder.new().parse_string(json_string)
    write("1 + 1 = ", json[:result])
_endmethod
$
```

## Access using simple subscription token
```
_pragma(classify_level=restricted, topic={testing})
_method azure_smoke_test.run_apim_subscription_tests(secret_client)
	# retrieving a secret from Key Vault and using it to call the APIM endpoint
    # The secret was provided by your Azure admin
	_local subscription_id << secret_client.get_secret("subs-calculate")
	_local hses << http.new("https://apim-sw-dev-gwc-01.azure-api.net/calculator-easy/Calculate?a=1&b=1&operation=add")
	_local json_string << hses.get({"Ocp-Apim-Subscription-Key", subscription_id})
	_local json << json_decoder.new().parse_string(json_string)
	_write("1 + 1 = ", json[:result])
_endmethod
$
```

# development
for development environments the default identity is the better choice because you can use your own identity for identification with the "az login" command:
```
credentials << azure_credential.new_with_default_identify()
```
The default_identity() can be technically used for the production environment, but the most safe is using the managed_identity() so intruders can not circumvent the identity of the compute.

## Java logging on the prompt
The methods may generate logging information on the prompt. If you need to surpress that, please add the java logging property  ```-Dorg.slf4j.simpleLogger.defaultLogLevel=ERROR``` to the Java launch arguments in your environment.bat.


# building the Java product
- Install the exact java version required for the Smallworld product you are planning to support
    - Update the maven.compiler.source and target accordingly
- Make sure JAVA_HOME is set and java is executable for the prompt
- Make sure Maven is installed. This product is created with maven 3.10.3 but other version should work too
- Make sure mvn is executable from the prompt
- Install the Smallworld interop java file in the local maven repository. As example:
'''mvn install:install-file -Dfile=C:\Applications\Smallworld\5.3.6.1\electric_office\core\libs\com.gesmallworld.magik.interop-5.3.6.1-80.jar -DgroupId=sw.magik.local -DartifactId=interop -Dversion=5.3.6.1-80 -Dpackaging=jar'''
- Install the Smallworld common java file in the local maven repository. As example:
'''mvn install:install-file -Dfile=C:\Applications\Smallworld\5.3.6.1\electric_office\core\libs\com.gesmallworld.magik.commons-5.3.6.1-80.jar -DgroupId=sw.magik.local -DartifactId=commons -Dversion=5.3.6.1-80 -Dpackaging=jar'''
- The Smallworld commons and interop bundles are provided by the target installation. Azure's optional OS broker and Jackson XML mapper are not bundled; those features require their respective providers.
- Close Smallworld sessions using the product before rebuilding. Run `build.bat` in `azure_prd\java` to build and copy both `support-1.0.0.jar` and `support-engine-1.0.0.jar` into `azure_prd\libs`. The support bundle contains the Magik wrappers; the engine bundle contains the Azure dependencies.
- Deploy both bundles together. The existing modules continue to require `com.fvh.sw.azure.support`; OSGi resolves the engine through its package import. Keep obsolete versions and loose dependency JARs outside the scanned `libs` directory.
- After restarting Smallworld, load the Azure modules and exercise the credential, Key Vault and Blob Storage operations used by your application.
