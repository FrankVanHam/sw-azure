# sw-azure
Smallworld Azure integration

This repository contains tools for integrating Smallworld with Azure.
The azure_prd product is the main Smallworld product to load. This product is tested in release 5.3.6.1

## Loading the product
Load the product and modules in the normal Smallworld way:
```
smallworld_product.add_product("C:\Users\beheerder\Documents\GitHub\sw-azure\azure_prd")
sw_module_manager.load_module(:azure_keyvault)
```


## Identity 
Most, if not all, services in Azure require you to provide an identity to access the service.
The module azure_credential provides tools for that.
Three types are supported:
* the system assigned managed identity of the virtual machine, app service, function app, cloud shell, or AKS environment on Azure.
* a user assigned managed identity. This is typically used when the same identity is shared over multiple resources.
* a developer managed identity. This is typically used during development when the user is working on a machine with no managed identity (like a local laptop)

Typical use:
### System Managed Identity
prep: 
* In Azure create a VM.
* on the VM activate the system assigned managed identity
```
_global cred << azure_credential.new_with_managed_identity()
```

### User Managed Identity
prep:
* Create a user managed identity: id-sw-dev-gwc-001
* note the client id: e.g. "4f4297be-ae63-49ed-86cf-ac98d953a158"
* Add the user managed identity to the VM
```
cred << azure_credential.new_with_client_id("4f4297be-ae63-49ed-86cf-ac98d953a158")
```

### Developer Managed Identity (Default)
The default identity uses a chain of different ways to retrieve the identity, including a System Managed Identity. That means that during development the developer can provide their own credentials and when deployed the system managed identity will be used.
prep:
* In Azure create a group e.g.: sg-sw-dev-smallworld-dev
* Add yourself to that group
* open command prompt
* login using the Azure cli:
1) "az login" or
2) "az login --username johndoe@contoso.com --password VerySecret" or  
3) "az login --help" for assistance
* you can close the command prompt. The identity is stored in the windows session until you logoff

```
_global cred << azure_credential.new_with_default_identity()
```

## Key-vault integration
The module azure_keyvault contains clients for Key Vault secrets and certificates. A client is linked to a key vault.

### creating a demo keyvault
prep:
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

### Certificates
prep:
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

## development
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
