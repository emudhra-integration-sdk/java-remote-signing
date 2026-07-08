# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

Per-release notes (with the list of commits) are also generated automatically on
the [GitHub Releases](../../releases) page by the build workflow.

## [1.1.1]

### Fixed
- Signing failed with `No message found for 1.not.found.as.resource` because the
  build bundled only `.class` files. The JAR now also includes iText's non-class
  resources (font `.afm` files, error localizations, cmaps).

## [1.1.0]

### Added
- Support for signing password-protected (encrypted) PDFs. Supply the PDF
  password via `RDSAInputBuilder.setPdfPassword(...)`.

## [1.0.0]

### Changed
- **Open-sourced** the project under the **GNU AGPL-3.0**.
- Removed the proprietary license-file mechanism. `RemoteSigning` now accepts the
  `clientId` and signing API URL directly via its constructor.
- Removed **ProGuard obfuscation** from the build; releases are plain JARs.

### Added
- `LICENSE` (AGPL-3.0), `THIRD-PARTY-NOTICES.md`, and per-dependency license texts
  under `licenses/`.
- GitHub Actions workflow that builds the JAR and publishes a GitHub Release with
  auto-generated release notes and a changelog on every version tag.

### Removed
- Committed build artifacts (the `dist/` folder); JARs are produced by the build.
