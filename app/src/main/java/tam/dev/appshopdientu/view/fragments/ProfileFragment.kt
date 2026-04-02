package tam.dev.appshopdientu.view.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import tam.dev.appshopdientu.R
import tam.dev.appshopdientu.api.RetrofitClient
import tam.dev.appshopdientu.utils.TokenManager
import tam.dev.appshopdientu.view.LoginActivity
import tam.dev.appshopdientu.view.OrderHistoryActivity

class ProfileFragment : Fragment() {

    private lateinit var tokenManager: TokenManager
    private lateinit var tvUserName: TextView
    private lateinit var tvUserEmail: TextView
    private lateinit var cardOrders: MaterialCardView
    private lateinit var btnLogout: MaterialButton

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tokenManager = TokenManager(requireContext())

        // Initialize views
        tvUserName = view.findViewById(R.id.tvUserName)
        tvUserEmail = view.findViewById(R.id.tvUserEmail)
        cardOrders = view.findViewById(R.id.cardOrders)
        btnLogout = view.findViewById(R.id.btnLogout)

        // Load user info
        tvUserName.text = tokenManager.getUserName().ifEmpty { "User" }
        tvUserEmail.text = tokenManager.getUserEmail().ifEmpty { "user@thegioimuasam.com" }

        // Orders
        cardOrders.setOnClickListener {
            startActivity(Intent(requireContext(), OrderHistoryActivity::class.java))
        }

        // Logout
        btnLogout.setOnClickListener {
            tokenManager.clearAll()
            RetrofitClient.clearCookies()

            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        }
    }
}

