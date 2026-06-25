# Third-Party Notices

This project is licensed under the **GNU AGPL-3.0** (see [`LICENSE`](LICENSE)). It
includes and/or depends on the third-party components listed below. Each remains
under its own license; full license texts are in the [`licenses/`](licenses/)
directory.

| Component | Where | License | Text |
|-----------|-------|---------|------|
| iText 5 (PDF engine) | bundled, repackaged as `src/esign/text/**` | AGPL-3.0 | [`licenses/iText-AGPL-3.0.txt`](licenses/iText-AGPL-3.0.txt) (also `src/esign/text/AGPL.txt`) |
| Bouncy Castle (forked as "emCastle") | bundled as `src/org/emcastle/**` | Bouncy Castle (MIT-style) | [`licenses/BouncyCastle.txt`](licenses/BouncyCastle.txt) |
| Apache Batik | `lib/batik-all-1.13.jar` | Apache-2.0 | [`licenses/Apache-2.0.txt`](licenses/Apache-2.0.txt) |
| Apache XML Graphics Commons | `lib/xmlgraphics-commons-2.4.jar` | Apache-2.0 | [`licenses/Apache-2.0.txt`](licenses/Apache-2.0.txt) |
| Apache Commons IO | `lib/commons-io-2.4.jar` | Apache-2.0 | [`licenses/Apache-2.0.txt`](licenses/Apache-2.0.txt) |
| Google Gson | `lib/gson-2.8.5.jar` | Apache-2.0 | [`licenses/Apache-2.0.txt`](licenses/Apache-2.0.txt) |
| W3C SVG DOM (`org.w3c.dom.svg`) | `lib/org.w3c.dom.svg-1.1.0.jar` | W3C Software and Document License | https://www.w3.org/copyright/software-license/ |
| Apache XML Commons External (`xml-apis-ext`) | `lib/xml-apis-ext-1.3.04.jar` | Apache-2.0 / W3C / SAX (public domain) | [`licenses/Apache-2.0.txt`](licenses/Apache-2.0.txt) |

## Copyleft notice (important)

Because **iText 5 is AGPL-3.0** and is compiled into this project, the project as a
whole is distributed under the **AGPL-3.0**. In particular, if you **run a modified
version of this software to provide a service over a network**, the AGPL requires
you to make the **complete corresponding source code** available to the users of
that service.

When redistributing or deploying, preserve all copyright and license notices and
comply with each component's terms.
