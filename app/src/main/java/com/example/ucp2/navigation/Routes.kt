package com.example.ucp2.navigation

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HEWAN_LIST = "hewan_list"
    const val HEWAN_ADD = "hewan_form"
    const val HEWAN_EDIT = "hewan_form/{id}"

    fun hewanEdit(id: Int) = "hewan_form/$id"
}