plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.ktor)
    alias(libs.plugins.kotlinxSerialization)

}

group = "dev.livin.ai_employee"
version = "1.0.0"
application {
    mainClass = "dev.livin.ai_employee.ApplicationKt"
}

dependencies {
    api(project(":core"))
    implementation(libs.logback)
    implementation(libs.ktor.serverCore)
    implementation(libs.ktor.serverNetty)
    implementation(libs.ktor.serverCio)
    implementation(libs.ktor.serverCors)
    implementation(libs.ktor.serverSwagger)
    implementation(libs.ktor.contentNegotiation)
    implementation(libs.ktor.serialization)
    implementation(libs.kotlin.mcp.sdk)
    implementation("io.ktor:ktor-server-cors:3.5.1")
    testImplementation(libs.ktor.serverTestHost)
    testImplementation(libs.kotlin.testJunit)

}