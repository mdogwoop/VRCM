package io.github.vrcmteam.vrcm.service

import com.russhwolf.settings.MapSettings
import io.github.vrcmteam.vrcm.core.shared.AccountSessionToken
import io.github.vrcmteam.vrcm.core.shared.SharedFlowCentre
import io.github.vrcmteam.vrcm.network.api.attributes.VRChatResponse
import io.github.vrcmteam.vrcm.network.api.notification.data.DefaultBoopEmoji
import io.github.vrcmteam.vrcm.network.supports.VRCApiException
import io.github.vrcmteam.vrcm.service.data.AccountDto
import io.github.vrcmteam.vrcm.storage.SettingsDao
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runTest
import org.koin.core.logger.EmptyLogger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BoopSubmissionGateTest {
    @Test
    fun sameRecipientCannotBeSubmittedTwiceUntilRequestFinishes() {
        val gate = BoopSubmissionGate()

        assertTrue(gate.tryStart("usr_friend"))
        assertFalse(gate.tryStart("usr_friend"))

        gate.finish("usr_friend")
        assertTrue(gate.tryStart("usr_friend"))
    }

    @Test
    fun accountSwitchMakesCompletedRequestStale() = runTest {
        val request = ControlledBoopRequest()
        val service = BoopService(request, SettingsDao(MapSettings()), EmptyLogger())
        try {
            SharedFlowCentre.emitAuthenticated(AccountDto(userId = "usr_a"))
            val send = async(start = CoroutineStart.UNDISPATCHED) {
                service.send("usr_friend", BoopPayload(emojiId = "default_heart"))
            }
            val capturedToken = request.started.await()

            SharedFlowCentre.emitAuthenticated(AccountDto(userId = "usr_b"))
            request.complete(
                AuthenticatedBoopResponse(
                    response = Result.success(
                        VRChatResponse(
                            success = VRChatResponse.VRChatResult("ok", 200)
                        )
                    ),
                    sessionToken = capturedToken,
                )
            )

            assertEquals(BoopResult.SessionChanged, send.await())
            assertTrue(service.recentEmojis("usr_a").isEmpty())
            assertTrue(service.recentEmojis("usr_b").isEmpty())
        } finally {
            SharedFlowCentre.emitLogout()
        }
    }

    @Test
    fun historyPersistsOnlySuccessfulDefaultEmojisAndMovesRepeatedSendsToFront() = runTest {
        val storage = MapSettings()
        val request = BoopRequest { session, _, payload ->
            val result = if (payload.emojiId == "default_wow") {
                VRChatResponse(error = VRChatResponse.VRChatResult("slow down", 429))
            } else {
                VRChatResponse(success = VRChatResponse.VRChatResult("ok", 200))
            }
            AuthenticatedBoopResponse(Result.success(result), session)
        }
        val service = BoopService(request, SettingsDao(storage), EmptyLogger())
        try {
            SharedFlowCentre.emitAuthenticated(AccountDto(userId = "usr_a"))
            val sent = DefaultBoopEmoji.entries.filterNot { it == DefaultBoopEmoji.Wow }.take(19)
            for (emoji in sent) {
                service.send("usr_friend", BoopPayload(emojiId = emoji.id))
            }
            service.send("usr_other", BoopPayload(emojiId = sent[2].id))
            service.send("usr_friend", BoopPayload(emojiId = "default_wow"))
            service.send("usr_friend", BoopPayload.Default)
            service.send("usr_friend", BoopPayload(emojiId = "file_custom", emojiVersion = 1))
            service.send("usr_friend", BoopPayload(inventoryItemId = "inv_item"))
            service.send("usr_friend", BoopPayload(emojiId = "default_unknown"))

            SharedFlowCentre.emitAuthenticated(AccountDto(userId = "usr_b"))
            service.send("usr_friend", BoopPayload(emojiId = "default_keyboard"))

            val restored = BoopService(request, SettingsDao(storage), EmptyLogger())
            // The rejected Wow and the oldest accepted choice have no place in the 18 slots.
            val history = restored.recentEmojis("usr_a")
            assertEquals(18, history.size)
            assertEquals(sent[2], history.first())
            assertEquals(sent.last(), history[1])
            assertEquals(sent[1], history.last())
            assertEquals(sent.drop(1).toSet(), history.toSet())
            assertEquals(listOf(DefaultBoopEmoji.Keyboard), restored.recentEmojis("usr_b"))
        } finally {
            SharedFlowCentre.emitLogout()
        }
    }

    @Test
    fun forbiddenRecipientMapsToDisabledResult() = runTest {
        val request = ControlledBoopRequest()
        val service = BoopService(request, SettingsDao(MapSettings()), EmptyLogger())
        try {
            SharedFlowCentre.emitAuthenticated(AccountDto(userId = "usr_a"))
            val send = async(start = CoroutineStart.UNDISPATCHED) {
                service.send("usr_friend", BoopPayload(emojiId = "default_heart"))
            }
            val capturedToken = request.started.await()

            request.complete(
                AuthenticatedBoopResponse(
                    response = Result.failure(
                        VRCApiException("Forbidden", 403, "Boops are disabled"),
                    ),
                    sessionToken = capturedToken,
                ),
            )

            assertEquals(BoopResult.Disabled, send.await())
            assertTrue(service.recentEmojis("usr_a").isEmpty())
        } finally {
            SharedFlowCentre.emitLogout()
        }
    }
}

private class ControlledBoopRequest : BoopRequest {
    val started = CompletableDeferred<AccountSessionToken>()
    private val completion = CompletableDeferred<AuthenticatedBoopResponse>()

    override suspend fun send(
        sessionToken: AccountSessionToken,
        userId: String,
        payload: BoopPayload,
    ): AuthenticatedBoopResponse {
        started.complete(sessionToken)
        return completion.await()
    }

    fun complete(result: AuthenticatedBoopResponse) {
        completion.complete(result)
    }
}
