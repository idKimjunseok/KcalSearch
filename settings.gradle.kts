pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven(url = "https://jitpack.io")
        maven(url = "https://plugins.gradle.org/m2/")

        flatDir {
            dirs = setOf(file(path = "logger/libs"))
        }
    }
}

rootProject.name = "KcalSearch"
includeProject(childName = "app")
includeProject(childName = "common-error")
includeProject(childName = "gson")
includeProject(childName = "retrofit")
includeProject(childName = "api-call-adapter")

includeProject(childName = "camera")
includeProject(childName = "kcalSearch-database")
includeProject(childName = "kcalSearch-data")
includeProject(childName = "kcalSearch-domain")
includeProject(childName = "kcalSearch-resources")
includeProject(childName = "kcalSearch-ui")

fun includeProjects(
    parentName: String,
    childNames: Set<String>,
) = childNames.forEach { childName -> includeProject(parentName, childName) }

fun includeProject(
    parentName: String = "",
    childName: String,
) {
    val projectPath = projectPath(parentName, childName)
    include(projectPath)
    project(projectPath).projectDir = projectDir(parentName, childName)
}

fun projectPath(
    parentName: String,
    childName: String,
): String = if (parentName.isBlank()) ":$childName" else ":$parentName:$childName"

fun projectDir(
    parentName: String,
    childName: String,
): File {
    val path = projectDirPath(parentName, childName)
    return file(path)
}

fun projectDirPath(
    parentName: String,
    childName: String,
): String =
    if (parentName.isBlank()) {
        childName
    } else {
        "module/${parentName.replace(oldValue = ":", newValue = "/")}/$childName"
    }
