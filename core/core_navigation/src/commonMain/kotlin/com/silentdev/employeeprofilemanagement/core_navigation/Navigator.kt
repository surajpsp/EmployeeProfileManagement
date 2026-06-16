package com.silentdev.employeeprofilemanagement.core_navigation

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

sealed interface NavCommand {
    data class To(
        val route: String,
        val popUpToRoute: String? = null,
        val inclusive: Boolean = false,
        val launchSingleTop: Boolean = true,
    ) : NavCommand

    data object Back : NavCommand
}

/**
 * Lets ViewModels request navigation without holding a NavController reference,
 * keeping presentation logic platform-agnostic and testable.
 */
interface Navigator {
    val commands: Flow<NavCommand>
    fun navigate(route: String, popUpToRoute: String? = null, inclusive: Boolean = false)
    fun navigateBack()
}

class DefaultNavigator : Navigator {
    private val channel = Channel<NavCommand>(Channel.BUFFERED)
    override val commands: Flow<NavCommand> = channel.receiveAsFlow()

    override fun navigate(route: String, popUpToRoute: String?, inclusive: Boolean) {
        channel.trySend(NavCommand.To(route, popUpToRoute, inclusive))
    }

    override fun navigateBack() {
        channel.trySend(NavCommand.Back)
    }
}
