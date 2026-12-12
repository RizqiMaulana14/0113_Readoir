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
import com.example.readoir.modeldata.LoginRequest
import com.example.readoir.modeldata.LoginResponse
import com.example.readoir.modeldata.ProfileResponse
import com.example.readoir.modeldata.RegisterRequest
import com.example.readoir.modeldata.RegisterResponse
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
}
