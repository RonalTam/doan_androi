package tam.dev.appshopdientu.view.fragments

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.facebook.shimmer.ShimmerFrameLayout
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch
import tam.dev.appshopdientu.R
import tam.dev.appshopdientu.databinding.FragmentHomeBinding
import tam.dev.appshopdientu.model.Category
import tam.dev.appshopdientu.model.Product
import tam.dev.appshopdientu.utils.ErrorHandler
import tam.dev.appshopdientu.utils.Resource
import tam.dev.appshopdientu.utils.UiUtils
import tam.dev.appshopdientu.view.ProductDetailActivity
import tam.dev.appshopdientu.view.adapter.ImprovedProductAdapter
import tam.dev.appshopdientu.viewmodel.AuthViewModel
import tam.dev.appshopdientu.viewmodel.ProductViewModel
import tam.dev.appshopdientu.viewmodel.ViewModelFactory

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModelFactory by lazy { ViewModelFactory(requireContext()) }
    private val productViewModel: ProductViewModel by viewModels { viewModelFactory }
    private val authViewModel: AuthViewModel by viewModels { viewModelFactory }

    private lateinit var adapter: ImprovedProductAdapter
    private lateinit var shimmerLayout: ShimmerFrameLayout
    private var allProducts: List<Product> = emptyList()
    private var allCategories: List<Category> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUI()
        setupObservers()
        setupSearch()
        setupSwipeRefresh()
        
        // Load data
        productViewModel.loadProducts()
        productViewModel.loadCategories()
    }

    private fun setupUI() {
        // Initialize shimmer - fix the binding issue
        shimmerLayout = binding.shimmerFrameLayout.root as ShimmerFrameLayout

        // Personalize welcome message
        val userName = authViewModel.getUserName()
        if (userName.isNotEmpty()) {
            binding.tvWelcomeUser.text = userName
        }

        // Setup adapter
        adapter = ImprovedProductAdapter(
            products = emptyList(),
            onClick = { product ->
                val intent = Intent(requireContext(), ProductDetailActivity::class.java)
                intent.putExtra("PRODUCT_ID", product.id)
                startActivity(intent)
            },
            onAddToCart = { product ->
                productViewModel.addToCart(product.id, 1)
            },
            onWishlist = { product ->
                Toast.makeText(requireContext(), "❤️ Đã thêm ${product.name} vào yêu thích", Toast.LENGTH_SHORT).show()
            }
        )

        // Setup RecyclerView
        binding.rvProducts.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvProducts.adapter = adapter
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            productViewModel.refreshData()
        }
        
        // Customize colors
        binding.swipeRefreshLayout.setColorSchemeResources(
            R.color.primary,
            R.color.primary_variant,
            R.color.secondary
        )
    }

    private fun setupObservers() {
        // Observe products
        lifecycleScope.launch {
            productViewModel.products.collect { resource ->
                when (resource) {
                    is Resource.Loading -> {
                        if (!binding.swipeRefreshLayout.isRefreshing) {
                            showShimmerLoading()
                        }
                    }
                    is Resource.Success -> {
                        hideShimmerLoading()
                        binding.swipeRefreshLayout.isRefreshing = false
                        allProducts = resource.data ?: emptyList()
                        adapter.updateData(allProducts)
                        
                        // Re-apply search filter if there's a query
                        val query = binding.etSearch.text?.toString()?.trim() ?: ""
                        if (query.isNotEmpty()) {
                            filterProducts(query)
                        }
                        
                        // Show content
                        showContent()
                    }
                    is Resource.Error -> {
                        hideShimmerLoading()
                        binding.swipeRefreshLayout.isRefreshing = false
                        handleError(resource.message ?: "Lỗi không xác định")
                    }
                }
            }
        }

        // Observe categories
        lifecycleScope.launch {
            productViewModel.categories.collect { resource ->
                when (resource) {
                    is Resource.Success -> {
                        allCategories = resource.data ?: emptyList()
                        setupCategoryChips()
                    }
                    is Resource.Error -> {
                        // Categories error is not critical, just log it
                        ErrorHandler.logError("HomeFragment", "Failed to load categories", Exception(resource.message))
                    }
                    is Resource.Loading -> {
                        // Loading categories
                    }
                }
            }
        }

        // Observe add to cart result
        lifecycleScope.launch {
            productViewModel.addToCartResult.collect { resource ->
                resource?.let {
                    when (it) {
                        is Resource.Success -> {
                            UiUtils.showSuccessSnackbar(binding.root, it.data ?: "Đã thêm vào giỏ hàng")
                            productViewModel.clearAddToCartResult()
                        }
                        is Resource.Error -> {
                            UiUtils.showErrorSnackbar(binding.root, it.message ?: "Lỗi không xác định")
                            productViewModel.clearAddToCartResult()
                        }
                        is Resource.Loading -> {
                            // Show loading if needed
                        }
                    }
                }
            }
        }

        // Observe refresh state
        lifecycleScope.launch {
            productViewModel.isRefreshing.collect { isRefreshing ->
                binding.swipeRefreshLayout.isRefreshing = isRefreshing
            }
        }
    }

    private fun showShimmerLoading() {
        UiUtils.showShimmer(shimmerLayout)
        binding.rvProducts.visibility = View.GONE
        binding.tvEmptySearch.visibility = View.GONE
    }

    private fun hideShimmerLoading() {
        UiUtils.hideShimmer(shimmerLayout)
    }

    private fun showContent() {
        binding.rvProducts.visibility = View.VISIBLE
        binding.tvEmptySearch.visibility = View.GONE
    }

    private fun handleError(message: String) {
        showContent() // Show existing content if any
        UiUtils.showErrorSnackbar(binding.root, message) {
            productViewModel.refreshData()
        }
    }

    private fun setupCategoryChips() {
        binding.chipGroupCategories.removeAllViews()

        // Take first 5 categories
        allCategories.take(5).forEach { category ->
            val chip = Chip(requireContext())
            chip.text = category.name
            chip.isCheckable = false
            chip.setOnClickListener {
                // Navigate to category products
                val intent = Intent(requireContext(), tam.dev.appshopdientu.view.ProductsByCategoryActivity::class.java)
                intent.putExtra("CATEGORY_ID", category.id)
                intent.putExtra("CATEGORY_NAME", category.name)
                startActivity(intent)
            }
            binding.chipGroupCategories.addView(chip)
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString()?.trim() ?: ""

                // Show/hide clear button
                binding.btnClearSearch.visibility = if (query.isNotEmpty()) View.VISIBLE else View.GONE

                // Filter products
                filterProducts(query)
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        binding.btnClearSearch.setOnClickListener {
            binding.etSearch.text?.clear()
            UiUtils.hideKeyboard(requireContext(), binding.etSearch)
        }
    }

    private fun filterProducts(query: String) {
        val filteredProducts = productViewModel.searchProducts(query, allProducts)
        
        if (query.isEmpty()) {
            // Show all products
            adapter.updateData(allProducts)
            binding.tvEmptySearch.visibility = View.GONE
            binding.rvProducts.visibility = View.VISIBLE
        } else if (filteredProducts.isEmpty()) {
            // Show empty state
            binding.tvEmptySearch.visibility = View.VISIBLE
            binding.rvProducts.visibility = View.GONE
        } else {
            // Show filtered results
            binding.tvEmptySearch.visibility = View.GONE
            binding.rvProducts.visibility = View.VISIBLE
            adapter.updateData(filteredProducts)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

