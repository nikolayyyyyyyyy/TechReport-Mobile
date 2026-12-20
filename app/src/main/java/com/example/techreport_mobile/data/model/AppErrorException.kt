package com.example.techreport_mobile.data.model

class AppErrorException(
    val error: AppError
): Exception()