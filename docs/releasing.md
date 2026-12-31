# Release process

The 0.13.0 SDK pins [core `v0.13.0`](https://github.com/aimalygin/xray-rust/releases/tag/v0.13.0),
annotated tag `c92b18fc1f8d054dda2aef2665ca11e8ab0254bc` on commit
`dba184baeceabfc6eb9864177e7da8d9d2254423` and tree `b8030b03fabdffbaf2e9a8723833665baee6daca`.
It has the same header, module map and native adapter sources as
the measured SDK commit `298ee0482d4fb55b4055529ccedfc159798b6b37`.
The C ABI is 1.20. [Full CI](https://github.com/aimalygin/xray-rust/actions/runs/52632167947),
[evidence validation](https://github.com/aimalygin/xray-rust/actions/runs/52876272402)
and [tag CI](https://github.com/aimalygin/xray-rust/actions/runs/52884473849) passed.
The evidence ZIP has SHA-256 `0edec53f6ae4bbce6010583f159984e4f9b4a07825599f1e7387da1d5c1d3ce1`.

The [device report](https://github.com/aimalygin/xray-rust/blob/335f5bea29d97a8a0ba80138b7c54a74cf0cdb40/docs/device-results/2026-12-30-v0130-candidate/README.md)
includes all attempts and limitations. The Samsung has no cellular service, so
both Android backends skipped the cellular transitions, and Wi-Fi was switched
off and on under the VPN instead. The phones ran test applications built around
the candidate core, not this package.

[Release run 52908531383](https://github.com/aimalygin/xray-rust-mobile/actions/runs/52908531383)
published the [SDK](https://github.com/aimalygin/xray-rust-mobile/releases/tag/v0.13.0),
GitHub Packages and Maven Central on 2026-12-31. The annotated tag points to
`b86bb5aa2a6ad5f85ab26541b598c025a5bcbf75`. Clean consumers passed.

- SwiftPM resolved exactly 0.13.0 at that commit. A release build on macOS
  loaded the XCFramework, reported C ABI 1.20, started a core with a Hysteria
  limit of 1024 TCP streams and called `networkChanged()`. The archive matched
  the SwiftPM checksum
  `c32d7e5008c64b15c410261ba75244a9d676e3ef467a4937d0e9c5879693b882`.
- Gradle resolved `io.github.aimalygin:xray-rust-mobile:0.13.0` from Central
  with a fresh cache and strict dependency verification. The minified APK
  passed manifest, JNI mapping and native library checks on all four ABIs.
  The AAR matched the GitHub asset with SHA-256
  `dad60d16ea4575093f48f582254dfddb49e471138e80df9fab66f5964ba0f7a4`.
  The POM, Gradle metadata, sources and Javadoc matched the release bundle.

The 0.12.0 SDK pins [core `v0.12.0`](https://github.com/aimalygin/xray-rust/releases/tag/v0.12.0),
annotated tag `1c5b5f93110bdbaa9fba2994635689ad3b6ef3cd` on commit
`166e1537fc4fe1bd0e7a54f09a10cb5963c751bc` and tree `c348a499edbc6058271967f00408971d0c04ebda`.
It has the same header, module map and native adapter sources as
the measured SDK commit `b86a705aba6da0800f80f400c9ae731d87f90349`.
The C ABI is 1.19. [Full CI](https://github.com/aimalygin/xray-rust/actions/runs/49917526536),
[evidence validation](https://github.com/aimalygin/xray-rust/actions/runs/50081876416)
and [tag CI](https://github.com/aimalygin/xray-rust/actions/runs/50094686563) passed.
The evidence ZIP has SHA-256 `ebf7bb9990d820666eac4825f7afe614f0a9d2927ed621ce3b298dea05d76205`.

The [device report](https://github.com/aimalygin/xray-rust/blob/af86f749acfa00291a1169d82b4db9a4a21924e0/docs/device-results/2026-12-17-v0120-candidate/README.md)
includes all attempts and limitations. Both Android backends skipped the
cellular transitions. The iPhone comparison used a test REALITY profile
in XrayClient, with a before/after control for #461. There was no direct
0.11.0 phone baseline or Ookla Multi run on the affected connection.

[Release run 50141588364](https://github.com/aimalygin/xray-rust-mobile/actions/runs/50141588364)
published the [SDK](https://github.com/aimalygin/xray-rust-mobile/releases/tag/v0.12.0),
GitHub Packages and Maven Central on 2026-12-17. The annotated tag points to
`be69443df7df172488b3d7b5398600cf7d97e2fa`. Clean consumers passed.

- SwiftPM resolved exactly 0.12.0 at that commit. A release build on macOS
  loaded the XCFramework, reported C ABI 1.19 and accessed the five new
  TUN counter key paths. The archive matched the SwiftPM checksum
  `6204a359fe5be3e602e350acf8aa35c12f43e089dbadcec7edb2678f0abaa8df`.
- Gradle resolved `io.github.aimalygin:xray-rust-mobile:0.12.0` from Central
  with a fresh cache and strict dependency verification. The minified APK
  passed manifest, JNI mapping and native library checks on all four ABIs.
  The AAR matched the GitHub asset with SHA-256
  `cfa4204951dc9c132a9a36acd657340fba95b07e7eacc84f5980b6727e9d11e5`.
  The POM, Gradle metadata, sources and Javadoc matched the release bundle.

The 0.11.0 release requested on 2026-11-29 pins core `v0.11.0` (tag object
`e7fbccaf8de6dd52d98b31e5f96f73de1f8d26f3`), commit `fbe58be6056c8ab8417e651dd7fef9e4ffdfbbbb` (tree
`5fe9cb7f17b93ada2caaea4a497fc09f1b98d35b`), the merge commit of core #394. C
ABI is 1.18, as synchronized from core `d481fdf`; the module map is unchanged
since then and the FFI header gains only a comment. Both projects carry version
0.11.0. The candidate passed [full
CI](https://github.com/aimalygin/xray-rust/actions/runs/46578551614), and its
exact-candidate archive (SHA-256
`ad11b810422ea46659fc9800d1e40ad0d9842d31d51e3b15356291c79ed7bf09`) passed [the
evidence
workflow](https://github.com/aimalygin/xray-rust/actions/runs/46708774210). The
owner explicitly authorized publication with the documented limitations on
2026-12-01; see the [0.11.0
decision](https://github.com/aimalygin/xray-rust/blob/409929086deec2b07d7dc6892c263e1cd5fe43ae/docs/releases/v0.11.0-owner-decisions.json).
Every device run was made on this candidate. The first candidate, `602501c`
(core #388), was superseded before its tag by the Hysteria2 UDP session fix.
Canonical artifact provenance, checksums and published-consumer checks remain
required.

The 0.10.1 release requested on 2026-11-16 pins core `v0.10.1` (tag object
`dce2ba1b35824225089c4f4b53c73cf629c1e875`), commit
`3cef7c42c2fd296afd27ab0b6435c632842e1a26` (tree
`d430ce5f1c106b48ba9ecc55a25455f0a201c50f`). It is a patch release: C ABI 1.17,
the FFI header and the synchronized sources are those of 0.10.0, and both
projects carry version 0.10.1. The candidate passed
[full CI](https://github.com/aimalygin/xray-rust/actions/runs/44003926752), and
its exact-candidate archive (SHA-256
`108330e340fd33b6aa357adc8814342d07deb4dffb79a97794076c865f805652`) passed
[the evidence workflow](https://github.com/aimalygin/xray-rust/actions/runs/44335212229).
The owner explicitly authorized publication with the documented limitations on
2026-11-18; see the
[0.10.1 decision](https://github.com/aimalygin/xray-rust/blob/048e3e15b665162ce628eef2d1d4910a5e8dea2f/docs/releases/v0.10.1-owner-decisions.json).
The Android network change and lock/wake are not tested, and three device runs
count from 0.10.0's build. An earlier release commit,
`264efdc982b3e1ac4af1f9e1960e560841a0d59e`, was superseded before anything was
pinned here: it carried TUN TCP sniffing, which the owner moved to 0.11.0.
Canonical artifact provenance, checksums and published-consumer checks remain
required.

The 0.10.0 release requested on 2026-11-11 pins core `v0.10.0` (tag object
`f8155747923cf2a35f0ef231179f328d157a4298`), commit
`7eb199bba2562659fdbf0bcde9820e016dd8530c` (tree
`b637ff77211f6dc1aa865779d42b0325a7c7cc86`), and synchronizes C ABI 1.17. The
candidate passed [full CI](https://github.com/aimalygin/xray-rust/actions/runs/43748376213),
and its exact-candidate archive (SHA-256
`5e15a1341d2e89a4b49db2e490883eb328283db43ec21c03f20a6ce31ffdd459`) passed
[the evidence workflow](https://github.com/aimalygin/xray-rust/actions/runs/43768546896).
The owner explicitly authorized publication with the documented limitations on
2026-11-15; see the
[0.10.0 decision](https://github.com/aimalygin/xray-rust/blob/b9eebe06c5999a5033db16c95ee1cc9481a927a0/docs/releases/v0.10.0-owner-decisions.json).
The Android network change and lock/wake are not tested, and the iPhone's LAN
runs count from the third candidate's build. Three earlier candidates were
superseded: `9455450d83583ab1f2f7ffec8dc0a2d6dc8b571a` (#49), whose adapters
did not start a simplified-form VLESS outbound;
`4a61b057e97042396ec1a03fa8a0699919c42d64` (#50), whose `xicmp` mask did not
work inside an Apple Network Extension; and
`706a766cb68c0a2d571d0c0c3532d7cd508cc34c` (#51), whose MASQUE tunnel lost a
DNS answer when an iPhone returned from cellular to Wi-Fi. Failures and
original identities remain intact. Canonical artifact provenance, checksums
and published-consumer checks remain required.

The 0.9.0 release requested on 2026-11-01 pins core `v0.9.0`, commit
`30928ad51b4a434546cf143f8e385a8746523172` (tree
`e55a6c3f021643bd507a611c247f2781aaabbb83`), and synchronizes C ABI 1.15. The
exact-candidate archive passed
[the evidence workflow](https://github.com/aimalygin/xray-rust/actions/runs/41562578452).
The owner explicitly authorized publication with the documented limitations;
see the [0.9.0 decision](https://github.com/aimalygin/xray-rust/blob/d20dd13f78a98cdee77b60747d1571d006d91b80/docs/releases/v0.9.0-owner-decisions.json).
Failures and original identities remain intact. Canonical artifact provenance,
checksums and published-consumer checks remain required.

The 0.8.1 release requested on 2026-10-18 pins core
`5b61eee201fac8639cb1dac0349e34af65db90f7` and synchronizes ABI 1.12 plus the
Apple startup-probe fix. The fresh exact-candidate archive passed
[the evidence workflow](https://github.com/aimalygin/xray-rust/actions/runs/39182739969).
The owner explicitly authorized publication with the documented SS2022 WAN
PMTU/remote-EOF limitations and unconfirmed 5% latency bound; see the
[0.8.1 decision](https://github.com/aimalygin/xray-rust/blob/6682065/docs/releases/v0.8.1-owner-decisions.json).
Failures and original identities remain intact. Canonical artifact provenance,
checksums and published-consumer checks remain required. The SDK's Android
packaging toolchain is pinned independently of the core reference-app toolchain.

For the 0.8.0 preparation requested on 2026-10-11, the owner explicitly defers
further iPhone Hysteria startup-failure diagnosis and calibrated 5% performance
confirmation. The [core decision record](https://github.com/aimalygin/xray-rust/blob/fcce4be2771c1fb3f11e9503741d39a4d8df314e/docs/releases/v0.8.0-owner-decisions.json)
preserves failed/not-confirmed outcomes. This does not waive other evidence,
immutable source pins, canonical artifacts or package-consumer checks.

Mobile releases are two-phase because a remote SwiftPM binary target must
contain the SHA-256 checksum of the exact ZIP stored at its tagged URL. Release
versions are either stable `MAJOR.MINOR.PATCH` or release candidates
`MAJOR.MINOR.PATCH-rc.N`, where `N` is a positive canonical integer. Build
metadata and other prerelease identifiers are not accepted.

An RC is deliberately a GitHub-only prerelease. It publishes the verified
XCFramework, standalone AAR, checksums, notices, and provenance manifest, but
never a Maven repository archive or remote Maven coordinate.

## Repository setup

Configure GitHub Actions to allow this repository to write packages and to
create pull requests. For stable versions, the release workflow publishes the
five unsigned Gradle artifacts to GitHub Packages as an authenticated mirror.
The Maven Central workflow, which the release workflow calls after finalizing a
stable release, signs the immutable stable release bundle and is the public
Android distribution path. Neither path accepts RC versions.
Enable immutable GitHub releases before publishing a public version. Apple
release artifacts must be built with the
Xcode version locked in `release/toolchains.env`; using another selected Xcode
is allowed only for local non-release builds and cannot produce the locked
release.

The prepare workflow artifact is retained for 30 days. The tag workflow only
publishes the exact locked Apple archive after rechecking its checksum and
structure; a separate job rebuilds the sources and tests the Apple products.

Enable **Settings → Actions → General → Workflow permissions →
Allow GitHub Actions to create and approve pull requests** for automatic
checksum-PR creation. If that setting is intentionally disabled, the Prepare
workflow still passes: it pushes
`release/v${version}-artifact-${GITHUB_RUN_ID}-${GITHUB_RUN_ATTEMPT}` and
leaves a warning and a compare link in the run summary. Open that branch
against `main` manually, verify that only `Package.swift` and
`release/artifacts.env` changed, and merge it before tagging.

## Maven Central setup

GitHub Packages remains an authenticated mirror produced by the release
workflow. Maven Central is the public consumer target. Its owner-approved
workflow reuses the immutable Maven bundle attached to an existing stable
release; the release workflow calls it after finalizing the GitHub release, and
a manual dispatch remains for retries.

1. Sign in to the [Central Publisher Portal](https://central.sonatype.com/) with
   the GitHub account that owns `aimalygin`. Verify that the automatically
   provisioned namespace `io.github.aimalygin` is present.
2. Generate a Central user token and add its username and password to the
   `maven-central` GitHub environment as `MAVEN_CENTRAL_USERNAME` and
   `MAVEN_CENTRAL_PASSWORD`.
3. Add an ASCII-armored OpenPGP private key and its passphrase as
   `MAVEN_SIGNING_KEY` and `MAVEN_SIGNING_PASSWORD` in the same environment.
   Publish the corresponding primary public key to a Central-supported key
   server such as `keyserver.ubuntu.com`; do not sign with a signing subkey.
4. Protect the environment with required reviewer approval. A stable tag's
   release run waits for that approval after finalizing the GitHub release and
   then publishes automatically. A secret-free preflight rejects RC and
   malformed tags before the protected environment is entered. For a retry,
   dispatch **Publish Maven Central** with the existing stable tag; leave
   `automatic` disabled to inspect the validated deployment in the Portal and
   publish it there.

The workflow removes repository-level `maven-metadata.xml`, adds the required
Javadoc artifact, regenerates checksums, signs every version artifact, uploads
the bundle through the official Central Publisher Portal API, and waits up to
45 minutes for a validated or published state. If that wait times out, Central
may still publish the bundle: check the deployment in the Portal first. Maven
Central is immutable, so never retry a version that has already reached
`PUBLISHED`.

Current 0.8.0 evidence (2026-10-12): the exact core `fcce4be` archive passed
[the GitHub evidence gate](https://github.com/aimalygin/xray-rust/actions/runs/38288094780).
The [physical and performance report](https://github.com/aimalygin/xray-rust/blob/5f155084ec1c7ff7e6d403fe3d7ce3ff70f0de18/docs/device-results/2026-10-12-v08-candidate/README.md)
retains all original failures and source identities. Android issue #56 remains
open by explicit owner decision; iPhone Hysteria and calibrated 5% confirmation
remain deferred. Apple WAN passes Trojan/VMess with the default peer; SS2022
passes only with the documented native-server UDP PMTU workaround. Android
network/lock checks remain not tested. Fresh Apple RSS/footprint limits pass.
This metadata-only commit changes the candidate source pin to its verified
annotated `v0.8.0` tag without changing the core commit/tree, adapter sources,
FFI/JNI, or native runtime. The measured SDK source remains `12fdfa1`; canonical
artifact preparation and package-consumer checks still follow the steps below.

## Prepare

### Candidate core source before the public tag

For stable or RC preparation, `release/core.env` may set `XRAY_RUST_REF_KIND=commit`,
leave `XRAY_RUST_TAG` and `XRAY_RUST_TAG_OBJECT` empty, and pin a clean exact
core commit/tree plus the existing file hashes. `check-release.sh --prepare`
and source builds/tests accept that explicit candidate mode. There is no
branch-based or dirty-source release fallback.

Canonical Apple preparation, generated/strict release validation and publication
require `XRAY_RUST_REF_KIND=tag` (the default for old locks) and the matching
annotated core release tag. After the core passes CI and exact-candidate device
evidence and publishes its matching release tag, replace the candidate lock with the
verified tag object and release commit/tree before preparing Apple artifacts.
Do not create an early public core tag simply to satisfy the mobile lock.

The version selector chooses `v08-release-evidence.yml` for 0.8,
`v07-release-evidence.yml` for 0.7 and the existing v0.6 workflow for 0.6.
Each binds to the locked core repository, commit/tree and an unexpired
successful evidence artifact. v0.8 requires schema-4 evidence for Trojan,
Shadowsocks 2022 and VMess on Apple and both Android paths, including the
required import, network/lifecycle, resource and performance checks. See the
[v0.8 release readiness checklist](https://github.com/aimalygin/xray-rust/blob/fcce4be2771c1fb3f11e9503741d39a4d8df314e/docs/v08-release-readiness.md).
The current development pin is not accepted release evidence, and the 0.7
exceptions do not carry over. v0.7 requires fresh
Apple/Android protocol lifecycle coverage, including FileDescriptor and PacketPump.
Candidate source checks and old device reports do not establish release acceptance.

The [2026-10-03 iPhone candidate report](https://github.com/aimalygin/xray-rust/blob/fcce4be2771c1fb3f11e9503741d39a4d8df314e/docs/device-results/2026-10-03-iphone17-v08/README.md)
uses core `de339981` and SDK `0148543`: LAN protocol/cipher checks and bounded
Trojan/VMess WAN transitions passed. SS2022 WAN passed only with an explicit
diagnostic fragmentation relay after the original path failed on IPv6 UDP;
Go controls reproduced the size/DF-dependent loss. The report preserves that
condition and all failures. It does not close the full Apple/Android or schema-4
gate, and neither the development core pin nor artifact locks changed.

The [2026-10-04 iPhone follow-up](https://github.com/aimalygin/xray-rust/blob/fcce4be2771c1fb3f11e9503741d39a4d8df314e/docs/device-results/2026-10-04-iphone17-lifecycle-resources/README.md)
adds startup cancellation, rapid restart, bounded extension CPU/memory and
legacy controls on iOS 27.0.1. It uses the same release Rust library and vendored
SDK sources, plus DEBUG-only reference-app instrumentation. The original Trojan
timeout and two intermittent WireGuard failures are retained alongside passing
controls; these observations do not close clean legacy/performance acceptance.
The runtime pin, source snapshots and artifact locks are unchanged.

The [same-device 0.7/0.8 WireGuard comparison](https://github.com/aimalygin/xray-rust/blob/fcce4be2771c1fb3f11e9503741d39a4d8df314e/docs/device-results/2026-10-04-iphone17-wg-baseline/README.md)
passed three alternating invocations per version and three further Trojan
lifecycle invocations. Earlier failures did not recur under diagnostics, but
their causes remain unresolved. The CI relay accounting fix changes only a
Rust test; neither these results nor that fix require a native runtime repin.

The [direct SS2022 UDP/MTU investigation](https://github.com/aimalygin/xray-rust/blob/753acd1b2ec018a97a167a5ce2c057bd078ce287/docs/device-results/2026-10-04-iphone17-ss2022-mtu/README.md)
reproduces the loss in Go and on iPhone and localizes the detailed boundary
failure to the return path after DF replies leave the server. Changing only
the temporary native Xray UDP socket to permit fragmentation passes 56/56
Go boundary trials, 40/40 iPhone size trials and direct Wi-Fi/cellular/Wi-Fi
plus lock/wake, without a relay. A persistent production-path configuration
and the exact dropping hop remain unvalidated. This adds DEBUG reference-app
instrumentation and evidence only; the runtime pin, canonical source snapshots
and artifact locks remain unchanged. Failed default controls remain recorded.

The [ordered reliability/deployment follow-up](https://github.com/aimalygin/xray-rust/blob/7aaf9a5bd07d174145aaf004530402483bf0b57f/docs/device-results/2026-10-04-iphone17-reliability-deployment/README.md)
passes five further WireGuard smoke and five Trojan lifecycle invocations, with
210 TCP / 140 UDP echoes matched at the backend. Earlier failure causes remain
unresolved. An optional server-only SS2022 startup hook reapplies the socket
policy on five starts including two restarts, without a resident helper. WAN
controls cover all three ciphers but retain failed trials: ChaCha Go 40/44,
AES-128 iPhone 38/40, and a later AES-128 Go 43/44 including a lost unfragmented
reply. AES-256 Go 44/44 and iPhone 40/40 pass; ordinary AES-128 iPhone smoke also
passes. This validates restart persistence, not universal WAN reliability or
production deployment. No native/SDK source, core pin or artifact lock changes
are required; full device and schema-4 acceptance remain open.

On 2026-10-04 the owner deferred further SS2022 UDP-loss investigation and
directed work to continue with other acceptance. Preserve the failures and path
conditions as known limitations. The [evidence assembly inventory](https://github.com/aimalygin/xray-rust/blob/1388c613971c8785f22107e2fac6be85f956e388/docs/v08-release-evidence.md)
lists remaining physical Android, Apple shared-scenario and calibrated sample
work. No validator exception, native repin or release authorization is implied.
Before the regression-report changes, ordinary CI passed core `3c7b162`
([run](https://github.com/aimalygin/xray-rust/actions/runs/37253541471)) and SDK
`90355c5` ([run](https://github.com/aimalygin/xray-rust-mobile/actions/runs/37253545430));
these source checks are separate from device/release qualification.

The Android PacketPump follow-up advances the development source pin to
`0d788564d85505ba0e2778320a561bc3d6500346` (tree
`f71235a8b17a5e5e88809ada36ce4efc19f29b00`) and synchronizes `XrayVpnService`.
An empty nonblocking TUN read now waits for readiness with a bounded `Os.poll`
instead of spinning. Packet buffers and the public API are unchanged. Earlier
Android/iPhone measurements retain native revision `de339981`; the Android
follow-up uses that exact native/JNI binary with a separately hashed updated
Kotlin adapter. These observations are not an exact-new-pin release manifest.
Reassess candidate evidence after the adapter change; artifact locks remain
unprepared and no publication is authorized.

The [Samsung Android report](https://github.com/aimalygin/xray-rust/blob/1388c613971c8785f22107e2fac6be85f956e388/docs/device-results/2026-10-04-android-v08/README.md)
retains both baseline and corrected-adapter runs. Each functional matrix passes
14/14 combinations, with 182 HTTP and 182 nonce-checked UDP checks. The
follow-up records 5,760/5,760 stress HTTP and 11,518/11,520 UDP attempts, with
all twelve bounded RSS/thread criteria passing. Maximum recovery-median RSS
growth is 7.61 MiB and no thread count grows. PacketPump recovery CPU is about
2.6–3.1% of one core after the readiness fix, versus about 101% before.
SS2022 AES-128/AES-256 PP timeouts remain unexplained; fixing idle CPU does not
resolve these packet losses. All original failures and exact native/APK hashes
remain published, along with replay scripts and verified cleanup. Android
network/lock checks are owner-skipped for v0.8 on both paths, per the
2026-10-04 instruction “для android пропускаем”. They are recorded as **not
tested**; only those two Android transition requirements are excluded from the
v0.8 policy. Apple requirements and measured UDP failures remain unchanged.
The [Android legacy and active-flow report](https://github.com/aimalygin/xray-rust/blob/1388c613971c8785f22107e2fac6be85f956e388/docs/device-results/2026-10-04-android-regressions/README.md)
adds physical VLESS/REALITY, XHTTP H1/H2/H3, WireGuard and Hysteria2 checks,
plus TCP/UDP cancellation for every new cipher on both TUN paths. Ordinary
primary traffic records 255 HTTP passes and 254 UDP passes with one UDP timeout.
The strict primary matrix completes 18/26 TCP and 25/26 UDP cases: WireGuard
whole-VPN stop intermittently misses remote EOF, while SS2022 retains the
server-side request for all three ciphers, reproduced by pinned Go-client to
Go-server controls. All twelve supplemental SS2022 local cancellation/recovery
controls pass. One Trojan PacketPump UDP recovery fails; four fresh-fixture
repeats pass without explaining the original failure. Preserve these findings,
all raw attempts, controller corrections and cleanup. The same installed APKs
and native/adapter identities were verified; no runtime or SDK pin change was
made for this follow-up. Review the findings, complete the remaining shared
scenarios and calibrated samples, and assemble schema-4 evidence before
claiming full qualification.


For direct stable 0.7.0, the core validator accepts its checksum-pinned measured
archive only with the reviewed metadata-only promotion and explicit owner
decisions: Android cellular was not tested, and the investigated WireGuard
timeout case is accepted for this release. Measured identities and failures remain
in the archive; runtime, ABI, dependencies and build inputs cannot change.

1. Choose either a stable `MAJOR.MINOR.PATCH` or an RC
   `MAJOR.MINOR.PATCH-rc.N`. Update `release/version.env`, `Package.swift`,
   Android `VERSION_NAME`, the
   unprepared artifact name in `release/artifacts.env`, the core lock if needed, adapter
   snapshots, and `CHANGELOG.md` on `main`.
2. For a version whose Apple archive is not prepared yet, set both the
   `Package.swift` checksum and `APPLE_XCFRAMEWORK_SHA256` to 64 zeroes, set
   `APPLE_ARTIFACT_RUN_ID=0`, and use
   `APPLE_ARTIFACT_NAME=apple-release-v<version>-unprepared`. Set
   `APPLE_ARTIFACT_SOURCE_COMMIT` and `APPLE_ARTIFACT_SOURCE_TREE` to 40
   zeroes. The prepare workflow replaces them with the exact source revision
   and tree used to build the Apple archive.
3. Run `scripts/check-release.sh --prepare`.
4. Optionally run `scripts/prepare-release.sh <version>` on a provisioned macOS
   host. This is a local reproducibility preflight only; it does not update or
   commit release locks.
5. Push the metadata changes to `main`, then dispatch **Prepare release** for
   the exact version. The workflow builds the canonical Apple ZIP with iOS,
   tvOS, and macOS slices and opens a PR that updates both `Package.swift` and
   `release/artifacts.env`.
6. Review and merge that checksum PR. Run strict `scripts/check-release.sh` on
   the merged commit.

Never create a public tag with a placeholder checksum, move a published tag,
or replace an asset under an existing release URL.

## Publish

Create and push an annotated tag only after the generated lock PR is merged:

~~~sh
source release/version.env
version="$XRAY_MOBILE_VERSION"
git tag -a "v${version}" -m "xray-rust-mobile v${version}"
git push origin "v${version}"
~~~

The tag workflow:

- verifies the annotated tag, mobile version, exact core tag/commit/tree/file
  hashes, adapter snapshots, and the Apple producer job/source commit/tree;
- requires the successful, non-expired core evidence run that
  `scripts/release-evidence-profile.sh` selects for the SDK version (`v013` for
  0.13) and its retained artifact for that exact locked core
  commit and tree. For stable `0.6.0`, the core workflow validates the original
  RC archive plus the stable promotion source delta; it preserves the measured
  RC identity and does not claim a new physical-device run. Long device soak
  campaigns are excluded from the current release checklist by owner decision;
- rebuilds the Swift test XCFramework and runs all Swift tests;
- verifies the locked iOS, tvOS, and macOS SwiftPM ZIP and requires its
  checksum to match the prepared lock;
- builds/tests the release AAR, checks JNI dependencies and 16 KiB alignment,
  and compiles a minified application consumer from the staged Maven module;
- creates or resumes a channel-matching draft GitHub release, uploads the
  expected asset set and provenance metadata, and downloads every asset again
  for byte-for-byte comparison.

For a stable version, it also attaches the deterministic Maven repository
archive, publishes the GitHub Packages coordinate only after the draft assets
are complete, detects absent/complete/partial retry states, verifies the remote
AAR, POM, module metadata, sources JAR, and Javadoc JAR, publishes the draft as
the latest stable GitHub release, and then calls the Maven Central workflow,
which waits for the owner's `maven-central` environment approval.

For an RC, Gradle still stages the Maven layout locally and a minified consumer
resolves it as a smoke test. Packaging then switches to standalone-only mode:
the public GitHub prerelease contains exactly the XCFramework ZIP, standalone
AAR, the raw root `LICENSE`, `THIRD_PARTY_NOTICES.md`,
`release-manifest.json`, and `SHA256SUMS`. The manifest records checksums for
both license files and `remoteMavenPublication: false`; the GitHub Packages job
is skipped, no Maven ZIP is uploaded, and finalization keeps the release marked
as a non-latest prerelease. The Maven Central workflow independently rejects
RC tags before requesting environment approval or secrets.

For a stable release, if GitHub Packages contains only part of the five-file
Maven coordinate, the workflow stops deliberately: publishing over a partial
version is unsafe. Delete that incomplete package version in the repository's
Packages settings, confirm that all five version URLs return 404, and rerun the
tag workflow. Do not delete or replace a complete coordinate.

After publication, resolve the exact SPM version from a clean sample app and
the exact Maven coordinate from a clean external Gradle consumer and record the
result. With release immutability enabled, a published release cannot be
changed; fixes use a new SDK version. Releases published by the earlier
workflow remain immutable prereleases. New `MAJOR.MINOR.PATCH` versions are
published as stable releases regardless of whether their semantic version is
below 1.0; `MAJOR.MINOR.PATCH-rc.N` versions remain prereleases.
