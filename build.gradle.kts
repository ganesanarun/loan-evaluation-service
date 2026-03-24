plugins {
    java
    id("org.springframework.boot") version "4.0.4"
    id("io.spring.dependency-management") version "1.1.7"
    id("com.adarshr.test-logger") version "4.0.0"
    id("io.spring.javaformat") version "0.0.47"
    id("checkstyle")
    id("org.openapi.generator") version "7.0.1"
}

group = "com.rbih"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

checkstyle {
    toolVersion = "10.21.4"
    configDirectory = file("config/checkstyle")
}

tasks.withType<Checkstyle> {
    configProperties = mapOf(
        "checkstyle.suppressions.file" to file("config/checkstyle/suppressions.xml").absolutePath
    )
    exclude { it.file.absolutePath.contains(layout.buildDirectory.get().asFile.absolutePath) }
}

tasks.withType<io.spring.javaformat.gradle.tasks.CheckFormat> {
    exclude { it.file.absolutePath.contains(layout.buildDirectory.get().asFile.absolutePath) }
    dependsOn("openApiGenerate")
}

tasks.withType<io.spring.javaformat.gradle.tasks.Format> {
    exclude { it.file.absolutePath.contains(layout.buildDirectory.get().asFile.absolutePath) }
    dependsOn("openApiGenerate")
}

dependencies {
    implementation("org.springframework.boot:spring-boot-h2console")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
//    implementation("org.springframework.boot:spring-boot-starter-flyway")
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.0.2")
    implementation("org.openapitools:jackson-databind-nullable:0.2.6")
    runtimeOnly("com.h2database:h2")
    testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
//    testImplementation("org.springframework.boot:spring-boot-starter-flyway-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("net.javacrumbs.json-unit:json-unit-assertj:5.1.1")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")
}

tasks.withType<Test> {
    useJUnitPlatform()
}

openApiGenerate {
    generatorName = "spring"
    inputSpec = "$projectDir/src/main/resources/openapi/command/api.yaml"
    outputDir = layout.buildDirectory.dir("generated").get().asFile.absolutePath
    templateDir.set("$projectDir/src/main/resources/openapi/templates")
    apiPackage = "com.rbih.loan_evaluation_service.command.api"
    modelPackage = "com.rbih.loan_evaluation_service.command.model"
    configOptions.set(mapOf(
        "interfaceOnly" to "true",
        "useTags" to "true",
        "useSpringBoot3" to "true",
        "useBeanValidation" to "true"
    ))
}

sourceSets {
    main {
        java {
            srcDir(layout.buildDirectory.dir("generated/src/main/java"))
        }
    }
}

tasks.named("compileJava") {
    dependsOn("openApiGenerate")
}
