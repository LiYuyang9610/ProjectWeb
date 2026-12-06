package org.lyy.sharing

import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.queryForObject
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/room/db")
final class DbCheckController(private val jdbcTemplate: JdbcTemplate, private val mongoTemplate: MongoTemplate
) {
    @GetMapping("/db-check")
    final fun checkDatabases(): Map<String, Any?> {
        val pgDb = jdbcTemplate.queryForObject<String>("SELECT current_database()")

        val doc = mapOf("ping" to "ok", "ts" to System.currentTimeMillis())
        mongoTemplate.insert(doc, "health_check")
        val mongoCount = mongoTemplate.getCollection("health_check").countDocuments()

        return mapOf(
            "postgres_db" to pgDb,
            "mongo_db" to mongoTemplate.db.name,
            "mongo_health_docs" to mongoCount
        )
    }
}