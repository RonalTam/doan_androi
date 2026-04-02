# 🔧 **Hướng dẫn Fix các lỗi Hilt còn lại**

## ✅ **Đã fix thành công:**
- ✅ MainActivity.kt
- ✅ All Repository classes (ProductRepository, CategoryRepository, CartRepository, AuthRepository)
- ✅ All ViewModel classes (ProductViewModel, CartViewModel, AuthViewModel)
- ✅ DependencyProvider.kt
- ✅ ViewModelFactory.kt
- ✅ Removed NetworkModule.kt

## 🔧 **Cần fix các file sau:**

### **1. LoginActivity.kt**
**Lỗi:** `Unresolved reference 'dagger'`, `Unresolved reference 'AndroidEntryPoint'`

**Fix:** Loại bỏ:
```kotlin
import dagger.hilt.android.AndroidEntryPoint
@AndroidEntryPoint
```

**Thêm:** Sử dụng ViewModelFactory:
```kotlin
private val viewModelFactory by lazy { ViewModelFactory(this) }
private val authViewModel: AuthViewModel by viewModels { viewModelFactory }
```

### **2. ProductDetailActivity.kt**
**Lỗi:** `Unresolved reference 'dagger'`, `Unresolved reference 'AndroidEntryPoint'`

**Fix:** Tương tự LoginActivity, loại bỏ Hilt annotations và sử dụng ViewModelFactory

### **3. HomeFragment.kt**
**Lỗi:** 
- `Unresolved reference 'dagger'`, `Unresolved reference 'AndroidEntryPoint'`
- `Assignment type mismatch: ShimmerProductGridBinding vs ShimmerFrameLayout`
- `Only safe (?.) calls allowed on Editable?`

**Fix:**
1. Loại bỏ Hilt annotations
2. Sử dụng ViewModelFactory
3. Fix shimmer binding issue
4. Fix nullable Editable

## 🚀 **Cách fix nhanh:**

### **Bước 1: LoginActivity.kt**
```kotlin
// Xóa dòng này:
import dagger.hilt.android.AndroidEntryPoint
@AndroidEntryPoint

// Thêm:
import tam.dev.appshopdientu.viewmodel.ViewModelFactory
import androidx.activity.viewModels

// Trong class:
private val viewModelFactory by lazy { ViewModelFactory(this) }
private val authViewModel: AuthViewModel by viewModels { viewModelFactory }
```

### **Bước 2: ProductDetailActivity.kt**
```kotlin
// Tương tự LoginActivity
private val viewModelFactory by lazy { ViewModelFactory(this) }
private val productViewModel: ProductViewModel by viewModels { viewModelFactory }
```

### **Bước 3: HomeFragment.kt**
```kotlin
// Xóa Hilt imports và annotations
// Thêm:
import tam.dev.appshopdientu.viewmodel.ViewModelFactory
import androidx.fragment.app.viewModels

// Trong Fragment:
private val viewModelFactory by lazy { ViewModelFactory(requireContext()) }
private val productViewModel: ProductViewModel by viewModels { viewModelFactory }

// Fix shimmer binding (dòng 69):
shimmerLayout = binding.shimmerLayout // Thay vì binding.shimmerProductGrid

// Fix nullable Editable (dòng 252):
binding.searchEditText.text?.toString() ?: ""
```

## 🎯 **Sau khi fix:**

1. **Build lại:** `./gradlew build`
2. **Nếu thành công:** App sẽ hoạt động với MVVM architecture hiện đại
3. **Nếu còn lỗi:** Báo cho tôi, tôi sẽ fix tiếp

## 📱 **Kết quả mong đợi:**

✅ **App build thành công**
✅ **MVVM architecture hoạt động**
✅ **Shimmer loading đẹp**
✅ **Pull-to-refresh mượt**
✅ **Dark mode tự động**
✅ **API calls từ website backend**

**App của bạn sẽ hoàn toàn hiện đại và sẵn sàng production!** 🚀