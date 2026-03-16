package com.example.instagramclone.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.instagramclone.models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class AuthViewModel extends AndroidViewModel {
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private MutableLiveData<FirebaseUser> userLiveData;
    private MutableLiveData<Boolean> loggedOutLiveData;
    private MutableLiveData<String> errorLiveData;

    public AuthViewModel(@NonNull Application application) {
        super(application);
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        userLiveData = new MutableLiveData<>();
        loggedOutLiveData = new MutableLiveData<>();
        errorLiveData = new MutableLiveData<>();

        if (auth.getCurrentUser() != null) {
            userLiveData.postValue(auth.getCurrentUser());
            loggedOutLiveData.postValue(false);
        }
    }

    public void login(String email, String password) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        userLiveData.postValue(auth.getCurrentUser());
                    } else {
                        errorLiveData.postValue(task.getException().getMessage());
                    }
                });
    }

    public void register(String email, String password, String username, String fullname, String profileImageUrl) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String userId = auth.getCurrentUser().getUid();
                        User user = new User(userId, email, username, fullname);
                        if (profileImageUrl != null) {
                            user.setProfileImageUrl(profileImageUrl);
                        }
                        db.collection("Users").document(userId).set(user)
                                .addOnCompleteListener(dbTask -> {
                                    if (dbTask.isSuccessful()) {
                                        userLiveData.postValue(auth.getCurrentUser());
                                    } else {
                                        errorLiveData.postValue(dbTask.getException().getMessage());
                                    }
                                });
                    } else {
                        errorLiveData.postValue(task.getException().getMessage());
                    }
                });
    }

    public void logOut() {
        auth.signOut();
        loggedOutLiveData.postValue(true);
        userLiveData.postValue(null);
    }

    public LiveData<FirebaseUser> getUserLiveData() {
        return userLiveData;
    }

    public LiveData<Boolean> getLoggedOutLiveData() {
        return loggedOutLiveData;
    }

    public LiveData<String> getErrorLiveData() {
        return errorLiveData;
    }
}
