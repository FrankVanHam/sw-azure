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

## development
for development environments the default identity is the better choice because you can use your own identity for identification with the "az login" command:
'''
credentials << azure_credential.new_with_default_identify()
'''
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
- Keep the trailing `*` in the bundle plugin's `Import-Package` instruction so required Java package imports are also detected automatically.
- Run `build.bat` in `azure_prd\java\markdown` to build the JAR and copy it and all the runtime dependency JARs into `azure_prd\libs`.
