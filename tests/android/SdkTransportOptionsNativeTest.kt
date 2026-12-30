package org.xrayrust.mobile.smoke

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.xrayrust.mobile.XrayCore
import org.xrayrust.mobile.XrayCoreException
import org.xrayrust.mobile.XrayFfiCapability
import org.xrayrust.mobile.XrayHysteriaStreamLimits
import org.xrayrust.mobile.XrayNetworkChangeResult
import org.xrayrust.mobile.XrayProfileFormat
import org.xrayrust.mobile.XrayProfileImporter
import org.xrayrust.mobile.XrayVpnService
import org.xrayrust.mobile.supportsProfileImport

class SdkTransportOptionsNativeTest {
    @Test fun httpAndHttpsImportThroughPublicPackageApi() {
        assumeTrue(java.lang.Boolean.getBoolean("xray.test.nativeImport"))
        assertTrue(XrayCore.ffiInfo().supportsProfileImport(XrayProfileFormat.Http))
        for (scheme in listOf("http", "https")) {
            val profile = XrayProfileImporter.profile(
                "$scheme://synthetic:p%40ss@proxy.example:8443#Proxy", XrayProfileFormat.Http,
                dnsServers = listOf("192.0.2.53"))
            assertEquals("Proxy", profile.name)
            assertEquals("proxy.example", profile.serverAddress)
            XrayCore.create(profile.configJson).use { }
        }
    }

    @Test fun classicShadowsocksAeadImportThroughPublicPackageApi() {
        assumeTrue(java.lang.Boolean.getBoolean("xray.test.nativeImport"))
        // Classic AEAD-2017 shares the Shadowsocks import format and capability.
        assertTrue(XrayCore.ffiInfo().supportsProfileImport(XrayProfileFormat.Shadowsocks2022))
        val profile = XrayProfileImporter.profile(
            "ss://Y2hhY2hhMjAtaWV0Zi1wb2x5MTMwNTpzeW50aGV0aWMtc2VjcmV0@ss.example:8388#Classic",
            XrayProfileFormat.Shadowsocks2022)
        assertEquals("Classic", profile.name)
        assertEquals("ss.example", profile.serverAddress)
        assertTrue(profile.configJson.contains("\"method\":\"chacha20-ietf-poly1305\""))
        assertFalse(profile.toString().contains("synthetic-secret"))
        XrayCore.create(profile.configJson).use { }
    }

    @Test fun inflightProbeCancelThroughPublicPackageApi() {
        assumeTrue(java.lang.Boolean.getBoolean("xray.test.nativeImport"))
        assertTrue(XrayCore.ffiInfo().supports(XrayFfiCapability.OutboundProbeCancel))
        XrayCore.create("""{"outbounds":[{"protocol":"freedom"}]}""").use { core ->
            core.cancelOutboundProbes()
            core.cancelOutboundProbes()
        }
    }

    @Test fun tunPathCountersThroughPublicPackageApi() {
        assumeTrue(java.lang.Boolean.getBoolean("xray.test.nativeImport"))
        val version = XrayCore.ffiInfo().version
        assertEquals(1, version.major)
        assertTrue(version.minor >= 20)
        val config = """{"inbounds":[{"protocol":"tun"}],"outbounds":[{"protocol":"freedom"}]}"""
        XrayCore.create(config).use { core ->
            core.start()
            val stats = core.stats()
            val next = core.stats()
            assertTrue(next.tunLoopTurns >= stats.tunLoopTurns)
            assertTrue(next.tunStackPolls >= stats.tunStackPolls)
            // This in-memory TUN never starts the file descriptor pump.
            assertEquals(0L, stats.tunFdReadCalls)
            assertEquals(0L, stats.tunFdReadWouldBlock)
            assertEquals(0L, stats.tunFdWriteCalls)
        }
    }

    @Test fun networkChangeAndHysteriaLimitThroughPublicPackageApi() {
        assumeTrue(java.lang.Boolean.getBoolean("xray.test.nativeImport"))
        assertTrue(XrayCore.ffiInfo().supports(XrayFfiCapability.NetworkChange))
        val config = """{"inbounds":[{"protocol":"tun"}],"outbounds":[{"protocol":"freedom"}]}"""
        val limits = XrayHysteriaStreamLimits(maxTcpStreams = 1024, maxUdpSessions = 128)
        XrayCore.create(config, hysteriaStreamLimits = limits).use { core ->
            // Safe before start, and nothing here can move to another network.
            assertEquals(XrayNetworkChangeResult(0, 0), core.networkChanged())
            core.start()
            assertEquals(XrayNetworkChangeResult(0, 0), core.networkChanged())
        }
    }

    @Test fun runtimeWorkerThreadsThroughPublicPackageApi() {
        assumeTrue(java.lang.Boolean.getBoolean("xray.test.nativeImport"))
        assertTrue(XrayCore.ffiInfo().supports(XrayFfiCapability.RuntimeWorkerThreads))
        val config = """{"outbounds":[{"protocol":"freedom"}]}"""
        XrayCore.create(config, runtimeWorkerThreads = 2).use { }
        assertThrows(IllegalArgumentException::class.java) {
            XrayCore.create(config, runtimeWorkerThreads = 65).close()
        }
    }

    @Test fun salamanderAndHoppingSurvivePublicImportAndLoad() {
        assumeTrue(java.lang.Boolean.getBoolean("xray.test.nativeImport"))
        val profile = XrayProfileImporter.profile(
            "hy2://synthetic@example.test:443?obfs=salamander&obfs-password=synthetic-test&mport=443,8443-8444",
            XrayProfileFormat.Hysteria2,
        )
        val mask = JSONObject(profile.configJson).getJSONArray("outbounds").getJSONObject(0)
            .getJSONObject("streamSettings").getJSONObject("finalmask")
        val masks = mask.getJSONArray("udp")
        // Salamander first: Xray-core dials only an outermost, last udphop.
        assertEquals(2, masks.length())
        assertEquals("salamander", masks.getJSONObject(0).getString("type"))
        assertEquals("udphop", masks.getJSONObject(1).getString("type"))
        val hop = masks.getJSONObject(1).getJSONObject("settings")
        assertEquals("intervalLocal,intervalRemote", hop.getString("mode"))
        assertEquals("443,8443-8444", hop.getString("remotePorts"))
        // No quicParams of its own: the profile dials with ChromeParrot.
        assertFalse(mask.has("quicParams"))
        XrayCore.create(profile.configJson).use { }
    }

    @Test fun udpNoiseReachesBothQuicCarriersThroughNativeLoad() {
        assumeTrue(java.lang.Boolean.getBoolean("xray.test.nativeImport"))
        val carriers = listOf(
            """{"protocol":"hysteria","settings":{"version":2,"address":"127.0.0.1","port":443},
                "streamSettings":{"network":"hysteria","security":"tls","tlsSettings":{"serverName":"example.test"},
                "hysteriaSettings":{"version":2,"auth":"synthetic"},"finalmask":{"quicParams":{"disableChromeParrot":true},"udp":[
                {"type":"noise","settings":{"noise":[{"rand":"16-24","delay":1}]}},
                {"type":"salamander","settings":{"password":"synthetic"}}]}}}""",
            """{"protocol":"trojan","settings":{"address":"127.0.0.1","port":443,"password":"synthetic"},
                "streamSettings":{"network":"xhttp","security":"tls","tlsSettings":{"serverName":"example.test","alpn":["h3"]},
                "finalmask":{"quicParams":{"disableChromeParrot":true},"udp":[{"type":"noise","settings":{"noise":[{"rand":"16-24","delay":1}]}}]}}}""",
        )
        for (outbound in carriers) {
            val config = """{"inbounds":[{"protocol":"tun"}],"outbounds":[$outbound]}"""
            XrayCore.create(config).use { }
            assertThrows(XrayCoreException::class.java) {
                XrayCore.create(config.replace("\"rand\":\"16-24\"", "\"rand\":4097")).close()
            }
        }
    }

    @Test fun fragmentConfigurationReachesNativeValidation() {
        assumeTrue(java.lang.Boolean.getBoolean("xray.test.nativeImport"))
        val config = """
            {"inbounds":[{"protocol":"tun"}],"outbounds":[{"protocol":"trojan",
              "settings":{"address":"127.0.0.1","port":443,"password":"synthetic-test"},
              "streamSettings":{"network":"raw","security":"tls","tlsSettings":{"serverName":"example.test"},
                "finalmask":{"tcp":[{"type":"fragment","settings":{"packets":"tlshello","length":37,"delay":0}}]}}}]}
        """.trimIndent()
        XrayCore.create(config).use { }
        assertThrows(XrayCoreException::class.java) {
            XrayCore.create(config.replace("\"length\":37", "\"length\":0")).close()
        }
    }

    @Test fun newDialerProxyAndWireGuardDnsReachNativeValidation() {
        assumeTrue(java.lang.Boolean.getBoolean("xray.test.nativeImport"))
        val chain = """{"outbounds":[{"tag":"entry","protocol":"http","settings":{"address":"192.0.2.10","port":8080},"streamSettings":{"sockopt":{"dialerProxy":"exit"}}},{"tag":"exit","protocol":"freedom"}]}"""
        XrayCore.create(chain).use { }
        assertThrows(XrayCoreException::class.java) {
            XrayCore.create(chain.replace("\"dialerProxy\":\"exit\"", "\"dialerProxy\":\"missing\"")).close()
        }
        val wireguard = """{"outbounds":[{"protocol":"wireguard","settings":{"secretKey":"4242424242424242424242424242424242424242424242424242424242424242","address":["10.44.0.2"],"remoteDNS":["192.0.2.53"],"peers":[{"publicKey":"6363636363636363636363636363636363636363636363636363636363636363","endpoint":"192.0.2.1:51820"}]}}]}"""
        XrayCore.create(wireguard).use { }
        assertThrows(XrayCoreException::class.java) {
            XrayCore.create(wireguard.replace("192.0.2.53", "dns.example")).close()
        }
    }
}

// Compilation verifies that a host's VpnService subclass reaches the worker-count hook; the
// service's start path itself needs a device.
private class ConsumerVpnService : XrayVpnService() {
    override fun runtimeWorkerThreads(): Int? = 2
}
