package com.anisync.android.domain

/**
 * Root categories used when loading a user's activity history.
 * ALL requests every activity; the other values narrow the activity query.
 */
enum class ActivityRoot {
    ALL,
    TEXT,
    RECEIVED,
    SENT
}
