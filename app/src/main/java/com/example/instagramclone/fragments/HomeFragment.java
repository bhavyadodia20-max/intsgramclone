package com.example.instagramclone.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.instagramclone.adapters.PostAdapter;
import com.example.myapplication.databinding.FragmentHomeBinding;
import com.example.instagramclone.models.Post;
import com.example.instagramclone.viewmodels.PostViewModel;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {
    private FragmentHomeBinding binding;
    private PostViewModel postViewModel;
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

        postList = new ArrayList<>();
        postAdapter = new PostAdapter(getContext(), postList);
        
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerView.setAdapter(postAdapter);

        postViewModel = new ViewModelProvider(this).get(PostViewModel.class);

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

        postViewModel.getErrorLiveData().observe(getViewLifecycleOwner(), error -> {
            binding.swipeRefresh.setRefreshing(false);
            if (error != null) {
                Toast.makeText(getContext(), "Error: " + error, Toast.LENGTH_LONG).show();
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
