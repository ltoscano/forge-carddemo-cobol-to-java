# batch-external-edges (#45): stopped before writing

Checked: dependency #44 is closed. `main` is green on its last code commit (`003fedc`, run 46927986114). The
commits after it change only `issues/**`.

Read: the issue, `FTPJCL.JCL`, `TXT2PDF1.JCL`, decisions S15, I8, I15, I16, JR1-JR10, JRR1-JRR3, the batch
module (`pom.xml`, `ServiceImages`, the `IT` classes), `destination/compose.yaml`, `destination/pom.xml`,
`lock/images.txt`, `lock/maven-dependencies.txt`, and the rules `spring-boot`, `base-images`,
`unpinned-images` and `lock-manifest` (`conformance/rules.yaml`, `conformance/scan.py:164-190, 340-366`).

Stopped (I15): S15 needs three things that live only in shared or protected files.

- An FTP server container for the test. Its image has to be pinned in `compose.yaml`, passed to the `test`
  service as `*_IMAGE`, and listed in `lock/images.txt`.
- An FTP client library.
- A PDF library.

Spring Boot 4.2.0 manages neither library. The rule `spring-boot` refuses a `<version>` or a `*.version`
property in any POM unless the property is listed in `conformance/version-overrides.allow`, which is
protected (`scan.py:344-365`). The exact change is in the comment on #45.

Written: nothing in the module. This note is the only file.
