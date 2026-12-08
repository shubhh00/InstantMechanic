package com.app.domain.repository

/** The server couldn't be reached, as opposed to answering with an error. */
class NetworkUnavailableException(cause: Throwable) : Exception(cause)
