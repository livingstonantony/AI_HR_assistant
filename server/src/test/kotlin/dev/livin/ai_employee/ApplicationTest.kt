package dev.livin.ai_employee

import dev.livin.ai_employee.mcp.buildEmployeeMCPServer
import dev.livin.ai_employee.repository.EmployeeRepository
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlinx.coroutines.runBlocking
import kotlin.test.*

class ApplicationTest {

    @Test
    fun testRoot() = testApplication {
        application {
            module(dev.livin.ai_employee.repository.EmployeeRepository())
        }
        val response = client.get("/")
        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals("Hello, Ktor!", response.bodyAsText())
    }

    @Test
    fun testSwaggerUI() = testApplication {
        application {
            module(EmployeeRepository())
        }
        val response = client.get("/swagger")
        assertTrue(response.status == HttpStatusCode.OK || response.status == HttpStatusCode.Found || response.status == HttpStatusCode.MovedPermanently)
    }

    @Test
    fun testMCPEndpoint() = testApplication {
        application {
            val repo = EmployeeRepository()
            module(repo)
            mcp(repo)
        }
        val initResponse = client.post("/mcp") {
            header(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            setBody("""
                {
                    "jsonrpc": "2.0",
                    "id": 1,
                    "method": "initialize",
                    "params": {
                        "protocolVersion": "2024-11-05",
                        "capabilities": {},
                        "clientInfo": {
                            "name": "test-client",
                            "version": "1.0.0"
                        }
                    }
                }
            """.trimIndent())
        }
        assertEquals(HttpStatusCode.OK, initResponse.status)
        val body = initResponse.bodyAsText()
        assertTrue(body.contains("employee_mcp_server"), "Response should contain server name: $body")
    }

    @Test
    fun testMCPTools() {
        runBlocking {
            val repo = EmployeeRepository()
            val server = buildEmployeeMCPServer(repo)
            assertNotNull(server)
        }
    }
}