# Key-vault integration
The module azure_keyvault contains clients for Key Vault secrets and certificates. A client is linked to a key vault.

## creating a demo keyvault
Preparation:
* Add the Key Vault `kv-sw-dev-gwc-001`.
* Permission model: Azure role-based access control
* Connectivity method: Public endpoint (all networks)
* Use Access control (IAM) to assign role "Key Vault Administrator" to yourself
* create a secret 'example-api-key' with value "AB1234567890YZ"
* Store the APIM subscription key in a secret named `subs-calculate` if
  running the APIM subscription example.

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
_global sec << cl.get_secret("Example-api-key")
"AB1234567890YZ"
```

## Certificates
Preparation:
* Create two self-signed certificates named `cert-sw-dev-001` and
  `cert-sw-dev-002`, with PKCS #12 and PEM content types.
assign access using Access Control (IAM):
* for a system managed identity, assign that identity the role "Key Vault Certificate User"
* for a user managed identity, assign that identity the role "Key Vault Certificate User"
* for a developer, assign the development group the rol "Key Vault Certificate User"

Load module `azure_keyvault` to download a public certificate:

```
sw_module_manager.load_module(:azure_keyvault)
_global cert_client << azure_certificate_client.new(cred, "kv-sw-dev-gwc-001")
cert_client.download_certificate(
	"cert-sw-dev-001",
	system.temp_file_name("cert-sw-dev-001.cer"))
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
_global saved_name << cl.download_certificate(
	"cert-sw-dev-001",
	system.temp_directory_name,
	"cert-sw-dev-001")
```

