package com.example.readoir.apiservice

import com.example.readoir.modeldata.ApiMessageResponse
import com.example.readoir.modeldata.BookDeleteResponse
import com.example.readoir.modeldata.BookDetailResponse
import com.example.readoir.modeldata.BookListResponse
import com.example.readoir.modeldata.BookMutationResponse
import com.example.readoir.modeldata.BookRequest
import com.example.readoir.modeldata.CategoryDetailResponse
import com.example.readoir.modeldata.CategoryListResponse
import com.example.readoir.modeldata.CategoryMutationResponse
import com.example.readoir.modeldata.CategoryRequest
import com.example.readoir.modeldata.GoogleBooksResponse
import com.example.readoir.modeldata.JournalDeleteResponse
import com.example.readoir.modeldata.JournalDetailResponse
import com.example.readoir.modeldata.JournalListResponse
import com.example.readoir.modeldata.JournalMutationResponse
import com.example.readoir.modeldata.JournalRequest
import com.example.readoir.modeldata.LoginRequest
import com.example.readoir.modeldata.LoginResponse
import com.example.readoir.modeldata.ProfileResponse
import com.example.readoir.modeldata.ReadingSessionDeleteResponse
import com.example.readoir.modeldata.ReadingSessionDetailResponse
import com.example.readoir.modeldata.ReadingSessionListResponse
import com.example.readoir.modeldata.ReadingSessionMutationResponse
import com.example.readoir.modeldata.ReadingSessionRequest
import com.example.readoir.modeldata.RegisterRequest
import com.example.readoir.modeldata.RegisterResponse
import com.example.readoir.modeldata.ReviewCreateRequest
import com.example.readoir.modeldata.ReviewDeleteResponse
import com.example.readoir.modeldata.ReviewDetailResponse
import com.example.readoir.modeldata.ReviewListResponse
import com.example.readoir.modeldata.ReviewMutationResponse
import com.example.readoir.modeldata.ReviewUpdateRequest
import com.example.readoir.modeldata.StatisticsResponse
import com.example.readoir.modeldata.UnreviewedBooksResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ServiceApiReadoir {

    // Authentication
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/logout")
    suspend fun logout(): Response<ApiMessageResponse>

    @GET("auth/me")
    suspend fun getProfile(): Response<ProfileResponse>

    // Category Management
    @GET("categories")
    suspend fun getCategories(
        @Query("search") search: String? = null
    ): Response<CategoryListResponse>

    @GET("categories/{id}")
    suspend fun getCategoryById(@Path("id") id: Int): Response<CategoryDetailResponse>

    @POST("categories")
    suspend fun createCategory(@Body request: CategoryRequest): Response<CategoryMutationResponse>

    @PUT("categories/{id}")
    suspend fun updateCategory(
        @Path("id") id: Int,
        @Body request: CategoryRequest
    ): Response<CategoryMutationResponse>

    @DELETE("categories/{id}")
    suspend fun deleteCategory(@Path("id") id: Int): Response<CategoryMutationResponse>

    // Digital Library (Books + Google Books API)
    @GET("books/search-external")
    suspend fun searchGoogleBooks(@Query("q") query: String): Response<GoogleBooksResponse>

    @GET("books")
    suspend fun getBooks(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<BookListResponse>

    @GET("books/{id}")
    suspend fun getBookById(@Path("id") id: Int): Response<BookDetailResponse>

    @POST("books")
    suspend fun createBook(@Body request: BookRequest): Response<BookMutationResponse>

    @PUT("books/{id}")
    suspend fun updateBook(
        @Path("id") id: Int,
        @Body request: BookRequest
    ): Response<BookMutationResponse>

    @DELETE("books/{id}")
    suspend fun deleteBook(@Path("id") id: Int): Response<BookDeleteResponse>

    // Reading Tracker
    @GET("reading-sessions")
    suspend fun getReadingSessions(
        @Query("search") search: String? = null,
        @Query("id_book") idBook: Int? = null
    ): Response<ReadingSessionListResponse>

    @GET("reading-sessions/{id}")
    suspend fun getReadingSessionById(@Path("id") id: Int): Response<ReadingSessionDetailResponse>

    @POST("reading-sessions")
    suspend fun createReadingSession(
        @Body request: ReadingSessionRequest
    ): Response<ReadingSessionMutationResponse>

    @PUT("reading-sessions/{id}")
    suspend fun updateReadingSession(
        @Path("id") id: Int,
        @Body request: ReadingSessionRequest
    ): Response<ReadingSessionMutationResponse>

    @DELETE("reading-sessions/{id}")
    suspend fun deleteReadingSession(@Path("id") id: Int): Response<ReadingSessionDeleteResponse>

    // Rating & Review
    @GET("reviews/unreviewed-books")
    suspend fun getUnreviewedBooks(): Response<UnreviewedBooksResponse>

    @GET("reviews")
    suspend fun getReviews(
        @Query("search") search: String? = null
    ): Response<ReviewListResponse>

    @GET("reviews/{id}")
    suspend fun getReviewById(@Path("id") id: Int): Response<ReviewDetailResponse>

    @POST("reviews")
    suspend fun createReview(@Body request: ReviewCreateRequest): Response<ReviewMutationResponse>

    @PUT("reviews/{id}")
    suspend fun updateReview(
        @Path("id") id: Int,
        @Body request: ReviewUpdateRequest
    ): Response<ReviewMutationResponse>

    @DELETE("reviews/{id}")
    suspend fun deleteReview(@Path("id") id: Int): Response<ReviewDeleteResponse>

    // Reading Journal
    @GET("journals")
    suspend fun getJournals(
        @Query("search") search: String? = null,
        @Query("id_book") idBook: Int? = null
    ): Response<JournalListResponse>

    @GET("journals/{id}")
    suspend fun getJournalById(@Path("id") id: Int): Response<JournalDetailResponse>

    @POST("journals")
    suspend fun createJournal(@Body request: JournalRequest): Response<JournalMutationResponse>

    @PUT("journals/{id}")
    suspend fun updateJournal(
        @Path("id") id: Int,
        @Body request: JournalRequest
    ): Response<JournalMutationResponse>

    @DELETE("journals/{id}")
    suspend fun deleteJournal(@Path("id") id: Int): Response<JournalDeleteResponse>

    // Reading Statistics
    @GET("statistics")
    suspend fun getStatistics(
        @Query("period") period: String = "all"
    ): Response<StatisticsResponse>
}
