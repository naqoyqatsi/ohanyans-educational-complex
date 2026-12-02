package io.github.naqoyqatsi.ohanyan.parent

import android.app.Application
import io.github.naqoyqatsi.ohanyan.parent.data.ChildStore
import io.github.naqoyqatsi.ohanyan.parent.data.NotificationReads
import io.github.naqoyqatsi.ohanyan.parent.data.Repository
import io.github.naqoyqatsi.ohanyan.parent.data.ResponseCache
import io.github.naqoyqatsi.ohanyan.parent.data.net.RetrofitProvider
import io.github.naqoyqatsi.ohanyan.parent.data.settings.SettingsStore

/** Minimal service locator. */
class SchoolApp : Application() {
    lateinit var repository: Repository
        private set
    lateinit var settings: SettingsStore
        private set
    lateinit var notificationReads: NotificationReads
        private set

    override fun onCreate() {
        super.onCreate()
        repository = Repository(RetrofitProvider.create(), ChildStore(this), ResponseCache(this))
        settings = SettingsStore(this)
        notificationReads = NotificationReads(this)
    }
}
