package com.example.myapplication.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.myapplication.databinding.FragmentHomeBinding;
import com.example.myapplication.LoginActivity;
import com.example.myapplication.adapters.PostAdapter;
import com.example.myapplication.models.Post;
import com.example.myapplication.viewmodels.AuthViewModel;
import com.example.myapplication.viewmodels.PostViewModel;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {
    private FragmentHomeBinding binding;
    private PostViewModel postViewModel;
    private AuthViewModel authViewModel;
    private PostAdapter postAdapter;
    private List<Post> postList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        postViewModel = new ViewModelProvider(this).get(PostViewModel.class);

        postList = new ArrayList<>();
        postAdapter = new PostAdapter(getContext(), postList);
        
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerView.setAdapter(postAdapter);

        // Logout logic
        binding.logoutBtn.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        binding.swipeRefresh.setOnRefreshListener(() -> {
            postViewModel.fetchPosts();
        });

        postViewModel.getPostsLiveData().observe(getViewLifecycleOwner(), posts -> {
            binding.swipeRefresh.setRefreshing(false);
            if (posts != null) {
                postList.clear();
                postList.addAll(posts);
                postAdapter.notifyDataSetChanged();
            }
        });

        binding.swipeRefresh.setRefreshing(true);
        postViewModel.fetchPosts();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
