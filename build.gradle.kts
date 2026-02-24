group = "br.com.sankhya.bh.conciliadora"
version = "2.1.${System.getenv("CI_PIPELINE_ID")}-${System.getenv("CI_COMMIT_REF_NAME")}"
description = "conciliadora"
val userHome = System.getProperty("user.home")
val lughVersion = "6.6.8"
val skwVersion = "4.10b62"

plugins {
    kotlin("jvm") version "1.4.21"
    kotlin("kapt") version "1.4.21"
    id("com.palantir.docker-compose") version "0.25.0"
    id("com.bmuschko.docker-remote-api") version "6.4.0"
}

apply<br.com.lughconsultoria.SankhyaPlugin>()


configure<br.com.lughconsultoria.SankhyaPluginExtension> {
    /* outputDir.set(file("dist/"))*/
    sankhyaWUrl.set("http://localhost:8080/")
    sankhyaWUrlProducao.set("http://localhost:8080/")
    usuario.set("SUP")
    usuarioProducao.set("SUP")
    senha.set("tecsis")
    senhaProducao.set("tecsis")
    plataformaMinima.set("3.10")
    parceiroId.set(System.getenv("PARCEIRO_ID"))
    parceiroNome.set(System.getenv("PARCEIRO_SANKHYA"))
    moduloPadrao.set("")
    branch.set(System.getenv("CI_COMMIT_REF_NAME"))
    chave.set(System.getenv("CHAVE_SANKHYA"))
    modelDD.set("Lugh")
}

buildscript{

    repositories{
        mavenCentral()
        maven {
            url = uri("http://sankhyatec.mgcloud.net.br/api/v4/projects/173/packages/maven")
            name = "GitLab"
            metadataSources {
                artifact()
                mavenPom()
            }
            credentials(HttpHeaderCredentials::class.java) {
                name = "Private-Token"
                value = "YzDkSQZrWVnXYzG1RMQN"
            }
            authentication {
                create<HttpHeaderAuthentication>("header")
            }
        }
    }

    dependencies {
        classpath("br.com.lughconsultoria:sankhyaw-gradle:4.0.42")
        classpath("com.fasterxml.jackson.core", "jackson-databind", "2.11.3")
        classpath("org.apache.directory.studio", "org.apache.commons.io", "2.1")
        //classpath(":sankhyaw-gradle-2.0.27-all")
    }
}
repositories {
    mavenCentral()
    maven {
        url = uri("https://plugins.gradle.org/m2/")
    }
    maven {
        url = uri("http://sankhyatec.mgcloud.net.br/api/v4/projects/173/packages/maven")
        name = "GitLab"
        metadataSources {
            artifact()
            mavenPom()
        }
        credentials(HttpHeaderCredentials::class.java) {
            name = "Private-Token"
            value = "YzDkSQZrWVnXYzG1RMQN"
        }
        authentication {
            create<HttpHeaderAuthentication>("header")
        }
    }

}

configurations.implementation.get().isCanBeResolved = true
dependencies {
    "implementationExt"("br.com.lughconsultoria", "lugh-lib", lughVersion)
    implementation("br.com.lughconsultoria", "lugh-lib", lughVersion)
    implementation("br.com.lughconsultoria", "lugh-lib-annotation", lughVersion)
    kapt("br.com.lughconsultoria", "lugh-lib-processor", lughVersion)
    implementation("br.com.sankhya", "mge-modelcore", skwVersion)
    implementation("br.com.sankhya", "jape", skwVersion)
    implementation("br.com.sankhya", "sanutil", skwVersion)
    implementation("br.com.sankhya", "mge-param", skwVersion)
    implementation("br.com.sankhya", "sanws", skwVersion)
    implementation("br.com.sankhya", "cuckoo", skwVersion)
    implementation("com.google.code.gson", "gson", "2.1")
    implementation("org.wildfly:wildfly-spec-api:16.0.0.Final")

}

configure<JavaPluginConvention> {
    sourceCompatibility = JavaVersion.VERSION_1_8
}

tasks {
    kapt{
        useBuildCache = false
    }
    test {
        useJUnitPlatform()
        reports {
            junitXml.isEnabled = true
            html.isEnabled = false
        }
    }
}
tasks.withType(com.palantir.gradle.docker.DockerComposeUp::class.java) {
    dependsOn("configureExtension")
}

dockerCompose {
    this.setDockerComposeFile("docker-compose.yml")
}
tasks.register("atualizarDicionario", com.bmuschko.gradle.docker.tasks.container.DockerExecContainer::class.java) {
    dependsOn("copyMetadados", "convertMetadados", "convertScripts")
    group = "sankhyaw"
    this.containerId.set("${System.getProperty("COMPOSE_PROJECT_NAME")}_wildfly_1")
    this.commands.add(arrayOf("installExtension"))
}
