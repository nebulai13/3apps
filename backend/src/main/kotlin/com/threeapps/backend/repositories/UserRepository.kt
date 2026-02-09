package com.threeapps.backend.repositories

import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import com.threeapps.backend.models.Users
import com.threeapps.backend.models.User
import java.security.MessageDigest

class UserRepository {
    fun createUser(id: String, email: String, password: String, name: String?): User {
        val passwordHash = hashPassword(password)
        
        transaction {
            Users.insert {
                it[Users.id] = id
                it[Users.email] = email
                it[Users.passwordHash] = passwordHash
                it[Users.name] = name
            }
        }
        
        return User(id, email, passwordHash, name)
    }
    
    fun findByEmail(email: String): User? {
        return transaction {
            Users.selectAll().where { Users.email eq email }
                .map { 
                    User(
                        id = it[Users.id],
                        email = it[Users.email],
                        passwordHash = it[Users.passwordHash],
                        name = it[Users.name]
                    )
                }
                .firstOrNull()
        }
    }
    
    fun findById(id: String): User? {
        return transaction {
            Users.selectAll().where { Users.id eq id }
                .map { 
                    User(
                        id = it[Users.id],
                        email = it[Users.email],
                        passwordHash = it[Users.passwordHash],
                        name = it[Users.name]
                    )
                }
                .firstOrNull()
        }
    }
    
    fun verifyPassword(password: String, hash: String): Boolean {
        return hashPassword(password) == hash
    }
    
    private fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
