package com.example.myapplication.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.myapplication.databinding.FragmentSearchBinding;
import com.example.myapplication.adapters.UserAdapter;
import com.example.myapplication.models.User;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class SearchFragment extends Fragment {
    private FragmentSearchBinding binding;
    private UserAdapter userAdapter;
    private List<User> userList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSearchBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        userList = new ArrayList<>();
        userAdapter = new UserAdapter(getContext(), userList);
        
        binding.searchResultsRv.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.searchResultsRv.setAdapter(userAdapter);

        binding.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                searchUsers(query.toLowerCase());
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                searchUsers(newText.toLowerCase());
                return true;
            }
        });
    }

    private void searchUsers(String s) {
        if (s.isEmpty()) {
            userList.clear();
            userAdapter.notifyDataSetChanged();
            return;
        }

        Query query = FirebaseFirestore.getInstance().collection("Users")
                .orderBy("username")
                .startAt(s)
                .endAt(s + "\uf8ff");

        query.get().addOnSuccessListener(queryDocumentSnapshots -> {
            userList.clear();
            for (var doc : queryDocumentSnapshots) {
                User user = doc.toObject(User.class);
                userList.add(user);
            }
            userAdapter.notifyDataSetChanged();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
