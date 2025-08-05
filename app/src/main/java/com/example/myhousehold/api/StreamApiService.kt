package com.example.myhousehold.api

import com.google.gson.annotations.SerializedName
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import org.json.JSONObject
import retrofit2.Converter
import retrofit2.Response as RetrofitResponse
import okhttp3.Response as Okhttp3Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import java.lang.reflect.Type


data class StreamDTO(
    val id: Int,
    val name: String,
    @SerializedName("json_schema")
    val jsonSchema: JSONObject,
    @SerializedName("is_private")
    val isPrivate: Boolean
)

data class AuthRequest(val username: String, val password: String)

data class AuthResponse(
    @SerializedName("login_session_uid") val sessionUid: String,
    @SerializedName("login_session_token") val sessionToken: String
)

interface StreamApiService {

    @POST("register")
    suspend fun register(@Body credentials: AuthRequest): RetrofitResponse<Unit>

    @POST("login")
    suspend fun login(@Body credentials: AuthRequest): AuthResponse

    @GET("streams")
    suspend fun getStreams(): List<StreamDTO>

    @POST("streams")
    suspend fun createStream(@Body body: CreateStreamBody): StreamDTO

    @POST("streams/{stream_id}/propositions")
    suspend fun createProposition(
        @Path("stream_id") streamId: Int,
        @Body body: CreatePropositionBody
    ): RetrofitResponse<Unit>

    @GET("streams/{stream_id}/propositions")
    suspend fun getPropositions(@Path("stream_id") streamId: Int): List<StreamPropositionDTO>
}

data class CreateStreamBody(
    val name: String,
    @SerializedName("json_schema") val jsonSchema: JSONObject,
    @SerializedName("is_private") val isPrivate: Boolean
)

data class CreatePropositionBody(
    @SerializedName("json_object") val jsonObject: JSONObject,
    val comment: String? = null
)

data class StreamPropositionDTO(
    val id: Number,
    @SerializedName("json_object") val jsonObject: JSONObject,
    val comment: String?,
)


object AuthStore {
    var sessionUid: String? = "79caad77-d7bf-47d5-97a4-ed9a347389f0"
    var sessionToken: String? = "2b8b236f9f75c2a3cfb78774e482adc7ec5c744139f117e72ffac17e0e8a9c1a"

    fun isLoggedIn(): Boolean = !sessionUid.isNullOrEmpty() && !sessionToken.isNullOrEmpty()
}


class AuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Okhttp3Response {
        val request = chain.request()
        val builder = request.newBuilder()

        if (AuthStore.isLoggedIn()) {
            println("LOGGED")
            builder.addHeader("X-Login-Session-Uid", AuthStore.sessionUid!!)
            builder.addHeader("X-Login-Session-Token", AuthStore.sessionToken!!)
        }
        println("HANDLED")

        return chain.proceed(builder.build())
    }
}

object ApiClient {
    private const val BASE_URL = "https://api.lvalue.dev/"

    private val client = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor())
        .build()

    val api: StreamApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(
                object : Converter.Factory() {
                    override fun responseBodyConverter(
                        type: Type, annotations: Array<Annotation>,
                        retrofit: Retrofit
                    ): Converter<ResponseBody, *>? {
                        if (type == JSONObject::class.java) {
                            return Converter<ResponseBody, JSONObject> { response ->
                                JSONObject(response.string())
                            }
                        }
                        return null
                    }
                }
            )
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(StreamApiService::class.java)
    }
}


class AuthRepository(
    private val api: StreamApiService = ApiClient.api
) {
    suspend fun register(username: String, password: String): Result<Unit> {
        return try {
            val response = api.register(AuthRequest(username, password))
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Register failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(username: String, password: String): Result<Unit> {
        return try {
            val result = api.login(AuthRequest(username, password))
            AuthStore.sessionUid = result.sessionUid
            AuthStore.sessionToken = result.sessionToken
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}


class StreamRepository(
    private val api: StreamApiService = ApiClient.api,
) {
    suspend fun getStreams(): Result<List<StreamDTO>> {
        return try {
            val result = api.getStreams()
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getStreamPropositions(streamId: Int): Result<List<StreamPropositionDTO>> {
        return try {
            val result = api.getPropositions(streamId)
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createStream(name: String, schema: JSONObject): Result<StreamDTO> {
        return try {
            val result = api.createStream(
                CreateStreamBody(
                    name = name,
                    jsonSchema = schema,
                    isPrivate = false,
                )
            )
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
