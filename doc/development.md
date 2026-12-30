# development
for development environments the default identity is the better choice because you can use your own identity for identification with the "az login" command:
```
credentials << azure_credential.new_with_default_identify()
```
The default_identity() can be technically used for the production environment, but the most safe is using the managed_identity() so intruders can not circumvent the identity of the compute.

## Copy skills and OKF documents
- Generate Open Knowledge Format files for the sourcecode and conditions in the `.okf/` directory using the [sw-ai-dev](https://github.com/FrankVanHam/sw-ai-dev) product. This will substantially speedup AI agent development.
- Copy the magik skills from [sw-ai-dev](https://github.com/FrankVanHam/sw-ai-dev) product in the `.github/` directory.

## Java logging on the prompt
The methods may generate logging information on the prompt. If you need to surpress that, please add the java logging property  ```-Dorg.slf4j.simpleLogger.defaultLogLevel=ERROR``` to the Java launch arguments in your environment.bat.


