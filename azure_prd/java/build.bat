REM Set Java and Maven according to your own environment.

CD azure_core
CALL mvn clean install dependency:copy-dependencies
CD ..\azure
CALL mvn clean install
CD ..