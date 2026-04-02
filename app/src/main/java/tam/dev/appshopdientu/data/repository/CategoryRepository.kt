package tam.dev.appshopdientu.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import tam.dev.appshopdientu.api.ApiService
import tam.dev.appshopdientu.model.Category
import tam.dev.appshopdientu.utils.Resource

class CategoryRepository(
    private val apiService: ApiService
) {

    suspend fun getCategories(forceRefresh: Boolean = false): Flow<Resource<List<Category>>> = flow {
        try {
            emit(Resource.Loading())
            
            // Try direct array response first
            try {
                val categories = apiService.getCategories()
                emit(Resource.Success(categories))
            } catch (e: Exception) {
                // Try wrapped response
                try {
                    val wrappedResponse = apiService.getCategoriesWrapped()
                    val categories = wrappedResponse.extractCategories()
                    emit(Resource.Success(categories))
                } catch (e2: Exception) {
                    emit(Resource.Error("Không thể tải danh mục"))
                }
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Lỗi không xác định"))
        }
    }

    suspend fun getCategoryById(id: Int): Flow<Resource<Category>> = flow {
        try {
            emit(Resource.Loading())
            // For now, just return error since we don't have individual category API
            emit(Resource.Error("Không tìm thấy danh mục"))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Lỗi không xác định"))
        }
    }
}