package com.f19.common.navigation

import androidx.navigation.NavController

interface NavControllerProvider {
    fun getNavController(): NavController?
}

object NavControllerHolder : NavControllerProvider {
    private var navController: NavController? = null

    fun setNavController(controller: NavController) {
        navController = controller
    }

    override fun getNavController(): NavController? {
        return navController
    }
}