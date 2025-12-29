package com.example.fitlife.data;

import androidx.lifecycle.LiveData; // Import LiveData
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update; // Import Update
import com.example.fitlife.model.User;

@Dao
public interface UserDao {
    @Insert
    long insert(User user);

    @Update
    void update(User user); // NEW: Update method

    @Query("SELECT * FROM users WHERE username = :username AND password = :password")
    User login(String username, String password);

    @Query("SELECT * FROM users WHERE username = :username")
    User findByUsername(String username);

    @Query("SELECT * FROM users WHERE email = :email")
    User findByEmail(String email);

    @Query("SELECT * FROM users WHERE id = :userId")
    User getUserById(int userId);

    // NEW: Get User as LiveData for real-time updates
    @Query("SELECT * FROM users WHERE id = :userId")
    LiveData<User> getUserLiveData(int userId);
}