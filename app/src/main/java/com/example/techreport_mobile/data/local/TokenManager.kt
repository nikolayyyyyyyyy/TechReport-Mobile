package com.example.techreport_mobile.data.local

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenManager @Inject constructor(){
    @Volatile
    private var token: String? = null

    fun getToken(): String?{
        return token
    }

    fun setToken(value: String){
        token = value
    }

    fun clearToken(){
        token = null
    }
}