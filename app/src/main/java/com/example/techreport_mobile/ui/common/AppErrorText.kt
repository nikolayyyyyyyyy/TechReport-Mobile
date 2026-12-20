package com.example.techreport_mobile.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.techreport_mobile.R
import com.example.techreport_mobile.data.model.AppError
import com.example.techreport_mobile.data.model.AppErrorException

@Composable
fun AppError.asString(): String = when (this) {
    AppError.NoConnection -> stringResource(R.string.error_no_connection)
    AppError.Unexpected -> stringResource(R.string.error_unexpected)
    is AppError.Server -> message
}

fun Throwable.toAppError(): AppError =
    (this as? AppErrorException)?.error ?: AppError.Unexpected