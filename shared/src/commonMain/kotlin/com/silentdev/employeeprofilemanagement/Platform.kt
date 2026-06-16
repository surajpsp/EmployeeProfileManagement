package com.silentdev.employeeprofilemanagement

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform