package com.example.employeeservicecenterpln_nusa_daya.data

import androidx.room.*

@Dao
interface UserDao {

    // ===============================
    // INSERT
    // ===============================
    @Insert
    suspend fun insert(user: User)

    // ===============================
    // LOGIN
    // ===============================
    @Query("SELECT * FROM users WHERE username = :username AND password = :password")
    suspend fun login(username: String, password: String): User?

    // ===============================
    // GET ADMIN
    // ===============================
    @Query("SELECT * FROM users WHERE role = 'admin' LIMIT 1")
    suspend fun getAdmin(): User?

    // ===============================
    // GET ALL USER (BARU - untuk ManageUser)
    // ===============================
    @Query("SELECT * FROM users ORDER BY id DESC")
    suspend fun getAllUsers(): List<User>

    // ===============================
    // GET KARYAWAN SAJA
    // ===============================
    @Query("SELECT * FROM users WHERE role = 'karyawan'")
    suspend fun getAllKaryawan(): List<User>

    // ===============================
    // DELETE BY OBJECT (BARU)
    // ===============================
    @Delete
    suspend fun delete(user: User)

    // ===============================
    // DELETE BY ID (lama, tetap dipertahankan)
    // ===============================
    @Query("DELETE FROM users WHERE id = :id")
    suspend fun deleteUser(id: Int)

    // ===============================
    // GET BY USERNAME
    // ===============================
    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getByUsername(username: String): User?
}
