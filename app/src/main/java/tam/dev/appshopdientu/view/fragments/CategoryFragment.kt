package tam.dev.appshopdientu.view.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import tam.dev.appshopdientu.R
import tam.dev.appshopdientu.api.RetrofitClient
import tam.dev.appshopdientu.contract.CategoryContract
import tam.dev.appshopdientu.model.Category
import tam.dev.appshopdientu.presenter.CategoryPresenter
import tam.dev.appshopdientu.view.ProductsByCategoryActivity
import tam.dev.appshopdientu.view.adapter.ImprovedCategoryAdapter

class CategoryFragment : Fragment(), CategoryContract.View {

    private lateinit var rvCategories: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var presenter: CategoryPresenter
    private lateinit var adapter: ImprovedCategoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_category, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize views
        rvCategories = view.findViewById(R.id.rvCategories)
        progressBar = view.findViewById(R.id.progressBar)

        // Setup adapter
        adapter = ImprovedCategoryAdapter(
            categories = emptyList(),
            onClick = { category ->
                presenter.onCategoryClick(category)
            }
        )

        // Setup RecyclerView
        rvCategories.layoutManager = GridLayoutManager(requireContext(), 2)
        rvCategories.adapter = adapter

        // Initialize presenter
        presenter = CategoryPresenter(this, RetrofitClient.apiService)
        presenter.loadCategories()
    }

    override fun showLoading() {
        progressBar.visibility = View.VISIBLE
    }

    override fun hideLoading() {
        progressBar.visibility = View.GONE
    }

    override fun showCategories(categories: List<Category>) {
        adapter.updateData(categories)
    }

    override fun onError(message: String) {
        view?.let {
            Snackbar.make(it, message, Snackbar.LENGTH_LONG).show()
        }
    }

    override fun navigateToProductsByCategory(categoryId: Int, categoryName: String) {
        val intent = Intent(requireContext(), ProductsByCategoryActivity::class.java)
        intent.putExtra("CATEGORY_ID", categoryId)
        intent.putExtra("CATEGORY_NAME", categoryName)
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        presenter.onDestroy()
    }
}

