package com.example.techreport_mobile.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.techreport_mobile.R
import com.example.techreport_mobile.data.model.AppError

@Composable
fun AppError.asString(): String = when (this) {
    AppError.NoConnection -> stringResource(R.string.error_no_connection)
    AppError.Unexpected -> stringResource(R.string.error_unexpected)
    is AppError.Server -> message
}