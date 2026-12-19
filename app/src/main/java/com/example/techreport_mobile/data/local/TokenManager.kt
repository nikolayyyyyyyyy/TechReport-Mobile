package com.example.techreport_mobile.data.local

class TokenManager{
    private var token: String? = null

    fun getToken(): String?{
        return token
    }

    fun setToken(value: String?){
        if(value == null){
            return
        }
        token = value
    }

    fun clearToken(){
        token = null
    }
}