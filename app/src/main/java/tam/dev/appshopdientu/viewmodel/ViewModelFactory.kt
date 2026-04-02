package tam.dev.appshopdientu.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import tam.dev.appshopdientu.di.DependencyProvider

class ViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when (modelClass) {
            ProductViewModel::class.java -> {
                DependencyProvider.createProductViewModel() as T
            }
            CartViewModel::class.java -> {
                DependencyProvider.createCartViewModel() as T
            }
            AuthViewModel::class.java -> {
                DependencyProvider.createAuthViewModel(context) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}