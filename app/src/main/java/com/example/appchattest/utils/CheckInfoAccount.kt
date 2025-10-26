package com.example.appchattest.utils

class CheckInfoAccount {

    fun infoLogin(e: String, p: String): Boolean {
        if (e == "" || p == "") {
            return false
        }
        return true
    }
}