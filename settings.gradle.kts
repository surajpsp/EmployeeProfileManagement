rootProject.name = "EmployeeProfileManagement"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

include(":androidApp")
include(":shared")
include(":core:core_utils")
include(":core:core_resource")
include(":core:core_theme")
include(":core:core_ui")
include(":core:core_koin")
include(":core:core_navigation")
include(":core:core_database")
include(":core:core_camera")
include(":feature:employeeform")
include(":feature:employeelist")
include(":feature:employeedetail")
include(":feature:topearners")
include(":feature:deptsummary")
include(":feature:recentlyviewed")