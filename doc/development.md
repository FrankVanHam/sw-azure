# development
for development environments the default identity is the better choice because you can use your own identity for identification with the "az login" command:
```
credentials << azure_credential.new_with_default_identify()
```
The default_identity() can be technically used for the production environment, but the most safe is using the managed_identity() so intruders can not circumvent the identity of the compute.

## Java logging on the prompt
The methods may generate logging information on the prompt. If you need to surpress that, please add the java logging property  ```-Dorg.slf4j.simpleLogger.defaultLogLevel=ERROR``` to the Java launch arguments in your environment.bat.


