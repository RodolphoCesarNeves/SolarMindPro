package br.com.solarmind.pro.data.remote
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

data class HuaweiLoginRequest(val userName: String, val systemCode: String)
data class HuaweiStationListRequest(val pageNo: Int = 1, val pageSize: Int = 100)
data class HuaweiStationKpiRequest(val stationCodes: List<String>)
data class HuaweiApiEnvelope<T>(val success: Boolean?, val data: T?, val failCode: String?, val message: String?)
data class HuaweiLoginData(val token: String? = null)
data class HuaweiStation(val stationCode: String, val stationName: String? = null,
    val capacity: Double? = null, val status: String? = null)

/**
 * Endpoints e DTOs devem ser validados contra o catálogo Northbound liberado para a conta/tenant Huawei.
 */
interface FusionSolarApi {
    @POST("thirdData/login")
    suspend fun login(@Body body: HuaweiLoginRequest): Response<HuaweiApiEnvelope<HuaweiLoginData>>
    @POST("thirdData/getStationList")
    suspend fun getStationList(@Body body: HuaweiStationListRequest): Response<HuaweiApiEnvelope<List<HuaweiStation>>>
    @POST("thirdData/getStationRealKpi")
    suspend fun getStationRealKpi(@Body body: HuaweiStationKpiRequest): Response<HuaweiApiEnvelope<List<Map<String, Any?>>>>
    @POST("thirdData/getKpiStationHour")
    suspend fun getStationHour(@Body body: Map<String, Any>): Response<HuaweiApiEnvelope<List<Map<String, Any?>>>>
    @POST("thirdData/getKpiStationDay")
    suspend fun getStationDay(@Body body: Map<String, Any>): Response<HuaweiApiEnvelope<List<Map<String, Any?>>>>
    @POST("thirdData/getKpiStationMonth")
    suspend fun getStationMonth(@Body body: Map<String, Any>): Response<HuaweiApiEnvelope<List<Map<String, Any?>>>>
    @POST("thirdData/getDevList")
    suspend fun getDeviceList(@Body body: Map<String, Any>): Response<HuaweiApiEnvelope<List<Map<String, Any?>>>>
    @POST("thirdData/getDevRealKpi")
    suspend fun getDeviceRealKpi(@Body body: Map<String, Any>): Response<HuaweiApiEnvelope<List<Map<String, Any?>>>>
}
