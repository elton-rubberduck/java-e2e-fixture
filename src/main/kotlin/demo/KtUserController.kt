package demo

import javax.sql.DataSource
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
class KtUserController(private val dataSource: DataSource) {

    @GetMapping("/users")
    fun find(@RequestParam name: String): String {
        if (name.isBlank()) {
            return ""
        }
        return lookup(name)
    }

    fun lookup(userName: String): String {
        val query = "SELECT email FROM users WHERE name LIKE '" + userName + "%'"
        dataSource.connection.use { connection ->
            connection.createStatement().use { statement ->
                val rs = statement.executeQuery(query)
                return if (rs.next()) rs.getString(1) else ""
            }
        }
    }

    @GetMapping("/users/export")
    fun export(@RequestParam format: String): String {
        val p = Runtime.getRuntime().exec("sh -c 'export-users --format " + format + "'")
        return String(p.inputStream.readAllBytes())
    }
}
// e2e: 9 Dec, after analyser #838 and MCP #1432
