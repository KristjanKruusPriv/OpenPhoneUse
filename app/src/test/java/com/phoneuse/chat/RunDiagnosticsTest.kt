package com.phoneuse.chat

import org.junit.Assert.*
import org.junit.Test

class RunDiagnosticsTest {
    @Test fun runPairIncludesTheRequestBeyondThePageBoundary() {
        java.sql.DriverManager.getConnection("jdbc:sqlite::memory:").use { db ->
            db.createStatement().use { s ->
                ChatDbSchema.create.forEach { s.execute(it) }
                s.execute("INSERT INTO conversations(id,title,updated_at) VALUES (1,'A',1),(2,'B',1)")
                repeat(42) { index ->
                    val topic = if (index == 1) 2 else 1
                    val role = if (index == 2) "ASSISTANT" else "USER"
                    s.execute("INSERT INTO messages(conversation_id,role,text,steps_json,created_at) VALUES($topic,'$role','row$index','[]',1)")
                }
            }
            db.prepareStatement(TimelineSql.RUN_PAIR).use { query ->
                listOf("1", "1", "3").forEachIndexed { index, arg -> query.setString(index + 1, arg) }
                query.executeQuery().use { rows ->
                    assertTrue(rows.next())
                    assertEquals("row2", rows.getString("text"))
                    assertTrue(rows.next())
                    assertEquals("row0", rows.getString("text"))
                    assertFalse(rows.next())
                }
            }
        }
    }

    @Test fun exportIsScopedAndMasked() {
        val step = StepLog("typed secret", "result secret", diagnostic = toolSummary("type_text", """{"index":3,"text":"secret"}"""))
        val request = ChatMessage(2, 3, MessageRole.USER, "request secret", emptyList(), 1)
        val reply = ChatMessage(3, 3, MessageRole.ASSISTANT, "answer secret", listOf(step), 2,
            extras = ReplyExtras(webSearches = 1, searchDetails = listOf(SearchDetail(listOf("query secret")))))
        val all = listOf(request.copy(id = 1, text = "unrelated"), request, reply)
        val masked = runReport(all, reply, false)
        assertFalse(masked.contains("secret"))
        assertTrue(masked.contains("type_text(index=3, text=***)"))
        val full = runReport(all, reply, true)
        assertTrue(full.contains("1. typed secret"))
        assertTrue(full.contains("query secret"))
        assertFalse(full.contains("unrelated"))
        assertFalse(runReport(listOf(request.copy(conversationId = 55), reply), reply, true).contains("request secret"))
        assertEquals(listOf(step), StepsCodec.decode(StepsCodec.encode(listOf(step))))
    }
}
