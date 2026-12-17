REM Set Java and Maven according to your own environment.

CD secrets_core
CALL mvn clean install dependency:copy-dependencies
CD ..\secrets
CALL mvn clean install
CD ..