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
