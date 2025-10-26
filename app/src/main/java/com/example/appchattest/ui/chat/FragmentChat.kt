package com.example.appchattest.ui.chat

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.appchattest.R
import com.example.appchattest.databinding.FragmentChatBinding
import com.example.appchattest.retrofit.RetrofitInstance
import com.example.appchattest.retrofit.repository.UsersRepository
import com.example.appchattest.retrofit.socket.ChatSocket
import com.example.appchattest.ui.chat.adapter.AdapterMessage
import com.example.appchattest.ui.chat.model.Message
import com.example.appchattest.ui.chat.viewmodel.ChatViewModel
import com.example.appchattest.ui.chat.viewmodel.ChatViewModelFactory
import com.example.appchattest.ui.login.NickName
import com.example.appchattest.ui.users.viewmodel.ViewModelUsers
import kotlinx.coroutines.launch

class FragmentChat : Fragment(), View.OnClickListener {
    private var _binding: FragmentChatBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModelUsers: ViewModelUsers
    private lateinit var adapterMessage: AdapterMessage
    private var listMessage: MutableList<Message> = mutableListOf()
    private lateinit var recyclerMessages: RecyclerView
    private lateinit var receiver: String
    private lateinit var viewModelChat: ChatViewModel
    private var tokenAuth = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentChatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //lay token
        tokenAuth =
            requireContext().getSharedPreferences("Token", Context.MODE_PRIVATE)
                .getString("token", "").toString()
        viewModelChat =
            ChatViewModelFactory(ChatSocket(tokenAuth)).create(ChatViewModel::class.java)

        initViewModel()
        initAdapter()
        initListener()

        receiver = viewModelUsers.user.value?.fullName.toString()

        getHistoryMessage()
        //load dữ liệu từ server lấy đoạn chat khi mới vào
        viewModelChat.messages.observe(viewLifecycleOwner) { list ->
            val newMessage = list.lastOrNull() ?: return@observe
            listMessage.add(newMessage)
            viewModelChat.addMessage(newMessage)
            adapterMessage.notifyItemInserted(listMessage.size - 1)
            recyclerMessages.smoothScrollToPosition(listMessage.size - 1)
        }

        binding.tvName.text = receiver

        viewModelChat.connect(receiver)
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


    }

    private fun initAdapter() {
        adapterMessage = AdapterMessage(NickName.nickname, listMessage)
        recyclerMessages = binding.rcvChat
        recyclerMessages.layoutManager = LinearLayoutManager(requireContext())
        recyclerMessages.adapter = adapterMessage
    }

    private fun initListener() {
        binding.imgSend.setOnClickListener(this)
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun getHistoryMessage() {
        //xử lý
        val messages = viewModelUsers.listMessagesReceiver.value?.get(receiver) ?: mutableListOf()
        Log.d("getHistoryMessage", "${messages.size}")
        listMessage.addAll(messages)

        adapterMessage.notifyDataSetChanged()
        recyclerMessages.scrollToPosition(listMessage.size - 1)
    }


    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.img_send -> {
                Log.d("FRAGMENTCHAT", "error")
                val text = binding.edtText.text.toString()
                if (text.isNotBlank()) {
                    viewModelChat.sendMessage(receiver, text)
                    binding.edtText.text.clear()
                }
            }
        }
    }
}