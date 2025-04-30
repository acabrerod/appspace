plugins {
    `java-library`
}

dependencies {
    implementation(project(":spi:app-pi-data-plane"))
    implementation("org.eclipse.edc:core-spi:0.3.0")
    implementation("org.eclipse.edc:http-spi:0.11.1")
    implementation("org.eclipse.edc:data-plane-spi:0.11.1")
    implementation("org.eclipse.edc:data-plane-http:0.11.1")
    implementation("org.eclipse.edc:http-lib:0.11.1")

    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.json:json:20210307")


    testImplementation("org.junit.jupiter:junit-jupiter:5.12.2")
    testImplementation("org.eclipse.edc:monitor-jdk-logger:0.11.1")
}

tasks.test {
    useJUnitPlatform()
}
