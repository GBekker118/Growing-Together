package com.example.growingtogether.api

import com.example.growingtogether.model.AddComment
import com.example.growingtogether.model.Baby
import com.example.growingtogether.model.BabyWeeklyUpdateResponse
import com.example.growingtogether.model.BabyWeightEntries
import com.example.growingtogether.model.DiaryEntry
import com.example.growingtogether.model.Blog
import com.example.growingtogether.model.BlogView
import com.example.growingtogether.model.Comment
import com.example.growingtogether.model.Contraction
import com.example.growingtogether.model.ContractionSession
import com.example.growingtogether.model.ContractionSessionStats
import com.example.growingtogether.model.DailyUpdate
import com.example.growingtogether.model.DailyUpdateResponse
import com.example.growingtogether.model.Event
import com.example.growingtogether.model.InviteCode
import com.example.growingtogether.model.KickCounter
import com.example.growingtogether.model.MomWeightEntries
import com.example.growingtogether.model.RandomName
import com.example.growingtogether.model.Users
import com.example.growingtogether.model.WeeklyUpdateMom
import com.example.growingtogether.model.WeeklyUpdateMomResponse
import com.example.growingtogether.model.WeeklyUpdatePartnerResponse
import com.example.growingtogether.model.WeeksPregnant
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // ---------------------- User API Methods ----------------------
    // Register API Method
    @POST("User/register_User")
    suspend fun registerUser( @Body user: Users): ResponseBody

    // Login API Method
    @POST("User/login_User")
    suspend fun loginUser(
        @Query("email") email: String,
        @Query("password") password: String
    ): ResponseBody

    // Get All Users API Method
    @GET("User/getAllUsers")
    suspend fun getUsers(): List<Users>

    // Get User Profile API Method
    @GET("User/get_user_profile")
    suspend fun getUserProfile(@Query("username") username: String): Users


    // Update User Profile API Method
    @PUT("User/update_userprofile")
    suspend fun updateUserProfile(@Query("username") username: String, @Body user: Users) : Response<Users>

    // Update User Profile API Method
    @PUT("User/update_userpassword")
    suspend fun updateUserPassword(@Query("username") username: String, @Query("newPassword") newPassword: String) : Response<Users>

    // Get Mom Weight Entries API Method
    @GET("User/get_mom_weight")
    suspend fun getMomWeights(@Query("username") username: String): List<MomWeightEntries>

    // ---------------------- Baby API Methods ----------------------
    // Add Baby API Method
    @POST("Baby/add_baby")
    suspend fun addBaby( @Body baby: Baby): ResponseBody

    // Get User's Baby Info API Method
    @GET("Baby/get_baby_info")
    suspend fun getBabyInfo(@Query("username") username: String): List<Baby>

    // Update Baby Info API Method
    @PUT("Baby/update_baby_info")
    suspend fun updateBabyInfo(@Query("username") username: String, @Body baby: Baby) : Response<ResponseBody>

    @GET("Baby/baby_name_generator")
    suspend fun getRandomName(@Query("gender") gender: String): RandomName

    // Get Baby Weight Entries API Method
    @GET("Baby/get_baby_weights")
    suspend fun getBabyWeights(@Query("username") username: String, @Query("babyID") babyID: String): List<BabyWeightEntries>

    // Send an invite
    @POST("Baby/send_invite")
    suspend fun sendBabyInvite(
        @Query("babyID") babyID: String,
        @Query("receiverEmail") receiverEmail: String,
        @Query("senderUsername") senderUsername: String
    ): Response<ResponseBody>

    // Get Invite code
    @GET("Baby/get_invite")
    suspend fun getInvite(@Query("receiverEmail") email: String): Response<InviteCode>

    // Accept an invite
    @POST("Baby/accept_invite")
    suspend fun acceptBabyInvite(
        @Query("inviteCode") inviteCode: String,
        @Query("receiverEmail") receiverEmail: String
    ): Response<ResponseBody>

    // Baby Invite Cleanup
    @DELETE("Baby/cleanup_invites")
    suspend fun cleanupExpiredInvites(): Response<ResponseBody>

    // ---------------------- Diary API Methods ----------------------
    // Add Diary Entry API Method
    @POST("Diary/add_diary")
    suspend fun addDiaryEntry(@Body diaryEntry: DiaryEntry): ResponseBody

    // Get User's Diary Entries API Method
    @GET("Diary/get_entries/{username}")
    suspend fun getDiaryEntries(@Path("username") username: String): DiaryEntriesResponse

    // Get Diary Entry by ID API Method
    @GET("Diary/get_entry")
    suspend fun getDiaryEntry(@Query("entryId") entryId: String): DiaryEntryResponse

    // Update Diary Entry API Method
    @PUT("Diary/update_entry")
    suspend fun updateDiaryEntry(@Query("entryId") entryId: String, @Body updatedDiary: DiaryEntry): Response<DiaryEntryResponse>


    // Delete Diary Entry API Method
    @DELETE("Diary/delete_entry")
    suspend fun deleteDiaryEntry(@Query("entryId") entryId: String, @Query("username") username: String): GenericResponse

    // ---------------------- Blog API Methods ----------------------
    // Add Blog API Method
    @Multipart
    @POST("Blog/add_blog")
    suspend fun addBlog(
        @Part("blogID") blogID: RequestBody,
        @Part("blogTitle") blogTitle: RequestBody,
        @Part("blogContent") blogContent: RequestBody,
        @Part("likes") likes: RequestBody,
        @Part("comments") comments: RequestBody,
        @Part("datePublished") datePublished: RequestBody,
        @Part("username") username: RequestBody,
        @Part imageFile: MultipartBody.Part
    ): Response<ResponseBody>

    // Get All Blogs API Method
    @GET("Blog/get_all_blogs")
    suspend fun getBlogs(): List<Blog>

    // Get All the User's Blogs API Method
    @GET("Blog/get_users_blogs")
    suspend fun getUserBlogs(@Query("username") username: String): List<Blog>

    // Like a Blog API Method
    @POST("Blog/increment_likes")
    suspend fun likeBlog( @Query("blogID") blogID: String): ResponseBody

    // View a Blog API Method
    @GET("Blog/view_blog")
    suspend fun viewBlog(@Query("blogID") blogID: String): BlogView

    // Add Comment API Method
    @POST("Blog/add_comment")
    suspend fun addComment( @Body addComment: AddComment): ResponseBody

    // Get All Blog Comments API Method
    @GET("Blog/get_blog_comments")
    suspend fun getBlogComments(@Query("blogID") blogID: String): List<Comment>

    // Search for a Blog API Method
    @GET("Blog/blog_search")
    suspend fun blogSearch(@Query("search") search: String): List<Blog>

    // ---------------------- Update API Methods ----------------------
    // View Moms Weekly Update API Method
    @GET("Update/get_weekly_update_mom")
    suspend fun getWeeklyUpdateMom(@Query("username") username: String): WeeklyUpdateMomResponse

    // View Moms Next Weekly Update API Method
    @GET("Update/get_weekly_update_next_mom")
    suspend fun getWeeklyUpdateMomNext(@Query("week") username: Int): WeeklyUpdateMomResponse

    // View Moms Previous Weekly Update API Method
    @GET("Update/get_weekly_update_previous_mom")
    suspend fun getWeeklyUpdateMomPrevious(@Query("week") username: Int): WeeklyUpdateMomResponse

    // View Partners Weekly Update API Method
    @GET("Update/get_partner_weekly_update")
    suspend fun getWeeklyUpdatePartner(@Query("username") username: String): WeeklyUpdatePartnerResponse

    // View Partners Weekly Update API Method
    @GET("Update/get_partner_weekly_update_next")
    suspend fun getWeeklyUpdatePartnerNext(@Query("weeks") username: Int): WeeklyUpdatePartnerResponse

    // View Partners Weekly Update API Method
    @GET("Update/get_partner_weekly_update_previous")
    suspend fun getWeeklyUpdatePartnerPrevious(@Query("weeks") username: Int): WeeklyUpdatePartnerResponse

    // View Baby's Weekly Update API Method
    @GET("Update/get_weekly_update_baby")
    suspend fun getWeeklyUpdateBaby(@Query("username") username: String): BabyWeeklyUpdateResponse

    // View Baby's Weekly Update API Method
    @GET("Update/get_weekly_update_baby_next")
    suspend fun getWeeklyUpdateBabyNext(@Query("weeks") username: Int): BabyWeeklyUpdateResponse

    // View Baby's Weekly Update API Method
    @GET("Update/get_weekly_update_baby_previous")
    suspend fun getWeeklyUpdateBabyPrevious(@Query("weeks") username: Int): BabyWeeklyUpdateResponse

    // View Daily Update API Method
    @GET("Update/get_daily_update")
    suspend fun getDailyUpdates(@Query("username") username: String): DailyUpdateResponse

    // Get Weeks Pregnant API Method
    @GET("Update/get_weeks_pregnant")
    suspend fun getWeeksPregnant(@Query("username") username: String): WeeksPregnant

    // ---------------------- Counter API Methods ----------------------
    // ---- Kicks ---
    // Kick Counter API Method
    @POST("Counter/increment_kick")
    suspend fun incrementKick( @Query("username") username: String): ResponseBody

    // View Kick Counter API Method
    @GET("Counter/get_kick_count")
    suspend fun getKickCounter(@Query("username") username: String, @Query("date") date: String? = null): KickCounter

    // ---- Contractions ----
    // Start a session API Method
    @POST("Counter/start_contraction")
    suspend fun startContractionSession(@Query("username") username: String): ContractionSession

    // Start a single contraction within a session API Method
    @POST("Counter/start_single_contraction")
    suspend fun startSingleContraction(@Query("sessionId") sessionId: String, @Query("username") username: String): Contraction

    // End a single contraction within a session API Method
    @POST("Counter/end_single_contraction")
    suspend fun endSingleContraction(@Query("sessionId") sessionId: String, @Query("username") username: String): Contraction

    // End the full session API Method
    @POST("Counter/end_contraction_session")
    suspend fun endContractionSession(@Query("sessionId") sessionId: String, @Query("username") username: String): ContractionSessionStats

    // Get active session API Method
    @GET("Counter/get_active_session")
    suspend fun getActiveSession(@Query("username") username: String): ContractionSession

    // ---------------------- Event API Methods ----------------------
    // Add an event/appointment API method
    @POST("Events/add_event")
    suspend fun addEvent(@Body event: Event): Response<ResponseBody>

    // Get all events API Method
    @GET("Events/get_events")
    suspend fun getEvents(@Query("username") username: String): Response<List<Event>>

    // Delete an event API Method
    @DELETE("Events/delete_event")
    suspend fun deleteEvent(@Query("username") username: String, @Query("eventId") eventId: String): Response<ResponseBody>
}

// RetrofitClient to handle HTTP requests
object RetrofitClient {
    private const val BASE_URL = "https://growingtogetherapi-gxdfdxd5aadaard2.southafricanorth-01.azurewebsites.net/"

    // Convert to Json Data
    val instance: ApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        retrofit.create(ApiService::class.java)
    }
}