plugins {
    `java-library`
}

dependencies {
    implementation(project(":spi:app-pi-data-plane"))
    implementation(libs.edc.spi.core)
    implementation(libs.edc.http.spi)
    implementation(libs.edc.dataplane.spi)
    implementation(libs.edc.dataplane.http)
    implementation(libs.edc.http.lib)

    implementation(libs.okhttp)
    implementation(libs.json)


    testImplementation(libs.junit.jupiter)
    testImplementation(libs.edc.monitor.jdk.logger)
}

tasks.test {
    useJUnitPlatform()
}
