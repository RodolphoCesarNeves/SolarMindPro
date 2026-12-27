package br.com.solarmind.pro.di
import br.com.solarmind.pro.data.repository.FakeSolarRepository
import br.com.solarmind.pro.data.repository.SolarRepository
import br.com.solarmind.pro.data.remote.*
import br.com.solarmind.pro.domain.usecase.EnergyBillingCalculatorUseCase
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryBindings {
    @Binds @Singleton abstract fun bindSolarRepository(fake: FakeSolarRepository): SolarRepository
}
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides @Singleton fun provideSessionStore() = HuaweiSessionStore()
    @Provides @Singleton fun provideOkHttp(session: HuaweiSessionStore): OkHttpClient =
        OkHttpClient.Builder().addInterceptor(HuaweiSessionInterceptor(session)).build()
    @Provides @Singleton fun provideRetrofit(client: OkHttpClient): Retrofit =
        Retrofit.Builder().baseUrl("https://la5.fusionsolar.huawei.com/")
            .client(client).addConverterFactory(GsonConverterFactory.create()).build()
    @Provides @Singleton fun provideFusionApi(retrofit: Retrofit): FusionSolarApi =
        retrofit.create(FusionSolarApi::class.java)
    @Provides @Singleton fun provideBillingCalculator() = EnergyBillingCalculatorUseCase()
}
