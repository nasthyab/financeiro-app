package br.com.myapplication.data.repository

import br.com.myapplication.data.model.User

class UserRepository {
    private val users = mutableListOf<User>()

    private fun onlyNumbers(text: String): String {
        return text.filter { character -> character.isDigit() }
    }

    fun isCpfAlreadyRegistered(cpf: String): Boolean{
        val cpf_valid = onlyNumbers(cpf)

        for(user in users){
            if(user.cpf == cpf_valid){
                return true
            }
        }
        return false
    }

    fun isUsernameRegistered(username: String): Boolean{
        val username_valid = username.trim()

        for(user in users){
            if(user.username.equals(username_valid, ignoreCase = true)){
                return true
            }
        }
        return false
    }

    fun saveUser(user: User){
        val user_valid = user.copy(
            cpf = onlyNumbers(user.cpf),
            username = user.username.trim()
        )
        users.add(user_valid)
    }

    fun authenticate(cpf:String, password : String): Boolean{
        val cpf_valid = onlyNumbers(cpf)

        for(user in users){
            val same_cpf = (user.cpf == cpf_valid)
            val same_password = (user.password == password)

            if(same_cpf && same_password){
                return true
            }
        }
        return false
    }

    fun clear(){
        users.clear()
    }
}