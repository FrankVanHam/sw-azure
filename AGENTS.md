# AGENTS.md

This file provides guidance for AI agents interacting with this repository.

## Repository purpose

This repository exposes Azure Java SDK functionality to Smallworld Magik through Magik-Java interoperability.

## Repository layout

- `azure_prd/` is the main Smallworld layered product.
- `azure_prd/<module>/` contains a Magik integration module, including `module.def`, `load_list.txt`, and Magik sources.
- `azure_prd/java/azure/` contains the Java Maven and OSGi bundles.
- `azure_prd/libs/` contains the deployed support JAR bundles.
- `doc/` contains service-specific setup and usage documentation.
- `.okf/` is the authoritative source metadata and condition taxonomy.
- `smoketest.magik` is a manual smoke test against a development Azure environment.

## Development boundaries

- Implement Azure SDK behavior in Java under `azure_prd/java/azure/`.
- Expose that behavior to Smallworld as Magik methods, exemplars, packages, and conditions under `azure_prd/<module>/source/`.
- New modules must follow the existing `module.def`, `load_list.txt`, source load list, and Java dependency conventions.
- Magik modules require `com.fvh.sw.azure.support`; deploy `support-1.0.0.jar` and `support-engine-1.0.0.jar` together.
- Preserve existing `_package`, `$`, naming, and loading patterns unless the task explicitly changes those conventions.

## Build and validation

- Close Smallworld sessions that use the product before rebuilding Java bundles.
- Run `azure_prd\java\build.bat` to execute Maven and copy both support JARs into `azure_prd\libs\`.
- For direct Java validation, run `mvn clean install` or `mvn verify` from `azure_prd\java\azure\`.
- Validate Magik changes by loading the product and relevant modules in Smallworld.
- The repository does not currently provide a complete automated Azure integration test suite. Use `smoketest.magik` only in a development environment and do not claim Azure behavior is verified unless it was exercised against Azure or covered by a deterministic test.
- See `doc/building-java.md` for Java, Maven, and Smallworld interop prerequisites.

## Security and configuration

- Use `azure_credential.new_with_default_identity()` for development authentication through Azure sign-in.
- Prefer managed identity for Azure-hosted production environments.
- Never add credentials, connection strings, secrets, tenant-specific values, or environment-specific endpoints to source files.
- Use Azure Key Vault or App Configuration for secrets and managed settings.
- Keep logging free of credential material and sensitive configuration values.

## Domain and condition rules

- Consult `.okf/` before making domain or core Magik changes.
- The developer should have generated Open Knowledge Format files for the sourcecode and conditions in the `.okf/` directory using the [sw-ai-dev](https://github.com/FrankVanHam/sw-ai-dev) product. This will substantially speedup AI agent development.
- Read `.okf/magik-sources/index.md` for source metadata and `.okf/magik-conditions/index.md` for condition categories.
- If repository code conflicts with `.okf/`, treat `.okf/` as authoritative and surface the discrepancy.
- The developer should have copied the magik skills from [sw-ai-dev](https://github.com/FrankVanHam/sw-ai-dev) product in the `.github/` directory.
- Use existing Magik conditions consistently instead of raising generic `:error`.