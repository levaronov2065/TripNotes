package ru.aronovla.tripnotes.ui.screens.auth

import io.github.jan.supabase.exceptions.RestException

object AuthErrorMapper {
    fun toUserMessage(e: Exception): String {
        val code = (e as? RestException)?.error?.lowercase()
            ?: e.message?.lowercase()
            ?: ""

        return when {
            code.contains("user_already_exists") ||
                    code.contains("already registered") ->
                "Этот email уже зарегистрирован"

            code.contains("weak_password") ||
                    code.contains("password should be") ->
                "Пароль слишком простой. Используйте минимум 6 символов"

            code.contains("invalid_credentials") ||
                    code.contains("invalid login") ->
                "Неверный email или пароль"

            code.contains("email_not_confirmed") ->
                "Email не подтверждён. Проверьте почту"

            code.contains("over_email_send_rate_limit") ||
                    code.contains("rate limit") ->
                "Слишком много попыток. Попробуйте позже"

            code.contains("invalid_email") ->
                "Некорректный email"

            code.contains("signup_disabled") ->
                "Регистрация временно отключена"

            else ->
                "Ошибка: ${e.message ?: "неизвестная"}"
        }
    }
}