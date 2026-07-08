# eMudhra RDSA — Remote Document Signing (Demonstration)

This is an **open-source demonstration** of how to perform **hash-based remote PDF
signing**: the document hash is computed locally, sent to a signing API, and the
returned PKCS#7 signature is embedded back into the PDF. The signing key never
leaves the signing service.

## Disclaimer

> This project is provided **as a demonstration only**, to show how hash-based
> signing can be integrated with a signing API. It is published **"as is", without
> warranty of any kind**.
>
> **eMudhra accepts no responsibility or liability** for any use of this code, for
> any output it produces, or for any loss or damage arising from its use. You are
> solely responsible for how you use, modify, and deploy it.
>
> eMudhra's role is limited to **providing the API services** that perform the
> actual signing. This repository is not the signing service — it is sample
> integration code that calls such an API.

## Usage

Construct `RemoteSigning` with your **client ID** and the **API endpoint URL**,
build one or more `RDSAInput` documents, and call `sign()`:

```java
RemoteSigning signing = new RemoteSigning(clientId, rdsaUrl);
// or with a proxy:
// new RemoteSigning(clientId, rdsaUrl, proxyIP, proxyPort);
// new RemoteSigning(clientId, rdsaUrl, proxyIP, proxyPort, proxyUser, proxyPass);
// new RemoteSigning(clientId, rdsaUrl, proxyIP, proxyPort, proxyUser, proxyPass, logFolder, logType);

RDSAInput input = RDSAInputBuilder.builder(docBase64)
        .setAppearanceType(Enums.AppearanceType.Standard)
        .setSignedBy("Signer Name")
        .setReason("Invoice Signing")
        .setLocation("Bengaluru, India")
        .setPageTobeSigned(Enums.Page.LAST)
        .setCoordinates(Enums.Coordinates.Bottom_Right)
        .build();

List<RDSAInput> inputs = new ArrayList<>();
inputs.add(input);

ServiceReturn result = signing.sign(keyID, accessKey, txnID, tempFolder, inputs);
```

`keyID` and `accessKey` are credentials for the signing API and are supplied per
call to `sign()`. `tempFolder` may be empty to keep documents in memory.

See `src/RSDS.java` for a complete runnable example.

## Building

The project is an Ant/NetBeans project targeting Java 1.7. Builds are **plain
(unobfuscated) JARs**. With Ant configured:

```sh
ant jar        # produces dist/eMudhraRDSA.jar
```

To build the library JAR by hand without Ant (compile all sources, then package):

```sh
mkdir -p build/classes dist
CP=$(printf '%s:' lib/*.jar)
find src -name '*.java' > sources.txt
javac -encoding UTF-8 -source 1.7 -target 1.7 -cp "$CP" -d build/classes @sources.txt
# Bundle iText's non-class resources (fonts, localizations, cmaps):
( cd src && find . -type f ! -name '*.java' ! -name '*.form' -exec cp --parents {} ../build/classes/ \; )
jar cf dist/eMudhraRDSA.jar -C build/classes .
```

The compiled JAR contains the SDK plus the bundled iText (`esign.text`) and
emCastle (`org.emcastle`) classes. The other dependencies in `lib/` (Batik, XML
Graphics Commons, Gson, Commons IO) must be on the runtime classpath.

## Releases

Releases are produced automatically by GitHub Actions (`.github/workflows/release.yml`):
push a version tag (e.g. `git tag v1.1.0 && git push origin v1.1.0`) — or run the
**Build and Release** workflow manually — and it builds the JAR, assembles a
`*-with-dependencies.zip`, and publishes a GitHub Release with an auto-generated
changelog and release notes. See [`CHANGELOG.md`](CHANGELOG.md).

## License & Compliance

This project is licensed under the **GNU Affero General Public License v3.0
(AGPL-3.0)**. The full text is in [`LICENSE`](LICENSE).

The AGPL applies because this project includes and links third-party AGPL-licensed
code:

- **iText 5** (PDF engine) — bundled and repackaged under `src/esign/text/**`.
  iText 5 is licensed under the **AGPL-3.0**. Its license is also kept at
  `src/esign/text/AGPL.txt`. Because of iText's copyleft, the combined work must
  be distributed under the AGPL, and **if you run this software as a network
  service, you must make the corresponding source code available to its users**.
- **emCastle** (under `src/org/emcastle/**`) — a fork of the Bouncy Castle crypto
  libraries, originally distributed under the Bouncy Castle (MIT-style) license.

Other bundled dependencies in `lib/` (Apache Batik, Apache XML Graphics Commons,
Gson, Apache Commons IO) are distributed under the Apache License 2.0 and remain
under their own terms.

A full inventory of bundled/third-party components and their licenses is in
[`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md), with the license texts under
[`licenses/`](licenses/).

If you redistribute this software or offer it over a network, ensure you comply
with the AGPL-3.0 obligations — including providing complete corresponding source
code and preserving copyright and license notices.
