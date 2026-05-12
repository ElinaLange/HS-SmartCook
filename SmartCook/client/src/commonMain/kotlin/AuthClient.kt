package hsflensburg.smartcook.client

import hsflensburg.smartcook.dto.*
import io.ktor.client.call.*
import io.ktor.client.plugins.*
import io.ktor.client.request.*
import io.ktor.http.*

class AuthClient(private val baseUrl: String) {

    suspend fun login(username: String, password: String): String {
        println("Login started...")
        println("POST $baseUrl/auth/login")
        println("Request data: username = <hidden>, password = <hidden>")

        try {
            val response = uiPost("$baseUrl/auth/login") {
                contentType(ContentType.Application.Json)
                accept(ContentType.Application.Json)
                setBody(LoginRequest(username, password))
                skipSessionExpired()
                expectSuccess = true
            }

            println("Server response: ${response.status}")
            val tokenResponse = response.body<LoginResponse>()
            println("Login successful! Token: ${tokenResponse.token}")
            return tokenResponse.token

        } catch (e: Exception) {
            println("Error during login: ${e.message}")
            throw e
        }
    }

    suspend fun register(username: String, email: String, password: String, role: String? = null, inviteToken: String): Boolean {
        println("Registration started...")
        println("Request data: username = $username, password = <hidden>")
        println("URL: $baseUrl/auth/register")

        try {
            val response = uiPost("$baseUrl/auth/register") {
                contentType(ContentType.Application.Json)
                setBody(RegisterRequest(username = username, email = email, password = password, role = "USER", inviteToken = inviteToken))
                skipSessionExpired()
            }

            println("Server response: ${response.status}")
            if (response.status == HttpStatusCode.Created) {
                println("Registration successful!")
                return true
            } else {
                println("Registration failed! Status: ${response.status}")
                return false
            }
        } catch (e: Exception) {
            println("Error during registration: ${e.message}")
            throw e
        }
    }

    suspend fun checkUsername(username: String): Boolean {
        println("Checking if username exists...")
        try {
            val response = client.get("$baseUrl/auth/check-username") {
                url {
                    parameters.append("username", username)
                }
                skipSessionExpired()
            }

            println("Server response: ${response.status}")
            if (response.status == HttpStatusCode.OK) {
                val result = response.body<UsernameCheckResponse>()
                println("Username check result: ${result.exists}")
                return result.exists
            } else {
                println("Username check failed! Status: ${response.status}")
                throw Exception("Username check failed: ${response.status}")
            }
        } catch (e: Exception) {
            println("Error during username check: ${e.message}")
            throw e
        }
    }
}