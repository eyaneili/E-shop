package tn.rnu.isetr.eshop_pro.data.remote

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST
import tn.rnu.isetr.eshop_pro.domain.model.BasicResponse
import tn.rnu.isetr.eshop_pro.ui.contact.ContactRequest
import tn.rnu.isetr.eshop_pro.ui.contact.ContactResponse
import tn.rnu.isetr.eshop_pro.data.remote.dto.LoginRequest
import tn.rnu.isetr.eshop_pro.data.remote.dto.LoginResponse
import tn.rnu.isetr.eshop_pro.data.remote.dto.NotificationCountResponse
import tn.rnu.isetr.eshop_pro.data.remote.dto.OrdersResponse
import tn.rnu.isetr.eshop_pro.data.remote.dto.ProfileResponse
import tn.rnu.isetr.eshop_pro.data.remote.dto.UpdateProfileRequest

interface ApiService {

    @POST("login.php")
    @Headers("Content-Type: application/json")
    fun login(@Body request: LoginRequest): Call<LoginResponse>


    @POST("get_orders.php")
    fun getOrders(
        @Body data: Map<String, Int>
    ): Call<OrdersResponse>

    @POST("send_message.php")
    fun sendMessage(@Body request: ContactRequest): Call<ContactResponse>

    @POST("get_profile.php")
    fun getProfile(@Body request: Map<String, Int>): Call<ProfileResponse>

    @POST("update_profile.php")
    fun updateProfile(@Body request: UpdateProfileRequest): Call<BasicResponse>

    @POST("get_notification_count.php")
    fun getNotificationCount(@Body request: Map<String, Int>): Call<NotificationCountResponse>

    @POST("mark_notifications_read.php")
    fun markNotificationsRead(@Body request: Map<String, Int>): Call<BasicResponse>

}