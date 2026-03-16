package com.example.instagramclone.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.instagramclone.models.Post;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.List;

public class PostViewModel extends ViewModel {
    private FirebaseFirestore db;
    private MutableLiveData<List<Post>> postsLiveData;
    private MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    public PostViewModel() {
        db = FirebaseFirestore.getInstance();
        postsLiveData = new MutableLiveData<>();
    }

    public void fetchPosts() {
        db.collection("Posts")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Post> posts = queryDocumentSnapshots.toObjects(Post.class);
                    postsLiveData.postValue(posts);
                })
                .addOnFailureListener(e -> {
                    errorLiveData.postValue(e.getMessage());
                });
    }

    public LiveData<List<Post>> getPostsLiveData() {
        return postsLiveData;
    }

    public LiveData<String> getErrorLiveData() {
        return errorLiveData;
    }

    public void uploadPost(Post post) {
        db.collection("Posts").document(post.getPostId()).set(post)
                .addOnFailureListener(e -> errorLiveData.postValue(e.getMessage()));
    }

    public void uploadPost(Post post, com.google.android.gms.tasks.OnCompleteListener<Void> listener) {
        db.collection("Posts").document(post.getPostId()).set(post).addOnCompleteListener(listener);
    }
}
