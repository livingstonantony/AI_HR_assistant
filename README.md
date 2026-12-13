# AI Employee - Kotlin Multiplatform & MCP AI Agent System

**AI Employee** is a full-stack Kotlin Multiplatform (KMP) project showcasing how to build an end-to-end, AI-powered Employee Management System. The project integrates an **MCP (Model Context Protocol) Server**, an **AI Agent using JetBrains Koog**, local LLM inference powered by **Ollama**, and a backend built with **Ktor Server**, all consumed by a unified **Compose Multiplatform** UI across Android, iOS, and Desktop (JVM).

---

## 📺 Video Walkthrough & Tutorial

Watch the complete project breakdown and step-by-step implementation guide on YouTube:

[![AI Employee Video Tutorial](https://img.youtube.com/vi/AsVeLuOoWEc/maxresdefault.jpg)](https://youtu.be/AsVeLuOoWEc?si=LjTGNAZCptPnbkpV)

▶️ **Watch on YouTube:** [AI Employee - Kotlin Multiplatform & MCP AI Agent Project Guide](https://youtu.be/AsVeLuOoWEc?si=LjTGNAZCptPnbkpV)

---

## 💡 What Will You Learn From This Project?

This project serves as a comprehensive, real-world reference for modern Kotlin development and AI agent integration. By exploring this repository, you will learn:

### 1. MCP Server Development using Kotlin MCP SDK
- How to implement a Model Context Protocol (MCP) server in Kotlin using `io.modelcontextprotocol:kotlin-sdk-server`.
- Exposing dynamic **Tools** (`get_all_employees`, `get_employee_by_id`, `add_employee`) for agent action execution.
- Serving **Resources** (`company://policies/privacy`) for contextual data retrieval.
- Defining **Prompts** (`add_employee`, `delete_employee_by_id`, `get_employee_details_by_id`, `get_employees`) with argument auto-completions.
- Streamable HTTP transport integration (`/mcp`) with Ktor server and cursor-based pagination.

### 2. Creating AI Agents with Koog
- Building autonomous AI Agents using JetBrains **Koog** framework (`ai.koog:koog-agents`).
- Dynamically registering tools from the MCP server using `McpToolRegistryProvider`.
- Combining MCP tools with custom local Kotlin tools (`ToolRegistry`).
- Injecting resource context dynamically into system prompts.
- Monitoring agent execution lifecycle using Koog `EventHandler`.

### 3. Ollama Integration for Local LLMs
- Connecting Koog AI Agents to locally hosted open-source LLMs (e.g., Llama 3.2) via `simpleOllamaAIExecutor("http://localhost:11434")`.
- Running complete AI workflows offline with zero external API dependencies or costs.

### 4. MCP Integration with Claude Desktop
- Connecting external MCP client applications (such as **Claude Desktop**) to your Kotlin MCP server over Streamable HTTP using `mcp-remote`.
- Enabling Claude Desktop to interact directly with your employee database using registered tools and prompts.

### 5. Kotlin Multiplatform (KMP)
- Sharing domain models (`:core`), network logic, and UI (`:app:shared`) across multiple platforms.
- Building single-codebase UI with **Compose Multiplatform** targeting Android, Desktop (JVM), and iOS.
- Handling platform-specific behaviors (`expect`/`actual`) for networking, local host resolution (`10.0.2.2` vs `localhost`), and prompt executors.

### 6. Backend Development using Ktor Server
- Creating asynchronous RESTful microservices with **Ktor Server** using CIO and Netty engines.
- Setting up CORS configurations, OpenAPI/Swagger documentation UI (`/swagger`), Content Negotiation (`kotlinx.serialization`), and embedding MCP server routes.

---

## 🔌 Connecting MCP Server with Claude Desktop

To connect your Kotlin MCP Server with **Claude Desktop** (or any MCP client), add the following configuration to your Claude Desktop configuration file (`claude_desktop_config.json`):

### Claude Desktop Configuration

On macOS: `~/Library/Application Support/Claude/claude_desktop_config.json`  
On Windows: `%APPDATA%\Claude\claude_desktop_config.json`

```json
  "mcpServers": {
    "employee_mcp_server": {
      "command": "npx",
      "args": [
        "-y",
        "mcp-remote",
        "http://localhost:8080/mcp"
      ]
    }
  }
```

> **Note:** Ensure your Ktor server is running (`./gradlew :server:run`) on port `8080` before starting Claude Desktop.

---

## 🏗️ System Architecture

```mermaid
    flowchart LR

  User((User))

  Claud[Claud]

  subgraph application["Application"]
    direction TB

    subgraph UI
      direction TB

      ui_list[List of employees]
      ui_details[Employee details by id]
      ui_add[Add Emplooyee]
      ui_delete[Delete Emplooyee]
    end

    Agent[Agent]
  end



subgraph Backend

subgraph REST API
api_employees["GET - /employees"]
api_employee_details["GET - /employee/{id}"]
api_employee_add["POST(Add) - /employee"]
api_employee_delete["DELETE - /employee/{id}"]

end

subgraph MCP

resource[privacy policy 
            company://policies/privacy]

subgraph tools
tool_employees[get_all_employees]
tool_employee_get[get_employee_by_id]
tool_employee_add[add_employee]
end

prompts["`**Prompts**</br>
            get_employees
            get_employee_details_by_id
            add_employee
            delete_employee_by_id`"
]

end

end

User --> UI

Agent <--> |http://localhost:8080/mcp| MCP

User --> Claud


ui_list <--> |JSON| api_employees
ui_details <--> |JSON| api_employee_details
ui_add <--> |JSON| api_employee_add
ui_delete <--> |JSON| api_employee_delete

Agent <--> |Text| tool_employees
Agent <--> |Text| tool_employee_get
Agent <--> |Text| tool_employee_add

tool_employees <--> |JSON| api_employees
tool_employee_get <--> |JSON| api_employee_details
tool_employee_add <--> |JSON| api_employee_add

Claud --> MCP


linkStyle 3 stroke:#008000
linkStyle 4 stroke:#008000
linkStyle 5 stroke:#008000
linkStyle 6 stroke:#008000

linkStyle 7 stroke:#0000FF
linkStyle 8 stroke:#0000FF
linkStyle 9 stroke:#0000FF
linkStyle 10 stroke:#0000FF
linkStyle 11 stroke:#0000FF
linkStyle 12 stroke:#0000FF

linkStyle 2 stroke:#FF0000
linkStyle 13 stroke:#FF0000

```

---

## 📁 Project Structure

```
AI_Employee/
├── core/                        # Shared models & utilities across server & client
│   └── src/commonMain/kotlin/   # Employee models (Employee, EmployeeDetails)
├── server/                      # Ktor Server Backend
│   └── src/main/kotlin/
│       ├── Application.kt       # Server entry point, CORS, Swagger & MCP route
│       ├── mcp/                 # Kotlin MCP SDK Server implementation
│       ├── repository/          # Employee data repository
│       └── routes/              # Ktor REST API routes (/employees, /employee/{id})
└── app/
    ├── shared/                  # Shared Compose Multiplatform UI & Agent logic
    │   └── src/commonMain/
    │       ├── agent/           # Koog AI Agent provider & MCP Service client
    │       └── ui/              # Compose UI screens (Employees, Details, Chat, MCP Explore)
    ├── androidApp/              # Android application entry point
    ├── desktopApp/              # Desktop (JVM) application entry point
    └── iosApp/                  # iOS SwiftUI wrapper & entry point
```

---

## 🚀 Getting Started

### Prerequisites

1. **JDK 17 or higher** installed.
2. **Ollama** installed on your machine.
   - Download from [ollama.com](https://ollama.com/)
   - Pull the Llama 3.2 model:
     ```bash
     ollama pull llama3.2
     ```
   - Ensure Ollama is running locally on port `11434`.
3. **Node.js & npx** (optional, required only for Claude Desktop `mcp-remote` integration).

---

### Running the Applications

#### 1. Start the Ktor Server & MCP Server
```bash
./gradlew :server:run
```
- **REST API:** `http://localhost:8080`
- **Swagger UI:** `http://localhost:8080/swagger`
- **MCP Endpoint:** `http://localhost:8080/mcp`

#### 2. Run the Desktop App
```bash
# Standard run
./gradlew :app:desktopApp:run

# Hot reload mode
./gradlew :app:desktopApp:hotRun --auto
```

#### 3. Run the Android App
```bash
./gradlew :app:androidApp:assembleDebug
```
Or run directly from Android Studio onto your connected device or emulator.

#### 4. Run the iOS App
Open the `app/iosApp` directory in Xcode and run the project targeting an iOS Simulator or device.

---

## 🧪 Running Tests

You can run automated unit and integration tests for each target module using Gradle:

- **Android tests:** `./gradlew :app:shared:testAndroidHostTest`
- **Desktop tests:** `./gradlew :app:shared:jvmTest`
- **Server tests:** `./gradlew :server:test`
- **iOS tests:** `./gradlew :app:shared:iosSimulatorArm64Test`

---

## 📚 Technologies & Frameworks Used

| Technology | Role |
| :--- | :--- |
| **Kotlin Multiplatform (KMP)** | Cross-platform code sharing |
| **Compose Multiplatform** | Declarative UI for Android, iOS & Desktop |
| **Kotlin MCP SDK** | Model Context Protocol server & client implementation |
| **Koog AI Agents** | Framework for creating AI Agents in Kotlin |
| **Ollama & Llama 3.2** | Local LLM execution |
| **Ktor Server** | Asynchronous HTTP server engine & REST API |
| **Ktor Client** | HTTP client for mobile & desktop |
| **Swagger / OpenAPI** | API documentation & testing |
| **Kotlinx Serialization** | JSON serialization & MCP data transfer |

---

## 📖 Learn More

- 📺 [Project Video Walkthrough on YouTube](https://youtu.be/AsVeLuOoWEc?si=LjTGNAZCptPnbkpV)
- [Model Context Protocol (MCP) Specification](https://modelcontextprotocol.io/)
- [JetBrains Koog Framework](https://github.com/JetBrains/koog)
- [Kotlin Multiplatform Documentation](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)
- [Ktor Framework Documentation](https://ktor.io/docs/welcome.html)
- [Ollama Documentation](https://ollama.ai/)
