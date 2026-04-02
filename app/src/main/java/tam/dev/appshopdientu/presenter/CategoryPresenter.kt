package tam.dev.appshopdientu.presenter

import android.util.Log
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import tam.dev.appshopdientu.api.ApiService
import tam.dev.appshopdientu.contract.CategoryContract
import tam.dev.appshopdientu.model.Category

class CategoryPresenter(
    private var view: CategoryContract.View?,
    private val apiService: ApiService
) : CategoryContract.Presenter {

    private val TAG = "CategoryPresenter"

    override fun loadCategories() {
        view?.showLoading()
        apiService.getCategoriesCall().enqueue(object : Callback<List<Category>> {
            override fun onResponse(call: Call<List<Category>>, response: Response<List<Category>>) {
                view?.hideLoading()
                if (response.isSuccessful) {
                    val categories = response.body() ?: emptyList()
                    Log.d(TAG, "Loaded ${categories.size} categories")
                    view?.showCategories(categories)
                } else {
                    Log.e(TAG, "Load categories failed: ${response.code()}")
                    view?.onError("Không thể tải danh mục sản phẩm")
                }
            }

            override fun onFailure(call: Call<List<Category>>, t: Throwable) {
                view?.hideLoading()
                Log.e(TAG, "Load categories error (trying wrapped): ${t.message}", t)
                loadCategoriesWrapped()
            }
        })
    }

    private fun loadCategoriesWrapped() {
        view?.showLoading()
        apiService.getCategoriesWrappedCall().enqueue(object : Callback<tam.dev.appshopdientu.model.CategoriesResponse> {
            override fun onResponse(call: Call<tam.dev.appshopdientu.model.CategoriesResponse>, response: Response<tam.dev.appshopdientu.model.CategoriesResponse>) {
                view?.hideLoading()
                if (response.isSuccessful) {
                    val categories = response.body()?.extractCategories() ?: emptyList()
                    Log.d(TAG, "Loaded ${categories.size} categories (wrapped)")
                    view?.showCategories(categories)
                } else {
                    Log.e(TAG, "Load categories wrapped failed: ${response.code()}")
                    view?.onError("Không thể tải danh mục sản phẩm")
                }
            }

            override fun onFailure(call: Call<tam.dev.appshopdientu.model.CategoriesResponse>, t: Throwable) {
                view?.hideLoading()
                Log.e(TAG, "Load categories wrapped error: ${t.message}", t)
                view?.onError("Lỗi kết nối: ${t.message}")
            }
        })
    }

    override fun onCategoryClick(category: Category) {
        Log.d(TAG, "Category clicked: ${category.name}")
        view?.navigateToProductsByCategory(category.id, category.name)
    }

    override fun onDestroy() {
        view = null
    }
}
