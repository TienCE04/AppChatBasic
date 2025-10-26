package com.example.appchattest.ui.signup

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResult
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.appchattest.R
import com.example.appchattest.databinding.FragmentSignupBinding
import com.example.appchattest.retrofit.ApiServer
import com.example.appchattest.retrofit.RetrofitInstance
import com.example.appchattest.ui.users.model.InfoSignUp
import com.example.appchattest.utils.CheckInfoAccount
import kotlinx.coroutines.launch

class FragmentSignUp : Fragment(), View.OnClickListener {
    private var _binding: FragmentSignupBinding? = null
    private val binding get() = _binding!!
    private lateinit var api: ApiServer
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentSignupBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //api
        api = RetrofitInstance.api
        initListener()
    }

    private fun initListener() {
        binding.SignUp.setOnClickListener(this)
        binding.backtologin.setOnClickListener(this)
    }

    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.SignUp -> {
                val name = binding.name.text.toString()
                if (name != "") {
                    val email = binding.eMail.text.toString()
                    val password = binding.passWord.text.toString()
                    if (CheckInfoAccount().infoLogin(email, password)) {
                        val passConfirm = binding.confirmpass.text.toString()
                        if (password == passConfirm) {
                            lifecycleScope.launch {
                                val response =
                                    api.registerAccount(InfoSignUp(name, email, password))
                                if (response.isSuccessful) {
                                    val bundle = Bundle().apply {
                                        putString("email", email)
                                        putString("password", password)
                                    }
                                    setFragmentResult("result_key", bundle)
                                    findNavController().popBackStack()
                                } else {
                                    Toast.makeText(
                                        requireContext(),
                                        "${response.errorBody()?.toString()}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    Log.d("DEBUG", "${response.errorBody()?.toString()}")
                                }
                            }
                        } else {
                            Toast.makeText(
                                requireContext(),
                                "Mật khẩu xác nhận không khớp!",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } else {
                        Toast.makeText(
                            requireContext(),
                            "Vui lòng nhập đây đủ thông tin!",
                            Toast.LENGTH_SHORT
                        ).show()
                        binding.eMail.requestFocus()
                    }
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Vui lòng nhập tên của bạn",
                        Toast.LENGTH_SHORT
                    ).show()
                    binding.name.requestFocus()
                }
            }

            R.id.backtologin -> {
                findNavController().popBackStack()
            }
        }
    }
}