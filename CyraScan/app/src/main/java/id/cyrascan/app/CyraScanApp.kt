package id.cyrascan.app

import android.app.Application
import org.opencv.android.OpenCVLoader

class CyraScanApp : Application() {
    override fun onCreate() {
        super.onCreate()
        OpenCVLoader.initLocal()
    }
}
