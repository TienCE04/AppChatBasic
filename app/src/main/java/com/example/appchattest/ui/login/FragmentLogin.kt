package com.example.appchattest.ui.login

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.appchattest.R
import com.example.appchattest.databinding.FragmentLoginBinding
import com.example.appchattest.retrofit.ApiServer
import com.example.appchattest.retrofit.RetrofitInstance
import com.example.appchattest.utils.CheckInfoAccount
import kotlinx.coroutines.launch
import androidx.core.content.edit
import androidx.fragment.app.setFragmentResultListener
import androidx.navigation.fragment.findNavController
import com.example.appchattest.ui.users.model.InfoLogIn

object NickName {
    lateinit var nickname: String
}

class FragmentLogin : Fragment(), View.OnClickListener {
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private lateinit var emailSharedPre: SharedPreferences
    private lateinit var token: SharedPreferences
    private lateinit var api: ApiServer

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //api
        api = RetrofitInstance.api
        emailSharedPre = requireContext().getSharedPreferences("Account", Context.MODE_PRIVATE)
        val emailPre = emailSharedPre
            .getString("email", "").toString()
        token = requireContext().getSharedPreferences("Token", Context.MODE_PRIVATE)
        binding.eMail.setText(emailPre)
        setFragmentResultListener("result_key") { requestKey, bundle ->
            val email = bundle.getString("email")
            val password = bundle.getString("password")
            binding.eMail.setText(email)
            binding.passWord.setText(password)
        }
        initListener()
    }

    private fun initListener() {
        binding.login.setOnClickListener(this)
        binding.signUp.setOnClickListener(this)
    }

    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.login -> {
                val email = binding.eMail.text.toString()
                val password = binding.passWord.text.toString()
                if (CheckInfoAccount().infoLogin(email, password)) {
                    //xử lý bất đồng bộ gắn với fragment
                    //retrofit tự động xử lý coroutine chuyển IO sang main
                    lifecycleScope.launch {
                        val response = api.loginAccount(InfoLogIn(email, password))
                        if (!response.isSuccessful) {
                            Toast.makeText(
                                requireContext(),
                                "${response.errorBody()?.string()}",
                                Toast.LENGTH_SHORT
                            ).show()
                            Log.d("DEBUG", "${response.errorBody()?.string()}")
                        } else {
                            token.edit() { putString("token", "${response.body()?.token}") }
                            emailSharedPre.edit { putString("email", email) }
                            Log.d("DEBUG", "${response.body()?.token}")
                            NickName.nickname = response.body()?.fullName.toString()
                            findNavController().navigate(R.id.action_loginFragment_to_homeFragment)
                        }
                    }
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Vui lòng nhập đủ thông tin!",
                        Toast.LENGTH_SHORT
                    ).show()
                    binding.eMail.requestFocus()
                }
            }

            R.id.signUp -> {
                findNavController().navigate(R.id.action_loginFragment_to_signupFragment)
            }
        }
    }
}