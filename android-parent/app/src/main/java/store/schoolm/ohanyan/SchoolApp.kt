package store.schoolm.ohanyan

import android.app.Application
import store.schoolm.ohanyan.data.ChildStore
import store.schoolm.ohanyan.data.Repository
import store.schoolm.ohanyan.data.ResponseCache
import store.schoolm.ohanyan.data.net.RetrofitProvider
import store.schoolm.ohanyan.data.settings.SettingsStore

/** Minimal service locator. */
class SchoolApp : Application() {
    lateinit var repository: Repository
        private set
    lateinit var settings: SettingsStore
        private set

    override fun onCreate() {
        super.onCreate()
        repository = Repository(RetrofitProvider.create(), ChildStore(this), ResponseCache(this))
        settings = SettingsStore(this)
    }
}
