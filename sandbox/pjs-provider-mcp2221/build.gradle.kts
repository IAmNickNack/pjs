plugins {
    `java-test-fixtures`
    id("buildlogic.java-core")
    id("buildlogic.test.test-java")
    id("buildlogic.java-library")
    id("buildlogic.logging")
}

dependencies {
    api(project(":pjs-core"))
    api(libs.slf4j.api)

    implementation(libs.hid4java)
    testImplementation(project(":sandbox:pjs-hardware-mcp23x"))
    testImplementation(project(":sandbox:pjs-hardware-sh1106"))
    testFixturesApi(project(":sandbox:pjs-device-factory-validation"))
}
