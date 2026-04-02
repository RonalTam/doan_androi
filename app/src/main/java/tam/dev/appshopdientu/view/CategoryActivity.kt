package tam.dev.appshopdientu.view

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.snackbar.Snackbar
import tam.dev.appshopdientu.R
import tam.dev.appshopdientu.api.RetrofitClient
import tam.dev.appshopdientu.contract.CategoryContract
import tam.dev.appshopdientu.model.Category
import tam.dev.appshopdientu.presenter.CategoryPresenter
import tam.dev.appshopdientu.view.adapter.CategoryAdapter

class CategoryActivity : AppCompatActivity(), CategoryContract.View {

    private lateinit var toolbar: MaterialToolbar
    private lateinit var rvCategories: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var presenter: CategoryPresenter
    private lateinit var adapter: CategoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_category)

        // Setup toolbar
        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Danh mục sản phẩm"
        toolbar.setNavigationOnClickListener { finish() }

        // Initialize views
        rvCategories = findViewById(R.id.rvCategories)
        progressBar = findViewById(R.id.progressBar)

        // Setup adapter
        adapter = CategoryAdapter(
            categories = emptyList(),
            onClick = { category ->
                presenter.onCategoryClick(category)
            }
        )

        // Setup RecyclerView
        rvCategories.layoutManager = GridLayoutManager(this, 2)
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
        Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_LONG).show()
    }

    override fun navigateToProductsByCategory(categoryId: Int, categoryName: String) {
        val intent = Intent(this, ProductsByCategoryActivity::class.java)
        intent.putExtra("CATEGORY_ID", categoryId)
        intent.putExtra("CATEGORY_NAME", categoryName)
        startActivity(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        presenter.onDestroy()
    }
}

