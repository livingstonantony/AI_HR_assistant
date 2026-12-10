package dev.livin.ai_employee.mcp
import dev.livin.ai_employee.model.EmployeeDetails
import dev.livin.ai_employee.repository.EmployeeRepository
import io.modelcontextprotocol.kotlin.sdk.server.Server
import io.modelcontextprotocol.kotlin.sdk.server.ServerOptions
import io.modelcontextprotocol.kotlin.sdk.types.CallToolResult
import io.modelcontextprotocol.kotlin.sdk.types.CompleteRequest
import io.modelcontextprotocol.kotlin.sdk.types.CompleteResult
import io.modelcontextprotocol.kotlin.sdk.types.GetPromptResult
import io.modelcontextprotocol.kotlin.sdk.types.Implementation
import io.modelcontextprotocol.kotlin.sdk.types.ListToolsRequest
import io.modelcontextprotocol.kotlin.sdk.types.ListToolsResult
import io.modelcontextprotocol.kotlin.sdk.types.LoggingLevel
import io.modelcontextprotocol.kotlin.sdk.types.LoggingMessageNotification
import io.modelcontextprotocol.kotlin.sdk.types.LoggingMessageNotificationParams
import io.modelcontextprotocol.kotlin.sdk.types.Method
import io.modelcontextprotocol.kotlin.sdk.types.PromptArgument
import io.modelcontextprotocol.kotlin.sdk.types.PromptMessage
import io.modelcontextprotocol.kotlin.sdk.types.ReadResourceResult
import io.modelcontextprotocol.kotlin.sdk.types.ResourceTemplateReference
import io.modelcontextprotocol.kotlin.sdk.types.Role
import io.modelcontextprotocol.kotlin.sdk.types.ServerCapabilities
import io.modelcontextprotocol.kotlin.sdk.types.TextContent
import io.modelcontextprotocol.kotlin.sdk.types.TextResourceContents
import io.modelcontextprotocol.kotlin.sdk.types.Tool
import io.modelcontextprotocol.kotlin.sdk.types.ToolSchema
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.double
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject


// -- Completion suggestion list -------------------
private val DEPARTMENTS = listOf("Engineering", "Product", "Design", "Marketing", "Finance", "Sales", "HR")
private val DESIGNATIONS = listOf(
    "Software Engineer",
    "Product Manager",
    "Designer",
    "Marketing Specialist",
    "Financial Analyst",
    "Sales Representative",
    "HR Manager"
)


// Small page size so pagination can be tested easily
private const val TOOLS_PAGE_SIZE = 3

// Cursor-base page slicer: cursor is a string-encoded offset integer
private fun <T> List<T>.page(cursor: String?): Pair<List<T>, String?> {
    val offset = cursor?.toIntOrNull() ?: 0
    val slice = drop(offset).take(TOOLS_PAGE_SIZE)
    val next = if (offset + TOOLS_PAGE_SIZE < this.size) (offset + TOOLS_PAGE_SIZE).toString() else null
    return slice to next
}


// -- Public factory -------------------------------------
fun buildEmployeeMCPServer(repo: EmployeeRepository): Server {

    val server = Server(
        serverInfo = Implementation(name = "employee_mcp_server", version = "1.0.0"), options = ServerOptions(
            capabilities = ServerCapabilities(
                tools = ServerCapabilities.Tools(true),
                resources = ServerCapabilities.Resources(subscribe = false, listChanged = false),
                prompts = ServerCapabilities.Prompts(listChanged = false),
                logging = ServerCapabilities.Logging, // enables logging capability
                completions = ServerCapabilities.Completions // enables completion capability
            ),
        ),
        // Instruction are show to the LLM / MCP Inspector about how use this server
        instructions = """
            This is an Employee Management MCP server.
            Use the tools to list. search, and add employees to the company.
            Use the prompts for guided HR workflows.
            Resources expose raw employee and department data.
        """.trimIndent()
    )


    server.registerCompanyResources()
    server.registerEmployeeTools(repo)
    server.registerEmployeePrompts()
    server.registerPagination()



    return server
}

/*
fun main(args: Array<String>) {

    val port = args.firstOrNull()?.toIntOrNull() ?: 3001
    val repo = EmployeeRepository()
    embeddedServer(CIO, host = "127.0.0.1", port = port) {
        mcpStreamableHttp {
            buildEmployeeMCPServer(repo)
        }
    }.start(wait = true)
}*/

internal object CompanyPrivacyPolicy {

    const val URI = "company://policies/privacy"

    const val NAME = "Company Privacy Policy"

    val CONTENT = """
        COMPANY PRIVACY POLICY

        Company Name: EllTech Solutions Pvt. Ltd.
        Effective Date: January 1, 2026
        Last Updated: December 10, 2026

        1. INTRODUCTION

        EllTech Solutions Pvt. Ltd. ("Company", "we", "our", or "us")
        is committed to protecting employee and customer privacy.

        This policy explains how we collect, use, store, and protect
        personal information.

        2. INFORMATION WE COLLECT

        We may collect:

        - Full name
        - Email address
        - Phone number
        - Employee ID
        - Department and job title
        - Employment history
        - Account and authentication information
        - Device and application usage information

        3. HOW WE USE INFORMATION

        Information is used for:

        - Employee record management.
        - Payroll and benefits administration.
        - Internal communication.
        - HR operations.
        - Service improvements.
        - Security monitoring.
        - Compliance with applicable laws.

        4. DATA SHARING

        We do not sell personal information.

        Information may be shared with authorized HR personnel,
        payroll providers, IT service providers, and legal authorities
        when required by applicable law.

        5. DATA SECURITY

        We use reasonable security measures, including:

        - Encrypted data transmission.
        - Role-based access control.
        - Secure authentication.
        - Regular security reviews.
        - Data backups.

        6. DATA RETENTION

        Personal information is retained only as long as necessary
        for business and legal purposes.

        7. EMPLOYEE RIGHTS

        Employees may request:

        - Access to their personal information.
        - Correction of inaccurate information.
        - Deletion of eligible personal information.
        - Information about data processing.
        - Assistance with privacy-related complaints.

        8. COOKIES

        Our applications may use cookies to maintain sessions,
        remember preferences, and improve user experience.

        9. POLICY UPDATES

        This policy may be updated periodically.
        Employees will be informed of significant changes.

        10. CONTACT

        Privacy Department
        EllTech Solutions Pvt. Ltd.
        Email: privacy@elltech.example

        NOTE:
        This is a fictional policy created for MCP development
        and demonstration purposes only.
    """.trimIndent()
}
internal fun Server.registerCompanyResources() {

    addResource(
        uri = CompanyPrivacyPolicy.URI,
        name = CompanyPrivacyPolicy.NAME,
        description = "Company privacy policy covering employee data collection, usage, storage, security and privacy rights.",
        mimeType = "text/plain"
    ) { request ->

        ReadResourceResult(
            contents = listOf(
                TextResourceContents(
                    uri = request.uri,
                    text = CompanyPrivacyPolicy.CONTENT,
                    mimeType = "text/plain"
                )
            )
        )
    }
}

internal fun Server.registerEmployeeTools(repo: EmployeeRepository){


    // Tool 1: get_all_employees - no input, basic listing
    addTool(
        name = "get_all_employees",
        description = "Retrieve the complete list of all employees in the company",
        inputSchema = ToolSchema()
    ) { _ ->

        val employees = repo.getEmployees()
        // LOGGING - Info: normal operation message
        sendLoggingMessage(
            LoggingMessageNotification(
                params = LoggingMessageNotificationParams(
                    level = LoggingLevel.Info,
                    logger = "tool.get_all_employees",
                    data = JsonPrimitive("Returning ${employees.size} employees")
                )
            )
        )
        CallToolResult(content = listOf(TextContent(text = employees.joinToString("\n"))))

    }

    // Tool 2: get_employee_by_id - required input + error handling
    addTool(
        name = "get_employee_by_id",
        description = "Retrieve a specific employee by their ID",
        inputSchema = ToolSchema(
            properties = buildJsonObject {
                putJsonObject("id") {
                    put("type", "integer");
                    put("description", "The numeric ID of the employee to retrieve")
                }
            },
            required = listOf("id")
        )
    ) { request ->
        val id = request.arguments?.get("id")?.jsonPrimitive?.intOrNull

        if (id == null) {
            // LOGGING - Warning:  caller passes bad input

            sendLoggingMessage(
                LoggingMessageNotification(
                    params = LoggingMessageNotificationParams(
                        level = LoggingLevel.Warning,
                        logger = "tool.get_employee_by_id",
                        data = JsonPrimitive("Missing or invalid parameter: id")
                    )
                )
            )
            return@addTool CallToolResult(
                content = listOf(TextContent(text = "Missing or invalid parameter: id"))
            )
        }

        val employee = repo.getEmployeeById(id)
        if (employee == null) {
            sendLoggingMessage(
                LoggingMessageNotification(
                    params = LoggingMessageNotificationParams(
                        level = LoggingLevel.Warning,
                        logger = "tool.get_employee_by_id",
                        data = JsonPrimitive("Employee not found with id $id")
                    )
                )
            )
            CallToolResult(
                content = listOf(TextContent(text = "Employee not found with id $id")),
                isError = true
            )
        } else {
            CallToolResult(content = listOf(TextContent(text = employee.toString())))
        }
    }

    // Tool 3: add_employee - write operation with full schema
    addTool(
        name = "add_employee",
        description = "Add a new employee to the company",
        inputSchema = ToolSchema(
            properties = buildJsonObject {
                putJsonObject("name") { put("type", "string") }
                putJsonObject("designation") { put("type", "string") }
                putJsonObject("department") { put("type", "string") }
                putJsonObject("salary") { put("type", "number") }
            },
            required = listOf("name", "designation", "department", "salary")
        )
    ) { request ->

        val args = request.arguments ?: buildJsonObject { }

        val added = repo.addEmployee(
            EmployeeDetails(
                id = 0,
                name = args["name"]?.jsonPrimitive?.content ?: "",
                designation = args["designation"]?.jsonPrimitive?.content ?: "",
                department = args["department"]?.jsonPrimitive?.content ?: "",
                salary = args["salary"]?.jsonPrimitive?.double ?: 0.0
            )
        )

        // LOGGING - Info
        sendLoggingMessage(
            LoggingMessageNotification(
                params = LoggingMessageNotificationParams(
                    level = LoggingLevel.Info,
                    logger = "tool.add_employee",
                    data = JsonPrimitive("Added employee: ${added.name} (id=${added.id})")
                )
            )
        )
        CallToolResult(content = listOf(TextContent(text = "Employee added successfully: $added")))

    }



}
internal fun Server.registerEmployeePrompts(){

    // Prompt 1: add_employee - arguments with complete on department & designation
    addPrompt(
        name = "add_employee",
        description = "Generate a prompt to add a new employee (department & designation support auto complete)",
        arguments = listOf(
            PromptArgument(name = "name", description = "Full name", required = true),
            PromptArgument(
                name = "designation",
                description = "Job designation - start typing for suggestions",
                required = true
            ),
            PromptArgument(
                name = "department",
                description = "Department name - start typing for suggestions",
                required = true
            ),
            PromptArgument(name = "salary", description = "Salary in USD", required = false)
        )
    ) { request ->
        val a = request.arguments ?: emptyMap()

        GetPromptResult(
            description = "Ask the LLM to add a new employee with supplied details",
            messages = listOf(
                PromptMessage(
                    role = Role.User,
                    content = TextContent(
                        "Add a new employee to the company with the following details: \n" +
                                "* Name: ${a["name"]}\n" +
                                "* Designation: ${a["designation"]}\n" +
                                "* Department: ${a["department"]}\n" +
                                "* Salary: ${a["salary"] ?: "Not specified"}"
                    )
                )
            )
        )

    }

    // Prompt 2: delete_employee_by_id - Delete a employee by ID, with argument validation and error handling
    addPrompt(
        name = "delete_employee_by_id",
        description = "Generate a prompt to delete an employee by their ID",
        arguments = listOf(
            PromptArgument(name = "id", description = "Employee ID", required = true)
        )
    ) { request ->
        val a = request.arguments ?: emptyMap()

        GetPromptResult(
            description = "Ask the LLM to delete an employee by their ID",
            messages = listOf(
                PromptMessage(
                    role = Role.User,
                    content = TextContent(
                        "Delete the employee with ID: ${a["id"]}"
                    )
                )
            )
        )

    }

    // Prompt 3: get_employee_details_by_id - Get a employee details by ID, with argument validation and error handling
    addPrompt(
        name = "get_employee_details_by_id",
        description = "Generate a prompt to get an employee details by their ID",
        arguments = listOf(
            PromptArgument(name = "id", description = "Employee ID", required = true)
        )
    ) { request ->
        val a = request.arguments ?: emptyMap()

        GetPromptResult(
            description = "Ask the LLM to get an employee details by their ID",
            messages = listOf(
                PromptMessage(
                    role = Role.User,
                    content = TextContent(
                        "Get the details of the employee with ID: ${a["id"]}"
                    )
                )
            )
        )

    }

    // Prompt 4: Get me all the employees from the company
    addPrompt(
        name = "get_employees",
        description = "Generate a prompt to get all employees from the company",
        arguments = listOf()
    ) { request ->
        val a = request.arguments ?: emptyMap()

        GetPromptResult(
            description = "Ask the LLM to get all employees from the company",
            messages = listOf(
                PromptMessage(
                    role = Role.User,
                    content = TextContent(
                        "Get all employees from the company"
                    )
                )
            )
        )

    }


}

// -- COMPLETION + PAGINATION --------------------------------------
// createSession is final in Server, so we hook into onConnect instead
// At the time onConnect fires, the new session is already in server.sessions.
internal fun Server.registerPagination(){
    val configuredSessions = mutableSetOf<String>()
    onConnect {
        sessions.values
            .filter { it.sessionId !in configuredSessions }
            .forEach { session ->
                configuredSessions.add(session.sessionId)

                // COMPLETION: auto-complete suggestions for prompt arguments
                session.setRequestHandler<CompleteRequest>(Method.Defined.CompletionComplete) { request, _ ->
                    val partial = request.argument.value
                    val suggestions: List<String> = when {
                        request.argument.name == "department" ->
                            DEPARTMENTS.filter { it.startsWith(partial, ignoreCase = true) }

                        request.argument.name == "designation" ->
                            DESIGNATIONS.filter { it.startsWith(partial, ignoreCase = true) }

                        request.ref is ResourceTemplateReference -> {
                            resources.keys
                                .mapNotNull { uri -> uri.removePrefix("employees://").toIntOrNull()?.toString() }
                                .filter { it.startsWith(partial) }
                        }

                        else -> emptyList()
                    }

                    CompleteResult(
                        completion = CompleteResult.Completion(values = suggestions, hasMore = false)
                    )

                }
                // PAGINATION: override default ToolList handler to honour cursor
                session.setRequestHandler<ListToolsRequest>(Method.Defined.ToolsList) { request, _ ->
                    val all: List<Tool> = tools.values.map { it.tool }
                    val (page, nextCursor) = all.page(request.cursor)
                    ListToolsResult(tools = page, nextCursor = nextCursor)
                }

            }


    }

}
