package com.rustyfiles.core

object RustyCore {
    init {
        System.loadLibrary("rf_android")
    }

    external fun version(): String

    /**
     * Lists [path] and returns a JSON array of { name, is_dir, size, modified_ms }
     * or { "error": "..." }.
     */
    external fun listDir(path: String): String
}
