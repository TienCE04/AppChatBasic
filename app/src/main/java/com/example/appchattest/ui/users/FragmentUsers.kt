package com.example.appchattest.ui.users

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.appchattest.R
import com.example.appchattest.databinding.FragmentListUsersBinding
import com.example.appchattest.retrofit.RetrofitInstance
import com.example.appchattest.retrofit.repository.UsersRepository
import com.example.appchattest.ui.login.NickName
import com.example.appchattest.ui.users.adapter.AdapterUsers
import com.example.appchattest.ui.users.model.Account
import com.example.appchattest.ui.users.viewmodel.ViewModelUsers
import kotlinx.coroutines.launch

class FragmentUsers : Fragment() {

    private var _binding: FragmentListUsersBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapterUsers: AdapterUsers
    private var listUsers: List<Account> = listOf()
    private lateinit var rcvListUsers: RecyclerView
    private lateinit var viewModelUsers: ViewModelUsers
    private lateinit var tokenAuth: String

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentListUsersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //lấy token
        tokenAuth = requireContext().getSharedPreferences("Token", Context.MODE_PRIVATE)
            .getString("token", "").toString()
        initViewModel()
        fetchDataFromApi()
        initAdapter()
    }

    private fun initViewModel() {
        val repository = UsersRepository(RetrofitInstance.api)
        viewModelUsers =
            ViewModelProvider(requireParentFragment(), object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    @Suppress("UNCHECKED_CAST")
                    return ViewModelUsers(repository) as T
                }
            })[ViewModelUsers::class.java]

        viewModelUsers.listUsers.observe(viewLifecycleOwner) { listU ->
            listUsers = listU.users
            viewModelUsers.preLoadAllMessages(NickName.nickname, tokenAuth, listUsers)
            initAdapter()
        }

    }

    private fun fetchDataFromApi() {
        lifecycleScope.launch {
            viewModelUsers.loadListUsers(tokenAuth)
            if (viewModelUsers.listUsers.value != null) {
                listUsers = viewModelUsers.listUsers.value?.users ?: listOf()
            } else {
                Log.d("listUsers", listUsers.size.toString())
            }


        }
    }

    private fun initAdapter() {
        rcvListUsers = binding.rcvListUsers
        //callback
        //tạo hàm đẩy vào trong adapter khi setOnClick lắng nghe chạy hàm đó vì đc gán tham chiếu
        adapterUsers = AdapterUsers(listUsers) { user ->
            viewModelUsers.selectNewUser(user)
            findNavController().navigate(R.id.action_usersFragment_to_chatFragment)
        }
        rcvListUsers.adapter = adapterUsers
        rcvListUsers.layoutManager = LinearLayoutManager(requireContext())
    }
}