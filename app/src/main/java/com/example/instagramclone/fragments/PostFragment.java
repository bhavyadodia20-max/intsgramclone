package com.example.instagramclone.fragments;

import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.databinding.FragmentPostBinding;
import com.example.instagramclone.models.Post;
import com.example.instagramclone.viewmodels.PostViewModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.UUID;

public class PostFragment extends Fragment {
    private FragmentPostBinding binding;
    private PostViewModel postViewModel;
    private Uri imageUri;

    private final ActivityResultLauncher<String> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    imageUri = uri;
                    Glide.with(this).load(imageUri).into(binding.imageToUpload);
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPostBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        postViewModel = new ViewModelProvider(this).get(PostViewModel.class);
        binding.imageToUpload.setOnClickListener(v -> imagePickerLauncher.launch("image/*"));
        binding.postBtn.setOnClickListener(v -> uploadPost());
    }

    private void uploadPost() {
        if (imageUri == null) {
            Toast.makeText(getContext(), "Please select an image first", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.postBtn.setEnabled(false);

        String postId = UUID.randomUUID().toString();
        StorageReference storageRef = FirebaseStorage.getInstance().getReference().child("posts/" + postId + ".jpg");

        // Try real upload first
        storageRef.putFile(imageUri)
            .addOnSuccessListener(taskSnapshot -> {
                storageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                    savePostToFirestore(postId, uri.toString());
                });
            })
            .addOnFailureListener(e -> {
                Log.e("PostFragment", "Upload failed", e);
                // EASY WAY: If Storage fails (Free Plan/Rules), use a sample image instead
                Toast.makeText(getContext(), "Storage error. Using test image.", Toast.LENGTH_SHORT).show();
                savePostToFirestore(postId, "https://images.unsplash.com/photo-1511367461989-f85a21fda167?w=500");
            });
    }

    private void savePostToFirestore(String postId, String imageUrl) {
        String caption = binding.caption.getText().toString();
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        long timestamp = System.currentTimeMillis();

        Post post = new Post(postId, userId, imageUrl, caption, timestamp);
        postViewModel.uploadPost(post);
        
        if (binding != null) {
            binding.progressBar.setVisibility(View.GONE);
            Toast.makeText(getContext(), "Post Shared successfully!", Toast.LENGTH_SHORT).show();
            
            if (isAdded()) {
                getActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new HomeFragment())
                        .commit();
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
