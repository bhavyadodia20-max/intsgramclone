package com.example.myapplication.viewmodels;

import android.util.Log;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.myapplication.models.Post;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.List;

public class PostViewModel extends ViewModel {
    private FirebaseFirestore db;
    private MutableLiveData<List<Post>> postsLiveData;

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
                .addOnFailureListener(e -> Log.e("PostViewModel", "Error fetching posts: " + e.getMessage()));
    }

    public LiveData<List<Post>> getPostsLiveData() {
        return postsLiveData;
    }

    public void uploadPost(Post post) {
        db.collection("Posts").document(post.getPostId()).set(post)
                .addOnSuccessListener(aVoid -> Log.d("PostViewModel", "Post successfully uploaded to Firestore!"))
                .addOnFailureListener(e -> Log.e("PostViewModel", "Error uploading post to Firestore: " + e.getMessage()));
    }
}
