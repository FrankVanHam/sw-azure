REM Set Java and Maven according to your own environment.
REM SET JAVA_HOME=C:\jdk-17
REM SET PATH="C:\apache-maven-3.8.9\bin";%PATH%

CD secrets_core
CALL mvn clean install dependency:copy-dependencies
CD target
COPY *.jar ..\..\..\..\azure_prd\libs

CD ..\..\secrets
CALL mvn clean install
cd target
COPY *.jar ..\..\..\..\azure_prd\libs

CD ..\..