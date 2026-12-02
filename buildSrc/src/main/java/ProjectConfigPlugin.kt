import org.gradle.api.Plugin
import org.gradle.api.Project
import java.io.File
import java.io.FileInputStream
import java.util.Properties

open class ProjectConfig {
    val packageName = "com.kmtech.spacetidy"
    val applicationId = "com.kmtech.spacetidy"
    val minSdk = 26

    val compileSdk = 36
    val compileSdkPreview: String? = null
    val targetSdk = 36
    val targetSdkPreview: String? = null

    lateinit var version: Version

    override fun toString(): String {
        return "ProjectConfig(" +
            "$packageName, applicationId=$applicationId, " +
            "min=$minSdk, compile=$compileSdk, target=$targetSdk, version=$version)"
    }

    fun init(project: Project) {
        val versionProperties = Properties().apply {
            val propsPath = File(project.rootDir, "version.properties")
            println("Version: From $propsPath:")
            load(FileInputStream(propsPath))
            println("$this")
        }
        version = Version(
            major = versionProperties.getProperty("project.versioning.major").toInt(),
            minor = versionProperties.getProperty("project.versioning.minor").toInt(),
            patch = versionProperties.getProperty("project.versioning.patch").toInt(),
            build = versionProperties.getProperty("project.versioning.build").toInt(),
            type = versionProperties.getProperty("project.versioning.type"),
            code = versionProperties.getProperty("project.versioning.code").toLong(),
        )
    }

    data class Version(
        val major: Int,
        val minor: Int,
        val patch: Int,
        val build: Int,
        val type: String,
        val code: Long,
    ) {
        val name: String
            get() = "${major}.${minor}.${patch}-$type${build}"

    }
}

class ProjectConfigPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        val extension = project.extensions.create("projectConfig", ProjectConfig::class.java)
        extension.init(project)
        project.afterEvaluate { println("ProjectConfigPlugin loaded: $extension") }
    }
}
