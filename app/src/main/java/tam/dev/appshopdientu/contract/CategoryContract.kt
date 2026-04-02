package tam.dev.appshopdientu.contract

import tam.dev.appshopdientu.model.Category

interface CategoryContract {

    interface View {
        fun showLoading()
        fun hideLoading()
        fun showCategories(categories: List<Category>)
        fun onError(message: String)
        fun navigateToProductsByCategory(categoryId: Int, categoryName: String)
    }

    interface Presenter {
        fun loadCategories()
        fun onCategoryClick(category: Category)
        fun onDestroy()
    }
}

