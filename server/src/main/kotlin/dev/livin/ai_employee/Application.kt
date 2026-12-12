package dev.livin.ai_employee

import dev.livin.ai_employee.mcp.buildEmployeeMCPServer
import dev.livin.ai_employee.repository.EmployeeRepository
import dev.livin.ai_employee.routes.employeeRoutes
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.*
import io.ktor.server.cio.CIO
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.plugins.swagger.swaggerUI
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.modelcontextprotocol.kotlin.sdk.server.mcpStreamableHttp
import io.modelcontextprotocol.kotlin.sdk.types.McpJson

fun main() {

    System.setProperty("io.ktor.development", "true")

    val employeeRepository = EmployeeRepository()
    embeddedServer(

        CIO,
        port = 8080, host = "0.0.0.0",

    ) {
        http()
        module(employeeRepository)
        mcp(employeeRepository)
    }
        .start(wait = true)
}

fun Application.module(employeeRepository: EmployeeRepository) {

    install(ContentNegotiation) {
        json(McpJson)
    }

    routing {
        swaggerUI(path = "swagger", swaggerFile = "openapi/documentation.yaml")

        get("/") {
            call.respondText(sayHello("Ktor"))
        }

        employeeRoutes(employeeRepository)
    }


}

fun Application.http(){

    install(CORS) {
        allowMethod(HttpMethod.Options)
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Delete)
        allowMethod(HttpMethod.Patch)
        allowHeader(HttpHeaders.Authorization)
        allowHeader(HttpHeaders.ContentType)
        allowHeader(HttpHeaders.Accept)
        allowHeader("Mcp-Session-Id")
        allowHeader("Last-Event-ID")
        exposeHeader("Mcp-Session-Id")
        anyHost()
    }
}

fun Application.mcp(repository: EmployeeRepository) {
    mcpStreamableHttp(
        path = "/mcp",
        enableDnsRebindingProtection = false
    ) {
        buildEmployeeMCPServer(repository)
    }
}
