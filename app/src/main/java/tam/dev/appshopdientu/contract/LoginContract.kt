package tam.dev.appshopdientu.contract

import tam.dev.appshopdientu.model.User

interface LoginContract {
    interface View {
        fun showLoading()
        fun hideLoading()
        fun onLoginSuccess(user: User?)
        fun onLoginError(message: String)
    }

    interface Presenter {
        fun login(email: String, password: String)
        fun detachView()
    }
}

