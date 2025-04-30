plugins {
    `java-library`
}

dependencies {
    api(libs.edc.spi.core)
    api(libs.edc.data.plane.spi)
    api(libs.edc.data.plane.http)
    implementation(project(":spi:app-pi-data-plane")) 
    api(libs.edc.http.spi)
    api(libs.edc.http.lib)
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.json:json:20210307")


    testImplementation("org.junit.jupiter:junit-jupiter:5.12.2")
    testImplementation(libs.edc.monitor.jdk.logger)   
}

tasks.test {
    useJUnitPlatform()
}