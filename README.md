This is a Kotlin Multiplatform project targeting Android, iOS, Desktop (JVM), Server.

* [/app/iosApp](./app/iosApp/iosApp) contains an iOS application. Even if you’re sharing your UI with Compose Multiplatform,
  you need this entry point for your iOS app. This is also where you should add SwiftUI code for your project.

* [/app/shared](./app/shared/src) is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
  - [commonMain](./app/shared/src/commonMain/kotlin) is for code that’s common for all targets.
  - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
    For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
    the [iosMain](./app/shared/src/iosMain/kotlin) folder would be the right place for such calls.
    Similarly, if you want to edit the Desktop (JVM) specific part, the [jvmMain](./app/shared/src/jvmMain/kotlin)
    folder is the appropriate location.

* [/core](./core/src) is for the code that will be shared between all targets in the project.
  The most important subfolder is [commonMain](./core/src/commonMain/kotlin). If preferred, you
  can add code to the platform-specific folders here too.

* [/server](./server/src/main/kotlin) is for the Ktor server application.

### Running the apps

Use the run configurations provided by the run widget in your IDE's toolbar. You can also use these commands and options:

- Android app: `./gradlew :app:androidApp:assembleDebug`
- Desktop app:
  - Hot reload: `./gradlew :app:desktopApp:hotRun --auto`
  - Standard run: `./gradlew :app:desktopApp:run`
- Server: `./gradlew :server:run`
- iOS app: open the [/app/iosApp](./app/iosApp) directory in Xcode and run it from there.

### Running tests

Use the run button in your IDE's editor gutter, or run tests using Gradle tasks:

- Android tests: `./gradlew :app:shared:testAndroidHostTest`
- Desktop tests: `./gradlew :app:shared:jvmTest`
- Server tests: `./gradlew :server:test`
- iOS tests: `./gradlew :app:shared:iosSimulatorArm64Test`

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)…



http://localhost:11434

```mermaid
flowchart LR

  User((User))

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



  subgraph backend

    subgraph REST API
        api_employees["GET - /employees"]
        api_employee_details["GET - /employee/{id}"]
        api_employee_add["POST(Add) - /employee"]
        api_employee_delete["DELETE - /employee/{id}"]
        
    end

    subgraph MCP

        prompts["`**Prompts**</br>
         get_employees
         get_employee_details_by_id
         add_employee
         delete_employee_by_id`"
         ]

       

        subgraph tools
            tool_employees[get_all_employees]
            tool_employee_get[get_employee_by_id]
            tool_employee_add[add_employee]
        end

    

        resource[privacy policy 
        company://policies/privacy]
        
    end    

  end

  User --> UI
  User --> Agent
  Agent <--> |http://localhost:8080/mcp| MCP



  ui_list <--> |JSON| api_employees
  ui_details <--> |JSON| api_employee_details
  ui_add <--> |JSON| api_employee_add
  ui_delete <--> |JSON| api_employee_delete

  Agent <--> |Text| tool_employees
  Agent <--> |Text| tool_employee_get
  Agent <--> |Text| tool_employee_add

  tool_employees <--> api_employees
  tool_employee_get <--> api_employee_details
  tool_employee_add <--> api_employee_add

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
  


```