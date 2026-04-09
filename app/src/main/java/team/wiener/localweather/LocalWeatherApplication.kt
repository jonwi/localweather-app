package team.wiener.localweather

import android.app.Application
import com.squareup.wire.GrpcClient
import okhttp3.OkHttpClient
import team.wiener.localweather.data.repository.StubEnvironmentalDataRepository
import weatherapi.v1.LocalweatherServiceClient

class LocalWeatherApplication : Application() {
  val okHttpClient by lazy {
    OkHttpClient.Builder().build()
  }

  val  grpcClient by lazy {
    GrpcClient.Builder().client(okHttpClient).baseUrl(BuildConfig.BACKEND_URL).build()
  }

  val localWeatherService by lazy {
    grpcClient.create(LocalweatherServiceClient::class)
  }

  val weatherRepository by lazy {
    StubEnvironmentalDataRepository(localWeatherService)
  }
}