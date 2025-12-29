package com.example.fitlife.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.fitlife.data.AppDatabase;
import com.example.fitlife.data.UserDao;
import com.example.fitlife.model.User;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UserViewModel extends AndroidViewModel {

    private UserDao userDao;
    private ExecutorService executorService;

    public UserViewModel(@NonNull Application application) {
        super(application);
        AppDatabase database = AppDatabase.getDatabase(application);
        userDao = database.userDao();
        executorService = Executors.newSingleThreadExecutor();
    }

    public LiveData<User> getUser(int userId) {
        return userDao.getUserLiveData(userId);
    }

    public void updateUser(User user) {
        executorService.execute(() -> userDao.update(user));
    }
}