package id.my.kylix.watchnow.util

data class Success<T>(val data: T?)
data class Error(val message: String)