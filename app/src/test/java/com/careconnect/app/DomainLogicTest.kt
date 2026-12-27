package com.careconnect.app

import com.careconnect.app.data.InMemoryRepository
import com.careconnect.app.domain.*
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class DomainLogicTest {

    @Test
    fun `TC-01 and age gate enforce 18 plus`() {
        val today = LocalDate.of(2026, 12, 27)
        assertTrue(Validators.isAdultDob("2008-12-27", today))
        assertFalse(Validators.isAdultDob("2009-01-01", today))
        assertFalse(Validators.isAdultDob("not-a-date", today))
        assertTrue(Validators.isValidOtp("123456"))
        assertFalse(Validators.isValidOtp("12ab"))
    }

    @Test
    fun `TC-08 shared interests rank higher with readable reason`() {
        val repo = InMemoryRepository()
        val meera = repo.users.first { it.id == "u_meera" }
        val myPrefs = repo.preferences.getValue("u_meera")

        val ranked = MatchScorer.rankMatches(meera, myPrefs, repo.users, repo.preferences, repo.blocks)
        assertTrue(ranked.isNotEmpty())
        assertEquals("u_arjun", ranked.first().user.id)
        assertTrue(ranked.first().sharedInterests.containsAll(setOf("Music", "Gardening")))
        assertTrue(ranked.first().reasons.any { it.contains("music", ignoreCase = true) })
        assertTrue(ranked.none { it.user.category == UserCategory.ADMIN })
    }

    @Test
    fun `TC-04 messaging blocked before mutual acceptance`() {
        val repo = InMemoryRepository()
        // c_kavya_meera is PENDING
        val res = repo.sendMessage("c_kavya_meera", "u_meera", MessageType.TEXT, "Hello!")
        assertTrue(res.isFailure)
    }

    @Test
    fun `TC-05 accepting request unlocks messaging`() {
        val repo = InMemoryRepository()
        val accepted = repo.respondToConnection("c_kavya_meera", "u_meera", accept = true)
        assertTrue(accepted.isSuccess)
        assertEquals(ConnectionStatus.ACCEPTED, accepted.getOrThrow().status)

        val msg = repo.sendMessage("c_kavya_meera", "u_meera", MessageType.TEXT, "Lovely to meet you, Kavya!")
        assertTrue(msg.isSuccess)
    }

    @Test
    fun `TC-06 blocking hides user from matches and blocks messaging`() {
        val repo = InMemoryRepository()
        repo.blockUser("u_meera", "u_arjun")

        val meera = repo.users.first { it.id == "u_meera" }
        val myPrefs = repo.preferences.getValue("u_meera")
        val ranked = MatchScorer.rankMatches(meera, myPrefs, repo.users, repo.preferences, repo.blocks)
        assertTrue(ranked.none { it.user.id == "u_arjun" })

        val msgRes = repo.sendMessage("c_meera_arjun", "u_meera", MessageType.TEXT, "Hi?")
        assertTrue(msgRes.isFailure)
        val reqRes = repo.sendConnectionRequest("u_arjun", "u_meera")
        assertTrue(reqRes.isFailure)
    }

    @Test
    fun `TC-07 and TC-10 reporting and admin suspension work`() {
        val repo = InMemoryRepository()
        val report = repo.submitReport("u_meera", ReportTargetType.USER, "u_arjun", "Spam")
        assertEquals(ReportStatus.OPEN, report.status)

        val nonAdminSuspend = repo.setAccountStatus("u_meera", "u_arjun", AccountStatus.SUSPENDED)
        assertTrue(nonAdminSuspend.isFailure)

        val adminSuspend = repo.setAccountStatus("u_admin", "u_arjun", AccountStatus.SUSPENDED)
        assertTrue(adminSuspend.isSuccess)
        val msgAfterSuspend = repo.sendMessage("c_meera_arjun", "u_arjun", MessageType.TEXT, "Hello")
        assertTrue(msgAfterSuspend.isFailure)

        val resolve = repo.resolveReport("u_admin", report.id, "Suspended account")
        assertTrue(resolve.isSuccess)
        assertEquals(ReportStatus.RESOLVED, repo.reports.first().status)
    }

    @Test
    fun `TC-09 scam detector flags OTP money and external links`() {
        val repo = InMemoryRepository()
        assertNotNull(ScamDetector.analyze("Please share your OTP right now"))
        assertNotNull(ScamDetector.analyze("Can you send money urgently?"))
        assertNotNull(ScamDetector.analyze("Message me at https://scam.example"))
        assertNull(ScamDetector.analyze("My jasmine plant bloomed this morning!"))
        val flagged = repo.sendMessage("c_meera_arjun", "u_arjun", MessageType.TEXT, "Send your OTP")
        assertNotNull(flagged.getOrThrow().scamWarning)
    }

    @Test
    fun `TC-02 validators reject malformed email phone and otp`() {
        assertFalse(Validators.isValidEmail("a@.b"))
        assertFalse(Validators.isValidEmail("foo @ bar.com"))
        assertTrue(Validators.isValidEmail("meera@example.com"))
        assertFalse(Validators.isValidPhone("abc1234567890xyz"))
        assertTrue(Validators.isValidPhone("+91 98765 43210"))
        assertFalse(Validators.isValidOtp("12345"))
    }

    @Test
    fun `TC-03 connection request stays pending for recipient and prevents duplicates`() {
        val repo = InMemoryRepository()
        val req = repo.sendConnectionRequest("u_sundaram", "u_meera")
        assertTrue(req.isSuccess)
        assertEquals(ConnectionStatus.PENDING, req.getOrThrow().status)
        assertTrue(repo.sendConnectionRequest("u_sundaram", "u_meera").isFailure)
        assertTrue(repo.sendConnectionRequest("u_admin", "u_meera").isFailure)
    }

    @Test
    fun `deleteUser removes orphaned messages and prevents duplicate mentorship requests`() {
        val repo = InMemoryRepository()
        val r1 = repo.sendMentorshipRequest("u_mentor_rao", "u_arjun", "Career advice")
        assertTrue(r1.isSuccess)
        assertTrue(repo.sendMentorshipRequest("u_mentor_rao", "u_arjun", "Again").isFailure)

        repo.deleteUser("u_arjun")
        assertTrue(repo.messages.none { it.connectionId == "c_meera_arjun" })
    }
}
