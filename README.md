# sw-azure
Smallworld Azure integration

This repository contains tools for integrating Smallworld with Azure.
The azure_prd product is the main Smallworld product to load. This product is tested in release 5.3.5

<mark>At the moment only secret access to the key-vault is implemented.</mark><sub><br>Drop a message if you like other kinds of integration or better, fork the repo and add yourself.</sub>


## Key-vault integration
The module azure_secret_client contains a client implementation to acces key-vault secrets.
The first step is create credentials. Two types are supported:
* the system assigned managed_identity of the virtual machine, app service, function app, cloud shell, or AKS environment on Azure.
* a user assigned managed identity enabled.

Next is to create client that accesses a vault by name. You then have access to the secrets in that vault that your credentials provides access to.

Example:
```
# Load the product
smallworld_product.load_product_definition("C:\Users\beheerder\eclipse-workspace\azure_prd")
# load the module
sw_module_manager.load_module(:azure_secret_client)

# get the system assigned credentials of this virtual machine
credentials << azure_credential.new_with_managed_identify()

# create client to access the vault name "frankvaultnew"
client << azure_secret_client.new(credentials, "frankvaultnew")

# Get a secret from the vault
secret << client.get_secret("DATABRICKS-CLIENT-SECRET")
```

The methods may generate logging information on the prompt. If you need to surpress that, please add the java logging property  ```-Dorg.slf4j.simpleLogger.defaultLogLevel=ERROR``` to the Java launch arguments in your environment.bat.


## Building the java product
The easiert way to build the java code and copy the jar files to the correct location is to use build.bat in the java directory of the azure_prd product.
Make sure you edit the batch file to set your local java and maven environment.