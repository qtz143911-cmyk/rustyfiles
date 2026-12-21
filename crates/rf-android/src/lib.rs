//! Android JNI bridge for `rf-core`.
//!
//! Exposes a minimal JSON-based API to Kotlin (`com.rustyfiles.core.RustyCore`).

use jni::objects::{JClass, JString};
use jni::sys::jstring;
use jni::JNIEnv;
use serde::Serialize;
use std::fs;
use std::time::UNIX_EPOCH;

#[derive(Serialize)]
struct AndroidEntry {
    name: String,
    is_dir: bool,
    size: u64,
    modified_ms: u64,
}

fn json_error(msg: &str) -> String {
    serde_json::json!({ "error": msg }).to_string()
}

fn to_jstring(env: &JNIEnv, value: String) -> jstring {
    env.new_string(value)
        .map(|s| s.into_raw())
        .unwrap_or(std::ptr::null_mut())
}

/// Returns the bridge version string.
#[unsafe(no_mangle)]
pub extern "system" fn Java_com_rustyfiles_core_RustyCore_version<'a>(
    env: JNIEnv<'a>,
    _class: JClass<'a>,
) -> jstring {
    to_jstring(&env, format!("rf-android 0.1.0 (rf-core {})", env!("CARGO_PKG_VERSION")))
}

/// Lists a directory on Android storage and returns a JSON array of entries.
#[unsafe(no_mangle)]
pub extern "system" fn Java_com_rustyfiles_core_RustyCore_listDir<'a>(
    mut env: JNIEnv<'a>,
    _class: JClass<'a>,
    path: JString<'a>,
) -> jstring {
    let dir_path: String = match env.get_string(&path) {
        Ok(s) => s.into(),
        Err(_) => return to_jstring(&env, json_error("invalid path argument")),
    };

    let read_dir = match fs::read_dir(&dir_path) {
        Ok(rd) => rd,
        Err(e) => return to_jstring(&env, json_error(&e.to_string())),
    };

    let mut entries = Vec::new();
    for item in read_dir.flatten() {
        let name = item.file_name().to_string_lossy().into_owned();
        let meta = match item.metadata() {
            Ok(m) => m,
            Err(_) => continue,
        };
        let modified_ms = meta
            .modified()
            .ok()
            .and_then(|t| t.duration_since(UNIX_EPOCH).ok())
            .map(|d| d.as_millis() as u64)
            .unwrap_or(0);

        entries.push(AndroidEntry {
            name,
            is_dir: meta.is_dir(),
            size: if meta.is_dir() { 0 } else { meta.len() },
            modified_ms,
        });
    }

    // Folders first, then case-insensitive name order.
    entries.sort_by(|a, b| {
        b.is_dir
            .cmp(&a.is_dir)
            .then_with(|| a.name.to_lowercase().cmp(&b.name.to_lowercase()))
    });

    let out = serde_json::to_string(&entries).unwrap_or_else(|e| json_error(&e.to_string()));
    to_jstring(&env, out)
}
