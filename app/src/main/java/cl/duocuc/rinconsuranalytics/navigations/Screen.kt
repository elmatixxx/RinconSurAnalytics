package cl.duocuc.rinconsuranalytics.navigations

/** Rutas de navegación de la app. */
sealed class Screen(val route: String) {
    object Login : Screen("login")
    object CreateAccount : Screen("create_account")
    object RecoverPassword : Screen("recover_password")
    object Dashboard : Screen("dashboard")
    object AccessDetail : Screen("access_detail/{accesoId}") {
        fun conId(accesoId: Int) = "access_detail/$accesoId"
    }
    object Register : Screen("register")
    object History : Screen("history")
    object Analytics : Screen("analytics")
    object ApiConfig : Screen("api_config")
    object Profile : Screen("profile")
    object EditProfile : Screen("edit_profile")
    object Users : Screen("users")

    companion object {
        /** Pantallas que se pueden ver sin iniciar sesión. */
        val publicas get() = setOf(Login.route, CreateAccount.route, RecoverPassword.route)
    }
}
