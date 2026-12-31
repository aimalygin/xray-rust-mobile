# Changelog

## Unreleased

## 0.13.0 - 2026-12-29

- Pin [core v0.13.0](https://github.com/aimalygin/xray-rust/releases/tag/v0.13.0)
  at the measured commit. Its compatibility reference is Xray-core v26.12.22.
- Report a network change with one call, Swift and Kotlin
  `XrayCore.networkChanged()` (C ABI 1.20, `NETWORK_CHANGE`). It makes the
  WireGuard and Hysteria2 rebind requests, and it also closes idle pooled
  connections and drops cached DNS answers of the old network. The Apple
  provider and Android's `XrayNetworkChangeCoordinator` make this call
  themselves. Apps that called `rebindWireGuard()` and `rebindHysteria()` can
  replace both with it. The two older calls are unchanged.
- `XrayHysteriaStreamLimits` accepts up to 1024 TCP streams instead of 256. The
  default stays 64.
- The Swift and Kotlin VLESS importers accept a link with an empty `sni=`, and
  a RAW REALITY link without `sni`, and use the server's address as the server
  name. The Swift importer no longer keeps the brackets of an IPv6 address,
  which stopped the packet tunnel provider from starting.
- From the core: some configurations that 0.12.0 loaded now fail. Bandwidths
  such as `100 mbps` are decimal, so a `brutalUp` or `brutalDown` of `512 kbps`
  falls below the minimum of 65,536 bytes per second. An XHTTP
  `scMaxEachPostBytes` that is negative or a range from 0 is refused, and so is
  an invalid TUN `guid`. `mux` on Trojan and Shadowsocks is ignored with a
  warning.
- From the core: `xray-access.log` and `xray-error.log` give the reason of a
  failure as one fixed word instead of `<redacted>`. A file that passes 32 MiB
  is cut in place to its newest 16 MiB.
- Known limits: the `xmc` mask and the `google-drive` and `template` services
  of XDRIVE work with Xray-core servers up to v26.11.9, not with v26.12.22. See
  the [core changelog](https://github.com/aimalygin/xray-rust/blob/v0.13.0/CHANGELOG.md#0130---2026-12-29)
  for every change.
- Select the core `v013` evidence workflow for 0.13 releases. The
  [published SDK](https://github.com/aimalygin/xray-rust-mobile/releases/tag/v0.13.0)
  uses the [verified Apple archive](https://github.com/aimalygin/xray-rust-mobile/actions/runs/52895866235).
  Android consumers can install
  [0.13.0 from Maven Central](https://central.sonatype.com/artifact/io.github.aimalygin/xray-rust-mobile/0.13.0).

## 0.12.0 - 2026-12-16

- Pin [core v0.12.0](https://github.com/aimalygin/xray-rust/releases/tag/v0.12.0)
  at the measured commit. It includes per-stream XHTTP receive windows on mobile,
  WireGuard timestamp and shutdown fixes, and fewer scheduled probes when
  balancers are idle. To use the adaptive window, omit `h2StreamReceiveWindow`.
  Existing explicit values keep a fixed window.

- Sync the Apple and Android adapters to core [`67c993de`](https://github.com/aimalygin/xray-rust/commit/67c993ded8bc1e4480d89a003f3a0ec50c1998ae).
  C ABI 1.19 adds five counters to Swift `XrayTunStatsSnapshot` and Kotlin
  `XrayTunStats`. Subtract successive snapshots to count TUN loop turns,
  stack polls, file descriptor reads, reads that would block and writes.
  Recompile Kotlin consumers against the updated data class.
- Recognize `h2c` and `h2c+local` DNS server URLs during VPN bootstrap on
  both platforms.
- Select the core `v012` evidence workflow for 0.12 releases. The
  [published SDK](https://github.com/aimalygin/xray-rust-mobile/releases/tag/v0.12.0)
  uses the [verified Apple archive](https://github.com/aimalygin/xray-rust-mobile/actions/runs/50119637100).
  Android consumers can install
  [0.12.0 from Maven Central](https://central.sonatype.com/artifact/io.github.aimalygin/xray-rust-mobile/0.12.0).

## 0.11.0 - 2026-11-30

The core's 0.11.0 release: C ABI 1.18, TUN TCP sniffing and the TUN loop
that sleeps between packets. Artifact availability is recorded in
[GitHub Releases](https://github.com/aimalygin/xray-rust-mobile/releases/tag/v0.11.0).

- Pin the exact 0.11.0 core: annotated tag `v0.11.0`, commit
  `fbe58be6056c8ab8417e651dd7fef9e4ffdfbbbb`, tree
  `5fe9cb7f17b93ada2caaea4a497fc09f1b98d35b`, with its Cargo.lock digest.
  Synchronize the canonical Apple/Android sources and tests; the module map
  is that of core `d481fdf`, so C ABI is 1.18, and the core reports 0.11.0.
  The FFI header differs from `d481fdf` only in a comment (the Hysteria2 UDP
  default), so its pinned digest moves. See the
  [core 0.11.0 release record](https://github.com/aimalygin/xray-rust/blob/409929086deec2b07d7dc6892c263e1cd5fe43ae/docs/v0110-release.md).
- ABI 1.18: Swift `XrayCore` initializers and Kotlin `XrayCore.create` take an
  optional `runtimeWorkerThreads`, from 1 to 64, which sets the core's Tokio
  worker count before the configuration loads. They check
  `RUNTIME_WORKER_THREADS` (capability bit 31) first. Omitted, the library
  keeps its default count, as in 0.10.1. The Android library exports
  `nativeSetRuntimeWorkerThreads`.
- `XrayPacketTunnelProvider` and `XrayVpnService` take that count from an
  override, `runtimeWorkerThreads()`, since they create their cores
  themselves. Each start reads it once and gives it to every core it
  creates; a count outside 1 to 64 fails the start before network settings
  are applied or the VPN interface is established, and nil or null keeps
  the default.
- `XrayPacketTunnelProvider` has a public `activeCore` property and an open
  `handleCustomAppMessage(_:core:)` hook. A subclass can reach the running
  core, for its connection, accounting, selection or health snapshots, a
  selector override or a routing policy, without forking the provider. The
  built-in close-connections and stats requests behave as before.
- The Android and Apple VPN integrations start profiles whose `dns.servers`
  name Xray-core's `localhost` or `fakedns`, and Android accepts up to 32
  entries, where it stopped at eight. A profile whose only servers are
  `localhost` is refused, since no name would resolve inside the tunnel.
- `XrayVlessURLImporter` (Swift) and `XrayVlessUrlImporter` (Kotlin) set
  `routeOnly` on the TUN inbound's sniffing of the profiles they build, since
  the core's TUN now sniffs TCP flows to real addresses too. Without it an
  imported profile would dial such a flow by the name it sends, so a flow to
  the local network would miss the private-address rule. Profiles they saved
  before 0.11.0 get the same `routeOnly` at every start:
  `XrayPacketTunnelProvider` adds it to the configuration it reads from the
  keychain and `XrayVpnService` to the one `startXrayTunnel` takes, so they
  keep 0.10's behaviour. Only the importers' exact sniffing on a `tun-in`
  inbound is changed; a configuration that sets `routeOnly` itself is left
  as it is. Hosts with their own saved profiles can apply the step with
  `XrayVlessURLImporter.configJSONAddingRouteOnlyToImportedSniffing(_:)`,
  `XrayClientProfile.addingRouteOnlyToImportedSniffingIfNeeded()` and
  `XrayVlessUrlImporter.configJsonAddingRouteOnlyToImportedSniffing`.
- Swift and Kotlin `XrayHysteriaStreamLimits` default to 128 UDP sessions
  per QUIC session, up from 32; the accepted range stays 1–128. At the limit
  the core no longer refuses a new Hysteria2 UDP flow: it closes the least
  recently active session, as a NAT table does (Xray-core keeps no limit
  there). A new TCP stream past its limit still fails.
- From the core: the TUN loop no longer wakes every second, so an idle VPN
  sleeps between packets (on an iPhone 17 Pro Max with one outbound, 101
  wake-ups a minute became 13); a quiet TCP flow gives back its send buffer;
  a WireGuard device with no flow for five minutes closes. TUN sniffs a TCP
  flow to an IP address for `http` and `tls`, as Xray-core does, and the
  sniffers wait at most 200 ms for the first bytes; a core started with fake
  IP adopts the mappings the core stopped before it left. Configurations
  gain FakeDNS, `localhost` as a DNS server, up to 32 `dns.servers`, RAW
  `http` header obfuscation, `sockopt.domainStrategy` on proxy outbounds,
  SRV and TXT `addressPortStrategy` on phones and larger geosite budgets;
  full Xray JSON subscriptions whose extra fields change nothing here load
  with warnings. A base64 JSON `vmess://` link without TLS imports when it
  carries `sni`, `alpn` or `fp`. A DNS answer with a name over 255 octets is
  dropped. See the
  [core changelog](https://github.com/aimalygin/xray-rust/blob/v0.11.0/CHANGELOG.md#0110---2026-11-29).
- Record the explicit 0.11.0 release decision of 2026-12-01. Every device run of
  both phones was made on this core, nothing carried over: the full transition
  set for VLESS+REALITY, Hysteria2 and WireGuard (WireGuard also restarting
  after seven idle minutes), TUN sniffing, one smoke pass of everything 0.10.x
  shipped, and Android lock/wake for the first time. The accepted limitations
  are untested Android Wi-Fi/cellular transitions, a 200 ms wait before a TUN
  TCP flow to a server that speaks first is dialed, WireGuard handshake
  timestamps 27 s ahead of wireguard-go's (a wireguard-go client taking over the
  same key is refused for about 27 s), a WireGuard tunnel stop that leaves the
  server's TCP flows open until its own timeout, and four limitations of 0.10.1
  that 0.11.0 does not change: MASQUE's UDP datagram size limit and slow
  one-flow download, an mKCP server learning late of a cancelled flow, and a
  handshake failure against a server that picks a cipher suite rustls does not
  implement. Failed attempts and original identities remain in the [core
  evidence](https://github.com/aimalygin/xray-rust/blob/409929086deec2b07d7dc6892c263e1cd5fe43ae/docs/releases/v0.11.0-owner-decisions.json).

## 0.10.1 - 2026-11-16

The core's 0.10.1 patch release: QUIC and TLS security fixes. Artifact
availability is recorded in
[GitHub Releases](https://github.com/aimalygin/xray-rust-mobile/releases/tag/v0.10.1).

- Pin the exact 0.10.1 core: annotated tag `v0.10.1`, commit
  `3cef7c42c2fd296afd27ab0b6435c632842e1a26`, tree
  `d430ce5f1c106b48ba9ecc55a25455f0a201c50f`, with its Cargo.lock digest. The FFI
  header, the module map and the canonical Apple/Android sources are those of
  0.10.0: C ABI stays 1.17, no SDK API changes, and the core reports 0.10.1.
  See the
  [core 0.10.1 release record](https://github.com/aimalygin/xray-rust/blob/048e3e15b665162ce628eef2d1d4910a5e8dea2f/docs/v0101-release.md).
- Security, from the core: the QUIC stack under Hysteria, MASQUE, XHTTP H3 and
  DNS over QUIC moves to quinn-proto 0.11.19, which closes the ways a server,
  or anyone who sees the client's first packet, could exhaust the client's
  memory or abort it (RUSTSEC-2026-0338, 0339, 0341, 0342, 0523, 0524). TLS
  takes upstream rustls' fixes: a server can no longer make a client that
  offers brotli certificate compression, as the Chrome-shaped fingerprints
  do, allocate 1 GiB (RUSTSEC-2026-0348), with RUSTSEC-2026-0285, 0346 and
  0349 beside it. No ClientHello byte changes. Hosts should update.
- From the core: every TLS and REALITY fingerprint advertises its uTLS
  profile's whole cipher suite list, where the suites rustls does not implement
  were left off the wire; a server that prefers one of those over every AEAD
  suite now fails the handshake. A Hysteria connect attempt to a server's last
  or only address gets what is left of the dial's ten seconds, at most eight.
  Nothing for a host to change.
- From the core: `xray_core_free` no longer waits for a system DNS lookup still
  in flight. The SDK's `XrayPacketTunnelProvider` and `XrayVpnService` select
  the static-only DNS bootstrap and were not affected. A core created directly
  with Swift `XrayCore(configJSON:)` or Kotlin `XrayCore.create` uses the
  system bootstrap by default and was affected. See the
  [core changelog](https://github.com/aimalygin/xray-rust/blob/v0.10.1/CHANGELOG.md#0101---2026-11-16).
- Record the explicit 0.10.1 release decision of 2026-11-18. Every LAN run of
  both phones and the iPhone's MASQUE and XHTTP H3 Wi-Fi/cellular runs were made
  on this core; the iPhone's `xicmp` and mKCP Wi-Fi/cellular runs and Android's
  `xicmp` run were carried over from 0.10.0's build. Not tested: Android
  Wi-Fi/cellular, the XHTTP H3 network change and lock/wake. The accepted
  limitations are peak memory above 110% of 0.9.0's for nine protocols (up to
  127.5%), at most 16 TCP flows at once in a MASQUE or WireGuard tunnel, MASQUE
  UDP datagrams of at most 1252 bytes over IPv4 and 1232 over IPv6, MASQUE
  one-flow download at about 21% of Xray-core's throughput, an mKCP server
  learning of a cancelled flow about six seconds late, a failed or slow first
  exchange after an iPhone tunnel start on the LAN test bed, MASQUE's iPhone RSS
  growth above 0.9.0's bound, and a handshake failure against a server that picks
  a cipher suite rustls does not implement. Failed attempts and original
  identities remain in the
  [core evidence](https://github.com/aimalygin/xray-rust/blob/048e3e15b665162ce628eef2d1d4910a5e8dea2f/docs/releases/v0.10.1-owner-decisions.json).

## 0.10.0 - 2026-11-15

VLESS link import, a host-chosen TUN MTU and C ABI 1.17. Artifact
availability is recorded in
[GitHub Releases](https://github.com/aimalygin/xray-rust-mobile/releases/tag/v0.10.0).

- Pin the exact 0.10.0 core: annotated tag `v0.10.0`, commit
  `7eb199bba2562659fdbf0bcde9820e016dd8530c`, tree
  `b637ff77211f6dc1aa865779d42b0325a7c7cc86`, with its Cargo.lock and FFI
  header digests. Synchronize canonical Apple/Android sources, the JNI bridge,
  tests and fixtures; C ABI is 1.17 and the core reports 0.10.0. See the
  [core 0.10.0 release record](https://github.com/aimalygin/xray-rust/blob/b9eebe06c5999a5033db16c95ee1cc9481a927a0/docs/v0100-release.md).
- Add `vless://` import through the core importer as Swift `.vless` and Kotlin
  `XrayProfileFormat.Vless` (ABI 1.17, `VLESS_PROFILE_IMPORT`). The existing
  `XrayVlessURLImporter`/`XrayVlessUrlImporter` parsers stay separate and now
  also accept TLS over raw, WebSocket, HTTPUpgrade and gRPC, and Remnawave's
  `fm` (finalmask) parameter; they reject a REALITY `spiderX` that is not an
  absolute path, as Xray-core does.
- Add a host-chosen TUN MTU in 1280–9000 (ABI 1.16, `TUN_MTU`; default 1500).
  Swift adds `XrayTunMtu`, `XrayCore.supportedTunMtu(_:)`, the `tunMtu` core
  option and the `XrayPacketTunnelProvider.tunMtu()` hook. Kotlin adds
  `XrayCore.supportedTunMtu`, the `tunMtu` argument of `XrayCore.create` and
  `XrayVpnService.startXrayTunnel`, `XrayTunInterface.MIN_MTU`/`MAX_MTU` and the
  `mtu` argument of `applyXrayTunInterface`. The interface and the core must
  use the same value; packet polls size to it. `XrayTunStats` adds
  `udpOversizeDatagrams`, and Kotlin also reports `tunFdReadLoopExits` and
  `tunFdWriteLoopExits`.
- Apple: the packet tunnel provider cancels a tunnel whose core read or write
  loop gave up on the utun descriptor, with the new
  `XrayPacketTunnelProviderError.tunFileDescriptorStopped` (code 9). A start
  that waits for an earlier DNS bootstrap lookup now runs once it returns,
  within its own deadline, instead of failing with `dnsBootstrapTimedOut`.
- Android `XrayVpnService`: a start made while a session stops begins once the
  stop has finished instead of being dropped; a start with other arguments
  replaces one in flight, and the replaced attempt reports the new
  `onXrayTunnelStartCancelled()`. `stopXrayTunnel` waits for an
  `onXrayTunnelStarted` already running, so that callback must not wait for a
  thread that is stopping the tunnel. A descriptor whose core loop stopped
  reports `onXrayTunnelFatalError`. Opt-in carrier rebind on network changes
  (`networkChangeRebindEnabled()`, `selectUnderlyingNetwork`,
  `onXrayNetworkRebind`, `onXrayNetworkChangeError`) needs
  `ACCESS_NETWORK_STATE` in the host manifest. The JNI bridge keeps a native
  worker thread attached as a daemon until it exits.
- Apple and Android: the packet tunnel provider and the Android DNS bootstrap
  start a profile whose VLESS outbound is in the simplified form
  (`settings.address`, no `vnext`), as the core and Xray-core read it; the
  first 0.10.0 candidate looked only for `vnext` and failed to start it. A
  `rebindHysteria` after a network change now also counts mKCP connections,
  which cannot move: one fails at once if its source address changed and
  otherwise unless its server is heard within seconds.
- Apple: the `xicmp` mask works inside a Network Extension. The second 0.10.0
  candidate's client connected its ICMP sockets, which the system defuncts
  inside a packet tunnel, so mKCP over xicmp failed at its first exchange on an
  iPhone. On Apple systems the core now binds those sockets to the wildcard
  and leaves them unconnected, as Xray-core does; inside a Network Extension
  each also follows the interface the system scopes the process's UDP sockets
  to, so it moves between Wi-Fi and cellular. Android behaves as before;
  nothing for a host to change.
- A QUIC connection that moves to a fresh socket on a network change keeps
  reading the socket it left for three seconds (MASQUE, Hysteria, and XHTTP
  and XDRIVE over HTTP/3); the third 0.10.0 candidate dropped what was still
  on its way there, and an iPhone returning to Wi-Fi through a MASQUE tunnel
  lost a DNS answer. The core's resolver now sends a query again every second
  over a carrier that can lose a datagram, and a lookup past its operation cap
  waits for a place instead of failing at once. Nothing for a host to change.
- Include the core's mKCP and MASQUE carriers, the `xdns`, `xicmp`, `realm`,
  `sudoku`, `xmc` and `header-custom` masks, XDRIVE, the VLESS reverse bridge,
  ChromeParrot for Hysteria and XHTTP over HTTP/3, QUIC carriers moving to a
  fresh socket on a Hysteria rebind, and Xray-core v26.11.9 compatibility. See
  the [core changelog](https://github.com/aimalygin/xray-rust/blob/7eb199bba2562659fdbf0bcde9820e016dd8530c/CHANGELOG.md#0100---2026-11-15).
- `udphop` must now be the last `finalmask.udp` mask, where Xray-core dials
  it; a configuration with a mask after it is refused when it loads. Imported
  `hy2://` links with port hopping put the hop after Salamander and no longer
  write `quicParams.disableChromeParrot`, so they dial with ChromeParrot. The
  Swift and Kotlin package consumer tests assert the new layout.
- Require the core's new `XrayTunMtuNativeTest` in the host JNI check, and
  allow the new `nativeSetTunMtu` JNI export.
- Select the core `v010` release-evidence workflow for 0.10 versions.
  Publication requires its successful run on the exact pinned commit and tree;
  v0.9 runs do not qualify, and the two-digit minor cannot match 0.1.
- Record the explicit 0.10.0 release decision of 2026-11-15. Not tested:
  Android Wi-Fi/cellular, the XHTTP H3 network change and lock/wake (the
  Android test device has no cellular data; the iPhone ran all three). The
  iPhone's LAN runs were made on the third candidate's build and carried over;
  its public-host runs and every Android run were made on this one. The
  accepted limitations are peak memory above 110% of 0.9.0's for ten protocols
  (up to 117.7%), at most 16 TCP flows at once in a MASQUE or WireGuard tunnel,
  MASQUE UDP datagrams of at most 1252 bytes over IPv4 and 1232 over IPv6,
  MASQUE one-flow download at about 12% of Xray-core's throughput, an mKCP
  server learning of a cancelled flow about six seconds late, a sometimes slow
  first exchange after an iOS tunnel start, and an Apple RSS growth bound set
  after MASQUE's measurement was seen. Failed attempts and original identities
  remain in the
  [core evidence](https://github.com/aimalygin/xray-rust/blob/b9eebe06c5999a5033db16c95ee1cc9481a927a0/docs/releases/v0.10.0-owner-decisions.json).

## 0.9.0 - 2026-11-01

SOCKS5 and HTTP/HTTPS link import, classic Shadowsocks AEAD and C ABI 1.15.
Artifact availability is recorded in
[GitHub Releases](https://github.com/aimalygin/xray-rust-mobile/releases/tag/v0.9.0).

- Pin the exact 0.9.0 core: annotated tag `v0.9.0`, commit
  `30928ad51b4a434546cf143f8e385a8746523172`, with exact tree and Cargo.lock
  digests. Synchronize canonical Apple/Android sources, the JNI bridge and
  tests; C ABI is 1.15 and the core reports 0.9.0. See the
  [core 0.9.0 release record](https://github.com/aimalygin/xray-rust/blob/main/docs/v090-release.md).
- Add Swift and Kotlin `XrayCore.cancelOutboundProbes()` (ABI 1.15,
  `OUTBOUND_PROBE_CANCEL`). It ends only the on-demand probes already running;
  later probes run normally. Startup-probe preflights and the teardown latch
  of `stop`/`close` keep their behavior.
- Android: run the reference `XrayVpnService` startup probe before
  `Builder.establish()`, as on Apple. Kotlin adds
  `XrayCore.preflightStartupProbe()` and the `StartupProbePreflight` capability.
  Add the geodata search directory and policy (`Exclusive` by default),
  `XrayTunInterface` with `VpnService.Builder.applyXrayTunInterface(dnsAnchor)`,
  live TCP remote TUN counters with `XrayTunStats.uplinkBytes`/`downlinkBytes`,
  and API 24–25 and partial-burst fixes in `XrayNetworkChangeCoordinator`.
- Per-outbound accounting reports `activeUplinkBytes`/`activeDownlinkBytes`
  for opening and active connections; they are absent with an older native
  library.
- Include the core's classic Shadowsocks AEAD client, imported from `ss://`
  links through the existing Shadowsocks 2022 format and capability, VLESS Mux,
  XHTTP H3 UDP hopping, the Mux slow-reader and TUN TCP receive-window fixes,
  the WireGuard resolver fallback and XHTTP/gRPC window and memory changes. See
  the [core changelog](https://github.com/aimalygin/xray-rust/blob/30928ad51b4a434546cf143f8e385a8746523172/CHANGELOG.md#090---2026-11-01).
- Require the new native suites (startup-probe preflight, geodata, TUN
  statistics) in the host JNI check, and cover classic Shadowsocks AEAD import
  and probe cancellation through the public package API on both platforms.
  Android unit tests run from the pinned core's module directory, where the
  canonical tests find the core constants they compare against.
- Select the core `v09` release-evidence workflow for 0.9 versions. Publication
  requires its successful run on the exact pinned commit and tree; v0.8 runs do
  not qualify.
- Record the explicit 0.9.0 release decision: performance covers only the 13
  schema-4 metrics, with no non-regression claim against 0.8.1; Android
  network/lock transitions remain not tested; HTTP proves UDP refusal. The
  accepted limitations are REALITY fingerprints without ML-KEM, SOCKS UDP relay
  ports on the server and Shadowsocks xchacha20-poly1305 at 59% of Xray-core
  throughput. Failed attempts and original identities remain in the
  [core evidence](https://github.com/aimalygin/xray-rust/blob/d20dd13f78a98cdee77b60747d1571d006d91b80/docs/releases/v0.9.0-owner-decisions.json).

- Add offline `http://` / `https://` import as Swift `.http` and Kotlin
  `XrayProfileFormat.Http`. Preserve percent-encoded Basic credentials,
  IPv6 and names; HTTPS retains certificate/name verification and HTTP/1.1
  ALPN. Explicit DNS servers use TCP through the proxy. ABI 1.14 adds
  `HTTP_PROFILE_IMPORT` with guards before native invocation. Include shared
  fixtures, Swift/JNI tests and carrier-bootstrap checks. Binaries are not
  published by this source synchronization.

- Add offline `socks://` / `socks5://` import through shared Rust and the
  canonical Swift/Kotlin APIs. Preserve Unicode/plain/Base64 credentials,
  IPv6 and names; reject unsupported parameters and partial credentials.
  ABI 1.13 adds `SOCKS_PROFILE_IMPORT`; older native libraries fail the
  format capability check before invocation. Include shared fixtures and
  real Swift/JNI import tests. New binaries are not published by this sync.

- Synchronize Xray-core v26.10.21 compatibility from core
  `6a84f8833c7cad09ea3cd4eaa324f022f73851e5` (C ABI 1.14).
- Carry hybrid-only REALITY profiles, tunnel-owned WireGuard `remoteDNS`,
  `sockopt.dialerProxy`, the new bounded UDP-hop mask, HTTPUpgrade headers,
  QUIC v2 sniffing, and the emSign trust-root removal. QUIC transport remains
  v1 without ChromeParrot shaping. Hysteria import emits the new format and
  WireGuard import preserves explicit remote DNS. SDK tests cover both.
- Include SOCKS inbound authentication and UDP source/lifecycle fixes, SOCKS
  outbound TCP CONNECT / UDP ASSOCIATE with raw TCP or TLS control connections,
  and updated Rust dependencies from core. Relay UDP datagrams remain plain.
  SOCKS carrier bootstrap now resolves server domains before tunnel startup
  on both platforms and excludes carrier IPs from Apple tunnel routes.
  HTTP outbound TCP CONNECT is available through canonical JSON.
- Bring Android unmetered VPN declaration, cached FFI metadata, checked native
  statistics, shared snapshot/enum decoding and shutdown error preservation
  from core #82/#88 into the packaged SDK.
- Source builds and CI use a freshly built XCFramework. Publication needs the
  matching core tag, new release evidence and fresh artifact provenance; prior
  release acceptance does not qualify this candidate.
- Add the opt-in Android `XrayNetworkChangeCoordinator` from
  [core #97](https://github.com/aimalygin/xray-rust/pull/97), with copied callback
  metadata, event coalescing, per-session shutdown fencing and independent
  Hysteria2/WireGuard request outcomes. Hosts retain carrier selection, actual
  socket binding and borrowed-fd ownership. Include deterministic tests, real
  JNI checks and a compiled fd-session example. Physical Wi-Fi/cellular
  validation remains open in [core #89](https://github.com/aimalygin/xray-rust/issues/89).
- Include reviewed base64 0.23.1, blake2 0.11.0 and h2 0.4.20 core updates.

## 0.8.1 - 2026-10-18

Apple startup-probe ordering fix with C ABI 1.12. Artifact availability is
recorded in [GitHub Releases](https://github.com/aimalygin/xray-rust-mobile/releases/tag/v0.8.1).

- Pin the exact 0.8.1 core with the Apple startup-probe fix and merged
  dependency updates. Synchronize the Swift adapters, C ABI 1.12 header and
  regression tests with the exact core revision.
- Run startup-probe preflight before applying Apple tunnel routes and DNS,
  preserving ordinary connectivity while the probe is pending. Failure,
  timeout, cancellation and superseding starts cannot apply network settings;
  successful preflight avoids a second probe at data-path startup.
- Expose the additive `STARTUP_PROBE_PREFLIGHT` capability and Swift preflight
  API. The Apple provider requires the matching native library when a startup
  probe is enabled. Protocol formats, Kotlin/JNI APIs and deployment targets
  are unchanged.
- Keep canonical artifact locks unprepared until candidate release evidence,
  the annotated core tag and fresh package/consumer checks pass. Earlier
  device reports retain their original binary identities and limitations.
- Record the explicit 0.8.1 release decision accepting the conditional SS2022
  WAN server PMTU requirement, remote EOF observations outside the three-second
  bound and unconfirmed 5% latency non-regression bound. Preserve failed trials
  and Android's existing network/lock omissions; no universal fix is claimed.

## 0.8.0 - 2026-10-11

Stable release preparation; artifacts are not yet published.

- Add Trojan, Shadowsocks 2022 and VMess AEAD imports, capability discovery,
  DNS bootstrap and tunnel integration through C ABI 1.11.
- Update the development pin to final PR #42 commit
  `fcce4be2771c1fb3f11e9503741d39a4d8df314e`. Expose typed outbound probes,
  Kotlin carrier rebind, Hysteria2 limits and opt-in TUN admission. The pinned
  parser supports Salamander, UDP hopping, bounded ClientHello fragmentation and
  FinalMask UDP noise for Hysteria2/XHTTP H3. Add public Swift/JNI native-load
  checks for accepted and rejected noise settings. Linux TPROXY belongs to
  the core; mobile platforms continue using TUN. UDP noise state survives
  Hysteria hop/rebind, avoiding repeated preludes and delays within one session.
- Expose Hysteria2 stream limits and TUN admission through the ready Apple
  PacketTunnelProvider, with immutable per-start host settings for both TUN
  backends and unchanged defaults.
- Package canonical JNI callback keep rules alongside the SDK rules, verify
  them after consumer minification, and exercise the bridge against the pinned
  native core in CI. Keep native release profiles and dependency locks unchanged.
- Pin the exact development core commit and synchronize the canonical
  Swift/Kotlin adapters, C header and protocol fixtures.
- Align the core's reported version with SDK `0.8.0-rc.1` before candidate
  acceptance; retain the unprepared artifact locks and publication guards.
- Include bounded VMess ChaCha duplex scheduling for direct raw-TCP SOCKS
  traffic and wait for connection cleanup when stopping the core. The paired
  host improvement and its memory/latency tradeoffs are documented upstream;
  they do not establish TUN or mobile-device performance.
- Keep Shadowsocks AEAD-2017 and legacy VMess authentication excluded.
- Require separate v0.8 device/performance evidence and matching artifacts;
  the published 0.7 owner exceptions do not carry over.

- Record the owner-approved deferral of further iPhone Hysteria startup
  investigation and calibrated 5% performance confirmation for 0.8.0.
  Preserve failed attempts and all unrelated publication/artifact checks.

## 0.7.0 - 2026-09-27

Stable channel with Hysteria2/WireGuard support. The measured device archive
retains its original candidate identity and the documented owner decisions.

- Synchronize Hysteria2 and WireGuard configuration/profile import, capability
  discovery, DNS bootstrap and carrier network-change APIs with C ABI 1.7.
- Preserve WireGuard peers, PSKs, split routes and protected Android sockets;
  update Apple path observation and endpoint-route handling.
- Pin annotated core tag `v0.7.0`, commit
  `67969094b352f948c6b8b9e2ac75402c577cb7f7`, its tree and source checksums.
  Canonical Apple preparation and publication verify this immutable identity.
- Require v0.7 exact-candidate Apple/Android evidence, including both protocols
  and Android FileDescriptor/PacketPump paths. Publish directly to the stable
  channel after final CI, canonical artifact preparation and consumer checks.
- Preserve owner decisions: Android cellular handover was not tested, and the
  investigated Android WireGuard timeout case is accepted for 0.7 with its
  original failures retained. No generic reliability waiver or product fix is claimed.
- Retain documented core performance limitations, including deferred H2/TUN RSS
  investigation and separate Hysteria2 comparison gaps.

## 0.6.1 - 2026-09-09

- Promotes the tested 0.6.1-rc.1 SDK to stable with no changes to the runtime,
  Swift/Kotlin adapters, public C ABI or dependencies.
- Preserves the exact core v0.6.1-rc.1 tag and commit
  `1231add417a4e2e6aa4c9e51c13487d493498a1d` and the RC verification evidence.
- Updates SDK version and distribution metadata for canonical Apple and
  Android stable artifacts, GitHub Packages and signed Maven Central publication.

## 0.6.1-rc.1 - 2026-09-09

- Pins the exact v0.6.1-rc.1 core tag, commit, tree and source hashes.
  XHTTP/H2 defaults to a 4 MiB stream receive window with a bounded optional
  override. Stalled TUN downloads no longer block neighboring data or
  control events; bounded prefetch preserves cancellation and DNS/FIN ordering.
- The Swift/Kotlin adapters, public C ABI and dependency identities are
  unchanged. Fresh physical iPhone 13 and Samsung SM-A145F campaigns passed
  all five required feature scenarios on the pinned candidate. Both Android
  FileDescriptor and PacketPump paths passed; calibrated performance gates
  passed with five feature samples each.
- This RC uses GitHub prereleases for the verified XCFramework and standalone
  AAR, checksums and provenance. Maven Central and GitHub Packages publication
  remain disabled for release candidates.

Evidence: https://github.com/aimalygin/xray-rust/tree/d746d492152240382da84a4715e67c0b704b9eee
Validation: https://github.com/aimalygin/xray-rust/actions/runs/34364249062

## 0.6.0 - 2026-09-08

- Promotes the completed v0.6 RC scope to stable: bounded VLESS encryption,
  lazy IPOnDemand routing, independent XHTTP downloads and the supported
  configuration contract. Pins the stable core with exact tag, commit, tree
  and source hashes; the runtime, adapters and C ABI are unchanged from RC1.
- Records owner-confirmed profile import, connect, disconnect and reconnect
  in a real application on 2026-09-08. The published bounded iPhone 13 and
  Samsung campaigns retain their original RC provenance. Long device soak
  campaigns are removed from the current checklist and are not claimed.
- Prepares fresh canonical Apple and Android stable artifacts and final
  automated verification, GitHub releases/Packages and signed Maven Central
  distribution. Public consumer checks follow publication.

Stable preparation and evidence boundary:
https://github.com/aimalygin/xray-rust/blob/main/docs/v06-stable-promotion.md

## 0.6.0-rc.1 - 2026-09-07

- Pins the SDK to the exact xray-rust v0.6.0-rc.1 core candidate, adding
  bounded VLESS encryption, lazy IPOnDemand routing and independent XHTTP
  download carriers. The core also provides the supported-configuration
  contract and parser-backed configuration tooling.
- Synchronizes Swift and Kotlin encrypted VLESS URL imports and IPOnDemand
  routing snapshot decoding. The public C ABI remains version 1.
- Bounded physical campaigns passed all five required v0.6 scenarios on
  iPhone 13 / iOS 18.6.2 and Samsung SM-A145F / Android 15, with explicit
  resource limits and five fresh samples for each performance metric.
  Long soak tests were omitted by owner decision. These results do not
  claim six-hour, WAN, network-switch, sleep/wake or process-death coverage.
- This candidate is distributed through GitHub prereleases as a verified
  XCFramework and standalone AAR, with checksums and provenance metadata.
  It is not published to Maven Central or GitHub Packages.

Evidence: https://github.com/aimalygin/xray-rust/tree/278d4d2324a689815641ec2d13acdc8e0244ec28

## 0.5.0 - 2026-09-03

- Repinned the SDK to the stable [`xray-rust` v0.5.0][core-0.5.0] release,
  preserving the reviewed RC1 implementation while promoting its selector,
  health, connection-management, structured TUN diagnostics, atomic routing,
  managed DNS, caching, pooling, and validated chaining APIs.
- Accepted the completed Apple H2/REALITY and memory rehearsals plus Android
  H2/H3/REALITY, transition, recovery, memory, and cancellation rehearsals as
  the physical-device evidence for this release. The previously planned clean
  six-hour Apple and Android campaigns were not run and are not claimed.
- Publishes the verified XCFramework and Android AAR, the stable GitHub
  Packages mirror, provenance metadata, and the signed Maven Central module.

[core-0.5.0]: https://github.com/aimalygin/xray-rust/releases/tag/v0.5.0

## 0.5.0-rc.1 - 2026-09-02

- Repinned the SDK to [`xray-rust` v0.5.0-rc.1][core-0.5.0-rc.1], adding
  capability-gated selector, health, connection-management, structured TUN
  diagnostics, and atomic routing-policy APIs across Swift and Kotlin.
- The candidate includes the completed managed DoT, DoH, and local DoQ DNS
  paths, bounded positive/negative caching with stale refresh, platform
  resolver injection, shared outbound pools, validated chaining, and expanded
  credential redaction and zeroization boundaries.
- Core RC gates cover pinned Xray-core interoperability, eight ASan fuzz
  targets, ASan/Miri/Loom hardening, exact-revision performance budgets, Linux
  controlled-loss transport tests, Apple builds, and the four-ABI Android AAR.
  This mobile RC remains a GitHub-only prerelease with no remote Maven
  publication.

[core-0.5.0-rc.1]: https://github.com/aimalygin/xray-rust/releases/tag/v0.5.0-rc.1

## 0.4.1-rc.4 - 2026-08-31

- Repinned the SDK to the source-only [`xray-rust` v0.4.1-rc.4][core-0.4.1-rc.4]
  prerelease. It fixes sustained XHTTP/2 `stream-up` uploads, adds safe
  pre-commit HTTP/2 GOAWAY retries, handles post-body HTTP/3 `H3_NO_ERROR`
  resets correctly, and compiles routing IP ranges with Xray-compatible
  address-family semantics.
- The core candidate is bound by exact annotated-tag, commit, tree, lockfile,
  FFI-header, and module-map identities and passed the expanded RC
  interoperability, fuzz, platform, supply-chain, and benchmark-evidence
  gates.
- This mobile RC is distributed only as a GitHub prerelease. Android is
  available as a standalone AAR asset for direct evaluation; no Maven archive
  or coordinate is published to GitHub Packages or Maven Central.

[core-0.4.1-rc.4]: https://github.com/aimalygin/xray-rust/releases/tag/v0.4.1-rc.4

## 0.4.1-rc.3 - 2026-08-28

- Repinned the SDK to the source-only [`xray-rust` v0.4.1-rc.3][core-0.4.1-rc.3]
  release candidate. It synchronizes the supported Xray-core v26.7.28
  configuration surface, including stricter plaintext VLESS validation, DNS
  outbound response controls, certificate pinning and peer-name verification,
  and target-compatible XHTTP session identifiers.
- This mobile RC is distributed only as a GitHub prerelease. Android is
  available as a standalone AAR asset for direct evaluation; no Maven archive
  or coordinate is published to GitHub Packages or Maven Central.

[core-0.4.1-rc.3]: https://github.com/aimalygin/xray-rust/releases/tag/v0.4.1-rc.3

## 0.4.0 - 2026-08-27

- Repinned the core to [`xray-rust` v0.4.0][core-0.4.0]. Apple VLESS URL
  imports now support XHTTP/SplitHTTP over plaintext, TLS, and REALITY,
  including bounded decoding of the XHTTP `extra` object. Unsupported
  non-empty certificate-pin/ECH parameters fail closed; the removed
  `scMaxConcurrentPosts` field remains import-compatible but is ignored, and
  XHTTP profiles do not acquire the raw-only Vision flow during migration.
- Reduced memory pressure for plaintext HTTP/1.1 XHTTP packet-up traffic by
  growing request bodies in 8 KiB steps and avoiding an extra payload clone.
  The core release includes an exact-profile RSS benchmark for this path.
- Updated `h2` to 0.4.16 for its upstream RustSec fix and replaced the yanked
  transitive `chacha20` 0.10.1 lock entry with 0.10.2.

[core-0.4.0]: https://github.com/aimalygin/xray-rust/releases/tag/v0.4.0

## 0.3.2 - 2026-08-16

- Repinned the core to [`xray-rust` v0.3.2][core-0.3.2]. Apple VLESS URL
  imports now preserve an omitted `flow` instead of silently enabling
  `xtls-rprx-vision`, matching the share-link semantics and server-side client
  configuration.

[core-0.3.2]: https://github.com/aimalygin/xray-rust/releases/tag/v0.3.2

## 0.3.1 - 2026-08-16

- Repinned the core to [`xray-rust` v0.3.1][core-0.3.1]. REALITY handshakes
  now advertise the Xray-core 26.7.28 compatibility version, the fingerprint
  namespace and eleven-profile modern pool match Xray-core v26.7.28, and the
  three current explicit browser-profile names are available in the Apple API.
- Added optional Android `XrayCore.create(fileLoggingDirectory = ...)` support
  for bounded, app-controlled diagnostic exports. File logging remains disabled
  unless the host explicitly supplies an existing private directory.

[core-0.3.1]: https://github.com/aimalygin/xray-rust/releases/tag/v0.3.1

## 0.3.0 - 2026-08-10

- Repinned the core to [`xray-rust` v0.3.0][core-0.3.0]. VLESS outbounds now
  support WebSocket, HTTPUpgrade, gRPC, and XHTTP (including the declared
  HTTP/3 subset), while TLS connections use Xray-compatible browser
  fingerprints by default.
- Made the fd-backed mobile TUN pump recover from transient I/O errors instead
  of silently stopping packet flow. New read-loop exit, write-loop exit, and
  transient-I/O counters are exposed through the C ABI and Swift diagnostics;
  ABI major 1 remains backward compatible through the size-prefixed stats
  structure.
- Hardened Apple utun discovery by matching the kernel control id rather than
  trusting an interface-name socket option. The Swift package now includes the
  `XrayKernelControl` C target required by the updated adapter.
- Preserved core status messages when `XrayCoreError` bridges to `NSError`,
  retained IPv6 default-route capture, and improved imported VLESS profiles
  with HTTP/TLS/QUIC sniffing and a stable `UseIPv4` DNS query strategy.

[core-0.3.0]: https://github.com/aimalygin/xray-rust/releases/tag/v0.3.0

## 0.2.0 - 2026-08-05

- Repinned the core to [`xray-rust` v0.2.0][core-0.2.0], which fixes file
  logging initialization inside the iOS Network Extension sandbox.
  `xray_core_new` failed with "Operation not permitted" because runtime log
  files were opened by walking every ancestor directory with read access, which
  the sandbox denies outside the app-group container. Apple platforms now
  resolve the log path with a single `O_NOFOLLOW_ANY` open, which keeps
  rejecting symlinks in any path component. That open requires iOS 14.5+ /
  macOS 11.3+ at runtime: it is within the iOS 15 and tvOS 17 deployment
  targets, but macOS 11.0–11.2 no longer supports file logging. The C ABI, the
  Swift and Kotlin adapters, and the published products are unchanged.

[core-0.2.0]: https://github.com/aimalygin/xray-rust/releases/tag/v0.2.0

## 0.1.7 - 2026-08-05

- Repackaged the XCFramework as bare `libxray_ffi.a` slices with no headers and
  no framework bundles, and moved the public C API into a new `XrayRustFFI`
  Clang target that vendors `xray_ffi.h` and `module.modulemap` from the pinned
  core. Xcode copies the headers of a static-library XCFramework into a flat
  `$BUILT_PRODUCTS_DIR/include` directory where the `module.modulemap` name is
  fixed, so two such XCFrameworks in one target fail with "Multiple commands
  produce .../include/module.modulemap". Owning the module in the package keeps
  that directory out of the build entirely and replaces the hand-assembled
  static frameworks introduced in 0.1.4, which required synthesized
  `Info.plist` metadata and versioned macOS bundle symlinks. The vendored
  module map still declares `module XrayRust`, so `import XrayRust` and the
  public API are unchanged for consumers.
- Stripped the dead `__LLVM,__bitcode` section from every Apple slice. rustup
  ships `std` and `compiler_builtins` as rlibs that already carry embedded
  bitcode, and rustc copies those objects verbatim into a staticlib, so it
  accounted for more than half of the published XCFramework. Apple removed
  bitcode support in Xcode 14 and the linker ignores the section, so the
  produced binaries are unchanged: linking against a stripped and an unstripped
  slice yields byte-identical output. The Apple build now requires the
  `llvm-tools` component of the pinned Rust toolchain, because Xcode's own
  `bitcode_strip` wraps the linker's `-bitcode_strip` flag, which Apple removed
  in Xcode 15.

## 0.1.6 - 2026-08-04

- Fixed generated Apple framework metadata so each slice declares exactly one
  supported platform in `CFBundleSupportedPlatforms`.

## 0.1.5 - 2026-08-04

- Repackaged the macOS framework with the standard versioned bundle layout,
  including `Versions/A`, `Versions/Current`, and top-level compatibility
  symlinks. The iOS and tvOS framework layouts remain unchanged.

## 0.1.4 - 2026-08-04

- Repackaged the Apple binary as static frameworks inside the XCFramework.
  This prevents Xcode `ProcessXCFramework` output collisions on the shared
  `include/module.modulemap` path when a consumer links another static-library
  XCFramework. The module name, public API, and static linkage are unchanged.

## 0.1.3 - 2026-08-04

- Added tvOS 17+ support to the published Swift Package and binary
  XCFramework, with `arm64` device and universal `arm64`/`x86_64` simulator
  slices.

## 0.1.2 - 2026-08-03

- Added macOS 11+ support to the published Swift Package and its binary
  XCFramework, including a universal `arm64` and `x86_64` static-library slice.

## 0.1.1 - 2026-08-03

- Added Packet Tunnel support for loading host-managed geodata generations
  from a shared App Group directory. Explicit generations use exclusive search
  so missing assets fail closed instead of mixing with process-default data;
  configurations without App Group settings retain the bundle-resource
  fallback.
- Preserved the existing Packet Tunnel `NSError` domain and codes and added
  coverage for App Group path validation, start configuration, DNS pinning,
  and runtime geodata loading. Swift clients with an exhaustive switch over
  `XrayPacketTunnelProviderError` must handle the new
  `invalidGeodataConfiguration` case.
- Documented atomic publication and immutable retention of verified geodata
  generations.

## 0.1.0 - 2026-08-02

- Added the first binary distribution of `xray-rust` for iOS and Android.
- Added Swift Package products for the core adapter, shared Apple helpers, and
  a packet-tunnel provider.
- Added an Android AAR with Kotlin, JNI, and four native ABIs.
