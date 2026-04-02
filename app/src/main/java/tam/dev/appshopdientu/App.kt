package tam.dev.appshopdientu

import android.app.Application
import tam.dev.appshopdientu.api.RetrofitClient
import tam.dev.appshopdientu.utils.PicassoClient

class App : Application() {
    override fun onCreate() {
        super.onCreate()

        // Initialize RetrofitClient with context for JWT token
        RetrofitClient.init(this)

        // Initialize Picasso with OkHttp
        PicassoClient.init(this)
    }
}

