package io.github.vrcmteam.vrcm.network.api.users

import io.github.vrcmteam.vrcm.di.modules.createNetworkJson
import io.github.vrcmteam.vrcm.network.api.notification.data.DefaultBoopEmoji
import io.github.vrcmteam.vrcm.network.supports.VRCApiException
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class UsersApiBoopTest {
    @Test
    fun everyDefaultSelectionSendsOnlyItsCanonicalIdAndRoundTripsFromNotifications() = runBlocking {
        val requests = mutableListOf<Map<String, String>>()
        val client = boopClient(json = createNetworkJson()) { request ->
            requests += request.bodyText().asJsonStringMap()
            HttpStatusCode.OK
        }
        try {
            val api = UsersApi(client)
            val choices = DefaultBoopEmoji.entries
            assertEquals(65, choices.distinctBy { it.id }.size)
            for (emoji in choices) {
                api.boop("usr_friend", emojiId = emoji.id)
                assertEquals(mapOf("emojiId" to emoji.id), requests.last())
                assertEquals(emoji, DefaultBoopEmoji.fromId(" ${requests.last().getValue("emojiId").uppercase()} "))
            }
            assertEquals(DefaultBoopEmoji.NoMic, DefaultBoopEmoji.fromId("default_nomic"))
            assertEquals(DefaultBoopEmoji.CantSee, DefaultBoopEmoji.fromId("default_cantsee"))
            assertEquals(DefaultBoopEmoji.ArrowPoint, DefaultBoopEmoji.fromId("default_arrowpoint"))
            assertEquals(DefaultBoopEmoji.NoHeadphones, DefaultBoopEmoji.fromId("default_noheadphones"))
        } finally {
            client.close()
        }
    }

    @Test
    fun customFileBoopSendsEmojiIdAndVersionWithoutNullFields() = runBlocking {
        var requestBody = ""
        val client = boopClient(json = createNetworkJson()) { request ->
            requestBody = request.bodyText()
            HttpStatusCode.OK
        }

        UsersApi(client).boop("usr_friend", emojiId = " file_emoji_123 ", emojiVersion = 2)

        val body = Json.parseToJsonElement(requestBody).jsonObject
        assertEquals(setOf("emojiId", "emojiVersion"), body.keys)
        assertEquals("file_emoji_123", body.getValue("emojiId").jsonPrimitive.content)
        assertEquals(2, body.getValue("emojiVersion").jsonPrimitive.int)
        client.close()
    }

    @Test
    fun inventoryBoopOnlySendsInventoryItemIdWithoutNullFields() = runBlocking {
        var requestBody = ""
        val client = boopClient(json = createNetworkJson()) { request ->
            requestBody = request.bodyText()
            HttpStatusCode.OK
        }

        UsersApi(client).boop("usr_friend", inventoryItemId = " inv_emoji_456 ")

        val body = Json.parseToJsonElement(requestBody).jsonObject
        assertEquals(setOf("inventoryItemId"), body.keys)
        assertEquals("inv_emoji_456", body.getValue("inventoryItemId").jsonPrimitive.content)
        client.close()
    }

    @Test
    fun invalidVersionAndBlankIdsAreSanitized() = runBlocking {
        val bodies = mutableListOf<String>()
        val client = boopClient(json = createNetworkJson()) { request ->
            bodies += request.bodyText()
            HttpStatusCode.OK
        }

        UsersApi(client).boop("usr_friend", emojiId = "file_abc", emojiVersion = 0)
        UsersApi(client).boop("usr_friend", emojiId = "  ", emojiVersion = 3, inventoryItemId = " ")

        val first = Json.parseToJsonElement(bodies[0]).jsonObject
        assertEquals(setOf("emojiId"), first.keys)
        assertEquals("file_abc", first.getValue("emojiId").jsonPrimitive.content)
        assertEquals(JsonObject(emptyMap()), Json.parseToJsonElement(bodies[1]).jsonObject)
        client.close()
    }

    @Test
    fun defaultBoopSendsEmptyObject() = runBlocking {
        var requestBody = ""
        val client = boopClient { request ->
            requestBody = request.bodyText()
            HttpStatusCode.OK
        }

        UsersApi(client).boop("usr_friend", emojiId = null)

        assertEquals("{}", requestBody)
        client.close()
    }

    @Test
    fun rateLimitIsRecognizedAsBoopCooldown() = runBlocking {
        val client = boopClient { HttpStatusCode.TooManyRequests }

        val error = assertFailsWith<VRCApiException> {
            UsersApi(client).boop("usr_friend", emojiId = null)
        }

        assertTrue(error.isBoopCooldown())
        client.close()
    }

    @Test
    fun forbiddenRecipientIsRecognizedAsBoopDisabled() = runBlocking {
        val client = boopClient { HttpStatusCode.Forbidden }

        val error = assertFailsWith<VRCApiException> {
            UsersApi(client).boop("usr_friend", emojiId = null)
        }

        assertTrue(error.isBoopDisabled())
        client.close()
    }

    private fun boopClient(
        json: Json = Json { ignoreUnknownKeys = true },
        status: (HttpRequestData) -> HttpStatusCode,
    ) = HttpClient(MockEngine) {
        engine {
            addHandler { request ->
                val responseStatus = status(request)
                respond(
                    content = if (responseStatus == HttpStatusCode.OK) {
                        """{"success":{"message":"ok","status_code":200}}"""
                    } else {
                        "cooldown"
                    },
                    status = responseStatus,
                    headers = headersOf(HttpHeaders.ContentType, "application/json"),
                )
            }
        }
        install(ContentNegotiation) {
            json(json)
        }
    }

    private fun HttpRequestData.bodyText(): String =
        (body as OutgoingContent.ByteArrayContent).bytes().decodeToString()

    private fun String.asJsonStringMap(): Map<String, String> =
        Json.parseToJsonElement(this).jsonObject.mapValues { (_, v) -> v.jsonPrimitive.content }
}
