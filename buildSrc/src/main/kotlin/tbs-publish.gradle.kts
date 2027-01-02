plugins {
    id("tbs-base")
    id("tbs-dokka")
    id("maven-publish")
}

publishing {
    publications {
        afterEvaluate {
            register<MavenPublication>("mavenJava") {
                groupId = project.group.toString()
                version = project.version.toString()
                artifactId = project.base.archivesName.get()
                pom.packaging = "jar"

                if (tasks.findByName("remapJar") != null) {
                    artifact(tasks.findByName("remapJar"))
                } else {
                    artifact(tasks.jar)
                }

                artifact(
                    tasks.findByName("remapSourcesJar")
                        ?: tasks.findByName("sourcesJar")
                        ?: tasks.kotlinSourcesJar.get()
                )

                artifact(tasks.named<AbstractArchiveTask>("dokkaHtmlJar"))
                artifact(tasks.named<AbstractArchiveTask>("dokkaJavadocJar"))
                configurations.findByName("modApi")?.let { modApi ->
                    val shared = modApi.dependencies + configurations.getByName("api").dependencies
                    pom.withXml {
                        val list = asNode().appendNode("dependencies")
                        shared.filter { it !is ProjectDependency && it.version != null }.forEach {
                            list.appendNode("dependency").apply {
                                appendNode("groupId", it.group)
                                appendNode("artifactId", it.name)
                                appendNode("version", it.version)
                                appendNode("scope", "compile")
                            }
                        }
                    }
                }
            }
        }
    }

    repositories {
        mavenLocal()

        maven {
            name = "TheBrokenScript"
            url = if (build.publishToPublic) uri("https://maven.thebrokenscript.net/releases/")
            else uri("https://maven.thebrokenscript.net/snapshots/")

            val user = System.getenv("MAVEN_USER")
            val token = System.getenv("MAVEN_TOKEN")

            if (user != null && token != null) {
                credentials {
                    username = user
                    password = token
                }
            }
        }
    }
}