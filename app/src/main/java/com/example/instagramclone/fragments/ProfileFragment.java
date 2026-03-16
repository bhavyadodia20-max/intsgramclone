package com.example.instagramclone.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.bumptech.glide.Glide;
import com.example.instagramclone.LoginActivity;
import com.example.instagramclone.adapters.PostAdapter;
import com.example.myapplication.R;
import com.example.myapplication.databinding.FragmentProfileBinding;
import com.example.instagramclone.models.Post;
import com.example.instagramclone.models.User;
import com.example.instagramclone.viewmodels.AuthViewModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class ProfileFragment extends Fragment {
    private FragmentProfileBinding binding;
    private AuthViewModel authViewModel;
    private PostAdapter postAdapter;
    private List<Post> userPosts;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        authViewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);

        userPosts = new ArrayList<>();
        // Note: You might want a different adapter for Grid view, but using PostAdapter for now
        postAdapter = new PostAdapter(getContext(), userPosts);
        binding.profilePostsRv.setLayoutManager(new GridLayoutManager(getContext(), 3));
        binding.profilePostsRv.setAdapter(postAdapter);

        loadUserProfile();
        loadUserPosts();

        binding.logoutBtn.setOnClickListener(v -> {
            authViewModel.logOut();
            startActivity(new Intent(getActivity(), LoginActivity.class));
            getActivity().finish();
        });
    }

    private void loadUserProfile() {
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore.getInstance().collection("Users").document(currentUserId)
                .get().addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        User user = documentSnapshot.toObject(User.class);
                        if (user != null) {
                            binding.profileUsername.setText(user.getUsername());
                            binding.fullname.setText(user.getFullname());
                            binding.bio.setText(user.getBio() != null ? user.getBio() : "No bio yet.");
                            
                            binding.followersCount.setText(String.valueOf(user.getFollowersCount()));
                            binding.followingCount.setText(String.valueOf(user.getFollowingCount()));

                            if (user.getProfileImageUrl() != null && !user.getProfileImageUrl().isEmpty()) {
                                if (isAdded() && getContext() != null) {
                                    Glide.with(this).load(user.getProfileImageUrl()).into(binding.profileImage);
                                }
                            }
                        }
                    }
                });
    }

    private void loadUserPosts() {
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore.getInstance().collection("Posts")
                .whereEqualTo("userId", currentUserId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Post> posts = queryDocumentSnapshots.toObjects(Post.class);
                    userPosts.clear();
                    userPosts.addAll(posts);
                    postAdapter.notifyDataSetChanged();
                    
                    binding.postsCount.setText(String.valueOf(userPosts.size()));
                })
                .addOnFailureListener(e -> Log.e("ProfileFragment", "Error loading posts", e));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
