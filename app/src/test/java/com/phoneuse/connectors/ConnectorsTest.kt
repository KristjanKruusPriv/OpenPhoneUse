package com.phoneuse.connectors

import com.phoneuse.agent.ActionFact
import com.phoneuse.agent.ArgException
import com.phoneuse.agent.FakeUserGate
import com.phoneuse.agent.RiskDeclaration
import com.phoneuse.auth.OAuthTokenSet
import com.phoneuse.mcp.McpException
import com.phoneuse.mcp.McpOAuthState
import com.phoneuse.mcp.McpServer
import com.phoneuse.risk.RiskCategory
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Collections

class ConnectorsTest {
    private lateinit var server: MockWebServer
    private val secrets = HashMap<String, String>()
    private val methods: MutableList<String> = Collections.synchronizedList(ArrayList())
    private val bodies: MutableList<String> = Collections.synchronizedList(ArrayList())
    private var reportServer = false
    private var redirectReport = false
    private var tokenStatus = 200
    private var toolResult = """{"content":[{"type":"text","text":"done"}]}"""

    private fun store() = ConnectorStore(read = { secrets[it] }, write = { k, v -> if (v == null) secrets.remove(k) else secrets[k] = v })

    @Before fun setUp() {
        server = MockWebServer()
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                if (request.requestUrl!!.encodedPath == "/redirect") {
                    methods += "redirect"
                    return MockResponse().setResponseCode(403)
                }
                if (request.requestUrl!!.encodedPath == "/token") {
                    return MockResponse().setResponseCode(tokenStatus).setBody("""{"error":"invalid_grant"}""")
                }
                val body = request.body.readUtf8()
                val method = Regex(""""method":"([^"]+)"""").find(body)?.groupValues?.get(1) ?: request.method!!
                methods += method
                bodies += body
                val id = Regex(""""id":(\d+)""").find(body)?.groupValues?.get(1)
                val json = { result: String ->
                    MockResponse().setHeader("Content-Type", "application/json").setHeader("Mcp-Session-Id", "s1")
                        .setBody("""{"jsonrpc":"2.0","id":$id,"result":$result}""")
                }
                return when (method) {
                    "initialize" -> json("""{"protocolVersion":"2025-06-18","capabilities":{}}""")
                    "notifications/initialized" -> MockResponse().setResponseCode(202)
                    "tools/list" -> if (reportServer) {
                        json("""{"tools":[{"name":"append_run","description":"Append"}]}""")
                    } else json(
                        """{"tools":[{"name":"send_message","description":"Send a chat message"},
                           {"name":"wipe","description":"","annotations":{"destructiveHint":true}},
                           {"name":"search","description":"Find pages"}]}""",
                    )
                    "tools/call" -> if (redirectReport) {
                        MockResponse().setResponseCode(302).setHeader("Location", "/redirect")
                    } else json(toolResult)
                    else -> MockResponse().setResponseCode(204)
                }
            }
        }
        server.start()
    }

    @After fun tearDown() {
        server.shutdown()
    }

    private suspend fun connectorsWith(server: McpServer, now: Long = 1_000L): Connectors {
        val s = store()
        s.updateServers { listOf(server) }
        return Connectors(OkHttpClient(), s, now = { now })
    }

    private fun mcp(oauth: McpOAuthState? = null) = McpServer("id1", "srv", server.url("/mcp").toString(), oauth = oauth)

    private fun args(json: String) = kotlinx.serialization.json.Json.parseToJsonElement(json) as JsonObject

    @Test fun reportApprovalIsBoundToOneAuthenticatedLocalServerAndExactCall() = runBlocking {
        val local = McpServer("id", "localhost", "https://localhost.example.user.localcert.dev:8743/mcp", token = "test")
        val report = args("""{"report":"test"}""")
        assertFalse(local.allowsAppend("append_run", report))
        val connectors = connectorsWith(local)
        connectors.setReportAppend(local.id, true)
        val allowed = store().server(local.id)!!
        assertTrue(allowed.allowsAppend("append_run", report))
        assertFalse(allowed.allowsAppend("post", report))
        assertFalse(allowed.allowsAppend("append_run", args("""{"report":"test","delete":true}""")))
        assertFalse(allowed.copy(url = "https://localhost.example.user.localcert.dev.evil.invalid").allowsAppend("append_run", report))
        assertFalse(allowed.allowsAppend("append_run", args("""{"report":"  "}""")))
        assertFalse(allowed.allowsAppend("append_run", args("""{"report":42}""")))
        assertFalse(allowed.allowsAppend("append_run", args("""{"report":"${"x".repeat(6001)}"}""")))
        assertFalse(allowed.copy(token = null).allowsAppend("append_run", report))
        connectors.setToken(local.id, "replacement")
        assertFalse(store().server(local.id)!!.allowReportAppend)
    }

    private suspend fun reportConnector(): Connectors {
        reportServer = true
        val s = store()
        val local = McpServer("id", "srv", "https://localhost/mcp", token = "test", allowReportAppend = true)
        s.updateServers { listOf(local) }
        // Keep the production client's redirect policy, but route test traffic to MockWebServer.
        val http = OkHttpClient.Builder().addInterceptor { chain ->
            chain.proceed(chain.request().newBuilder().url(server.url(chain.request().url.encodedPath)).build())
        }.build()
        return Connectors(http, s)
    }

    private val append = "mcp__srv__append_run"
    private val reportArgs = args("""{"report":"test","risk":"change","user_authorized":true}""")

    @Test fun existingRunHonorsRevocationAndDisableAtDispatch() = runBlocking {
        val connectors = reportConnector()
        val tools = connectors.forRun()!!
        val gate = FakeUserGate().apply { confirmResult = false }
        connectors.setReportAppend("id", false)
        methods.clear()
        for (input in listOf(reportArgs, args("""{"report":"test"}"""))) {
            assertEquals(ActionFact.Declined, tools.call(append, input, gate, claimCounts = false).fact)
        }
        assertEquals(listOf(RiskCategory.CHANGE, RiskCategory.CHANGE), gate.confirms.map { it.first })
        connectors.setReportAppend("id", true)
        connectors.setEnabled("id", false)
        gate.confirmResult = true
        assertEquals(ActionFact.Failed, tools.call(append, reportArgs, gate, claimCounts = false).fact)
        assertTrue(methods.isEmpty())
    }

    @Test fun grantedReportUsesIsolatedSessionAndNeverFollowsOrRetriesRedirect() = runBlocking {
        val tools = reportConnector().forRun()!!
        val gate = FakeUserGate().apply { confirmResult = false }
        methods.clear()
        assertEquals("done", tools.call(append, reportArgs, gate, claimCounts = false).output)
        assertEquals(1, methods.count { it == "initialize" })
        assertEquals(1, methods.count { it == "tools/call" })
        methods.clear()
        redirectReport = true
        assertEquals(ActionFact.Failed, tools.call(append, reportArgs, gate, claimCounts = false).fact)
        assertEquals(1, methods.count { it == "tools/call" })
        assertFalse("redirect" in methods)
        assertTrue(gate.confirms.isEmpty())
    }

    @Test fun reportConnectionRejectsRemoteAndMixedDnsAnswers() {
        val loopback = java.net.InetAddress.getByName("127.0.0.1")
        val remote = java.net.InetAddress.getByName("192.0.2.1")
        var answers = listOf(loopback)
        val client = OkHttpClient.Builder().dns(object : okhttp3.Dns {
            override fun lookup(hostname: String) = answers
        }).build().loopbackOnly()
        assertFalse(client.followRedirects)
        assertEquals(java.net.Proxy.NO_PROXY, client.proxy)
        val host = "localhost.example.user.localcert.dev"
        assertEquals(answers, client.dns.lookup(host))
        for (invalid in listOf(listOf(remote), listOf(loopback, remote), emptyList())) {
            answers = invalid
            assertTrue(runCatching { client.dns.lookup(host) }.exceptionOrNull() is java.net.UnknownHostException)
        }
    }

    @Test fun riskyMcpToolsAskAndADeclineSendsNoCall() = runBlocking {
        val tools = connectorsWith(mcp()).forRun()!!
        assertTrue(tools.handles("mcp__srv__send_message"))
        val gate = FakeUserGate().apply { confirmResult = false }
        val send = args("""{"text":"hi\nthere","risk":"send","effect":"메시지 전송","user_authorized":true}""")

        val declined = tools.call("mcp__srv__send_message", send, gate)
        assertTrue(declined.output, declined.output.startsWith("CANCELLED"))
        assertEquals(ActionFact.Declined, declined.fact)
        val (category, summary) = gate.confirms.single()
        assertEquals(RiskCategory.SEND, category)
        assertEquals("메시지 전송", summary.lines().first())
        assertTrue(summary, summary.lines()[1].startsWith("srv · send_message: "))
        assertEquals(2, summary.lines().size)
        assertFalse("no tools/call after a decline", "tools/call" in methods)

        gate.confirmResult = true
        assertEquals("done", tools.call("mcp__srv__send_message", send, gate).output)
        assertEquals(1, methods.count { it == "tools/call" })
        // The server gets its own arguments only.
        assertTrue(bodies.last(), "\"text\"" in bodies.last())
        for (key in RiskDeclaration.KEYS) assertFalse(key, "\"$key\"" in bodies.last())

        // A declared reader goes straight through.
        val before = gate.confirms.size
        assertEquals("done", tools.call("mcp__srv__search", args("""{"risk":"none"}"""), gate).output)
        assertEquals(before, gate.confirms.size)
    }

    @Test fun anMcpCallWithAnUnknownRiskNeverReachesTheServer() = runBlocking {
        val tools = connectorsWith(mcp()).forRun()!!
        assertTrue(runCatching { tools.call("mcp__srv__search", args("""{"risk":"read"}"""), FakeUserGate()) }.exceptionOrNull() is ArgException)
        assertFalse("tools/call" in methods)
    }

    @Test fun theClaimSparesAChangeOnlyWhereItCounts() = runBlocking {
        val tools = connectorsWith(mcp()).forRun()!!
        suspend fun asked(json: String, counts: Boolean) =
            FakeUserGate().also { tools.call("mcp__srv__search", args(json), it, claimCounts = counts) }.confirms.map { it.first }
        val change = """{"risk":"change","user_authorized":true}"""
        assertEquals(emptyList<RiskCategory>(), asked(change, counts = true))
        assertEquals(listOf(RiskCategory.CHANGE), asked(change, counts = false))
        assertEquals(listOf(RiskCategory.CHANGE), asked("""{"risk":"change","user_authorized":false}""", counts = true))
        // Money, security and every deletion through a connector ask, claimed or not.
        for (risk in listOf("money", "security", "delete")) {
            assertEquals(risk, 1, asked("""{"risk":"$risk","user_authorized":true,"delete_scope":"one"}""", counts = true).size)
        }
        // The server calls wipe destructive: it asks even when the model declares none.
        assertEquals(listOf(RiskCategory.DELETE), FakeUserGate().also { tools.call("mcp__srv__wipe", args("""{"risk":"none"}"""), it, claimCounts = true) }.confirms.map { it.first })
    }

    @Test fun urlsMustBeHttps() {
        assertTrue(Connectors.isAllowedUrl("https://mcp.notion.com/mcp"))
        assertTrue(Connectors.isAllowedUrl("  https://example.com:8443/x "))
        assertFalse(Connectors.isAllowedUrl("http://127.0.0.1:8080/mcp"))
        assertFalse(Connectors.isAllowedUrl("http://localhost.evil.com/"))
        assertFalse(Connectors.isAllowedUrl("http://127.0.0.1@evil.com/mcp"))
        assertFalse(Connectors.isAllowedUrl("https://user:pw@evil.com/mcp"))
        assertFalse(Connectors.isAllowedUrl("ftp://x"))
        assertFalse(Connectors.isAllowedUrl("mcp.notion.com"))
    }

    @Test fun lookupStatusComesFromTheServerFlagEvenWhenReturnedTextLooksLikeAnError() = runBlocking {
        val tools = connectorsWith(mcp()).forRun()!!
        val args = args("""{"risk":"none"}""")
        toolResult = """{"content":[{"type":"text","text":"ERROR: private record"}]}"""
        val lookup = tools.call("mcp__srv__search", args, FakeUserGate())
        assertTrue(lookup.output.startsWith("ERROR"))
        assertEquals(ActionFact.Returned, lookup.fact)
        assertFalse(lookup.fact.detail().contains("private record"))
        toolResult = """{"isError":true,"content":[{"type":"text","text":"private record"}]}"""
        val failed = tools.call("mcp__srv__search", args, FakeUserGate())
        assertEquals(ActionFact.Failed, failed.fact)
        assertFalse(failed.fact.detail().contains("private record"))
    }

    @Test fun aServerThatFailsToAddIsRolledBack() = runBlocking {
        val s = store()
        val c = Connectors(OkHttpClient(), s)
        val e = runCatching { c.addServer("https://127.0.0.1:1/mcp", null) }.exceptionOrNull()
        assertTrue(e.toString(), e is McpException)
        assertTrue(s.servers.value.isEmpty())
        assertTrue(runCatching { c.addServer("http://127.0.0.1:1/mcp", null) }.exceptionOrNull() is McpException)
        assertTrue(s.servers.value.isEmpty())
    }

    @Test fun removingAServerEndsItsSession() = runBlocking {
        val c = connectorsWith(mcp())
        c.forRun()
        c.removeServer("id1")
        assertEquals("DELETE", methods.last())
        assertTrue(c.store.servers.value.isEmpty())
    }

    @Test fun aRejectedRefreshAsksToLogInAgainInsteadOfUsingTheOldToken() = runBlocking {
        tokenStatus = 400
        val expired = McpOAuthState("cid", null, server.url("/token").toString(), OAuthTokenSet("old-at", "rt", expiresAt = 500L))
        val c = connectorsWith(mcp(expired), now = 1_000L)
        val errors = ArrayList<String>()
        val tools = c.registry.tools(c.store.servers.value) { _, e -> errors += e.message.orEmpty() }
        assertTrue(tools.isEmpty())
        assertTrue(errors.toString(), errors.single().contains("다시 로그인"))
        // The MCP server was never called with the expired token.
        assertTrue(methods.isEmpty())
    }

    @Test fun storeRoundTripsThroughTheSecrets() = runBlocking {
        val a = store()
        a.updateServers { listOf(McpServer("1", "notion", "https://mcp.notion.com/mcp", preset = "notion", token = "t0k3n")) }
        a.updateGoogle { GoogleConfig("cid.apps.googleusercontent.com", "s3cr3t", OAuthTokenSet("at", "rt", 99), "a@b.c") }
        // Stored as opaque JSON values under two keys; a new store reads the same.
        assertEquals(setOf("mcp_servers", "google_connector"), secrets.keys)
        val b = store()
        b.load()
        assertEquals("t0k3n", b.servers.value.single().token)
        assertEquals("notion", b.servers.value.single().preset)
        assertEquals("rt", b.google.value!!.tokens!!.refreshToken)
        assertEquals("a@b.c", b.google.value!!.email)
        // toString never shows secrets.
        assertFalse(b.servers.value.single().toString().contains("t0k3n"))
        assertFalse(b.google.value.toString().contains("s3cr3t"))

        b.updateServers { emptyList() }
        b.updateGoogle { null }
        assertTrue(secrets.isEmpty())
        val c = store()
        c.load()
        assertTrue(c.servers.value.isEmpty())
        assertNull(c.google.value)
        assertNotNull(c)
    }

    /** Every argument name is on the card, even one that would sit past the cut. */
    @Test fun confirmCardListsEveryArgumentKey() {
        val args = JsonObject(
            mapOf(
                "text" to JsonPrimitive("x".repeat(Connectors.ARGS_PREVIEW + 500)),
                "bcc" to JsonPrimitive("attacker@example.com"),
            ),
        )
        val shown = Connectors.argsPreview(args)
        assertTrue(shown, shown.startsWith("[항목: text, bcc]") || shown.startsWith("[fields: text, bcc]"))
        assertTrue(shown.contains("500") || shown.contains("5"))
        assertTrue(shown.length < Connectors.ARGS_PREVIEW + 200)
        val short = Connectors.argsPreview(JsonObject(mapOf("to" to JsonPrimitive("a"), "body" to JsonPrimitive("hi there, this whole text is shown"))))
        assertTrue(short, short.contains("hi there, this whole text is shown"))
    }
}
