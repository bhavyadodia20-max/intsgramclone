package com.example.instagramclone.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.databinding.ItemPostBinding;
import com.example.instagramclone.models.Post;
import com.example.instagramclone.models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class PostAdapter extends RecyclerView.Adapter<PostAdapter.PostViewHolder> {
    private Context context;
    private List<Post> postList;
    private String currentUserId;

    public PostAdapter(Context context, List<Post> postList) {
        this.context = context;
        this.postList = postList;
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            this.currentUserId = user.getUid();
        }
    }

    @NonNull
    @Override
    public PostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPostBinding binding = ItemPostBinding.inflate(LayoutInflater.from(context), parent, false);
        return new PostViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PostViewHolder holder, int position) {
        Post post = postList.get(position);
        holder.binding.caption.setText(post.getCaption());
        holder.binding.likes.setText(post.getLikesCount() + " likes");

        Glide.with(context).load(post.getImageUrl()).into(holder.binding.postImage);

        // Fetch User Info
        FirebaseFirestore.getInstance().collection("Users").document(post.getUserId())
                .get().addOnSuccessListener(documentSnapshot -> {
                    User user = documentSnapshot.toObject(User.class);
                    if (user != null && holder.binding != null) {
                        holder.binding.username.setText(user.getUsername());
                        if (user.getProfileImageUrl() != null && !user.getProfileImageUrl().isEmpty()) {
                            Glide.with(context).load(user.getProfileImageUrl()).into(holder.binding.profileImage);
                        } else {
                            holder.binding.profileImage.setImageResource(R.drawable.default_profile);
                        }
                    }
                });

        // Like Functionality
        holder.binding.like.setTag("like"); // Set default tag to avoid NullPointerException
        if (currentUserId != null) {
            isLiked(post.getPostId(), holder);
        }
        
        holder.binding.like.setOnClickListener(v -> {
            if (currentUserId == null) {
                Toast.makeText(context, "Please login to like", Toast.LENGTH_SHORT).show();
                return;
            }

            if ("like".equals(holder.binding.like.getTag())) {
                FirebaseFirestore.getInstance().collection("Likes")
                        .document(post.getPostId())
                        .collection("Users")
                        .document(currentUserId)
                        .set(new java.util.HashMap<>())
                        .addOnSuccessListener(aVoid -> {
                             FirebaseFirestore.getInstance().collection("Posts")
                                     .document(post.getPostId())
                                     .update("likesCount", FieldValue.increment(1));
                        });
            } else {
                FirebaseFirestore.getInstance().collection("Likes")
                        .document(post.getPostId())
                        .collection("Users")
                        .document(currentUserId)
                        .delete()
                        .addOnSuccessListener(aVoid -> {
                            FirebaseFirestore.getInstance().collection("Posts")
                                    .document(post.getPostId())
                                    .update("likesCount", FieldValue.increment(-1));
                        });
            }
        });

        // More Options
        holder.binding.moreOptions.setOnClickListener(v -> {
             Toast.makeText(context, "Options clicked", Toast.LENGTH_SHORT).show();
        });
    }

    private void isLiked(String postId, PostViewHolder holder) {
        if (currentUserId == null) return;

        FirebaseFirestore.getInstance().collection("Likes")
                .document(postId)
                .collection("Users")
                .document(currentUserId)
                .addSnapshotListener((value, error) -> {
                    if (holder.binding == null) return;
                    if (value != null && value.exists()) {
                        holder.binding.like.setImageResource(R.drawable.ic_heart);
                        holder.binding.like.setTag("liked");
                    } else {
                        holder.binding.like.setImageResource(R.drawable.ic_heart_outline);
                        holder.binding.like.setTag("like");
                    }
                });
    }

    @Override
    public int getItemCount() {
        return postList.size();
    }

    public static class PostViewHolder extends RecyclerView.ViewHolder {
        ItemPostBinding binding;
        public PostViewHolder(ItemPostBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
