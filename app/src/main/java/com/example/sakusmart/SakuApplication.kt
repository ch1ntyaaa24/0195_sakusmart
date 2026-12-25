package com.example.sakusmart

import android.app.Application
import com.example.sakusmart.data.ApiClient
import com.example.sakusmart.data.Repository
import com.example.sakusmart.data.SessionManager

class SakuApplication : Application() {
    lateinit var repository: Repository

    override fun onCreate() {
        super.onCreate()
        val session = SessionManager(this)
        repository = Repository(ApiClient.create(session), session)
    }
}