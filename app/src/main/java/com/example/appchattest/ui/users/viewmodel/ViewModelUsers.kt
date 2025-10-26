package com.example.appchattest.ui.users.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appchattest.retrofit.repository.UsersRepository
import com.example.appchattest.ui.chat.model.Message
import com.example.appchattest.ui.users.model.Account
import com.example.appchattest.ui.users.model.UsersResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ViewModelUsers(private val repository: UsersRepository) : ViewModel() {
    private val _listUsers = MutableLiveData<UsersResponse>()
    val listUsers: LiveData<UsersResponse> get() = _listUsers

    private val _listMessagesReceiver = MutableLiveData<MutableMap<String, MutableList<Message>>>()
    val listMessagesReceiver: LiveData<MutableMap<String, MutableList<Message>>> get() = _listMessagesReceiver

    private val _user = MutableLiveData<Account>()
    val user: LiveData<Account> get() = _user

    fun loadListUsers(token: String) {
        //có thể dùng post để nó tự async từ IO sang main
        viewModelScope.launch(Dispatchers.IO) {
            val users = repository.getAllUsers(token)
            //_listUsers.postValue(users)
            withContext(Dispatchers.Main) {
                _listUsers.value = users
            }
        }
    }

    fun preLoadAllMessages(currentUserId: String, tokenAuth: String, userList: List<Account>) {
        viewModelScope.launch(Dispatchers.IO) {
            val allMessages = mutableMapOf<String, MutableList<Message>>()

            coroutineScope {
                val deferreds = userList.map { friend ->
                    async {
                        val messages =
                            repository.getMessage(currentUserId, friend.fullName, tokenAuth)
                        friend.fullName to messages.toMutableList()
                    }
                }

                //sau khi xong het
                val results = deferreds.awaitAll()

                //gom lai
                results.forEach { (id, messages) ->
                    allMessages[id] = messages
                }
            }

            withContext(Dispatchers.Main) {
                _listMessagesReceiver.value = allMessages
            }
        }
    }

    fun selectNewUser(account: Account) {
        _user.value = account
    }
}