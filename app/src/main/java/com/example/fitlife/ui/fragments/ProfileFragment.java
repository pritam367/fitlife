package com.example.fitlife.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.fitlife.R;
import com.example.fitlife.ui.EditProfileActivity;
import com.example.fitlife.ui.HomeActivity;
import com.example.fitlife.utils.SessionManager;
import com.example.fitlife.viewmodel.UserViewModel;

public class ProfileFragment extends Fragment {

    private TextView tvUsername, tvEmail, tvUserType;
    private ImageView ivProfile;
    private Button btnLogout, btnEditProfile;
    private SessionManager sessionManager;
    private UserViewModel userViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        sessionManager = new SessionManager(requireContext());
        int userId = sessionManager.getUserId();

        initViews(view);

        // Setup ViewModel to observe User changes
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);
        if (userId != -1) {
            userViewModel.getUser(userId).observe(getViewLifecycleOwner(), user -> {
                if (user != null) {
                    tvUsername.setText(user.getUsername());
                    tvEmail.setText(user.getEmail());
                    tvUserType.setText("Registered User");

                    // Load Profile Image
                    if (user.getProfileImage() != null) {
                        Glide.with(this)
                                .load(user.getProfileImage())
                                .placeholder(R.drawable.ic_profile)
                                .into(ivProfile);
                    }
                }
            });
        } else {
            // Guest Mode
            tvUsername.setText("Guest User");
            tvEmail.setText("No email");
            tvUserType.setText("Guest");
            btnEditProfile.setEnabled(false); // Disable editing for guests
        }

        setupListeners();

        return view;
    }

    private void initViews(View view) {
        tvUsername = view.findViewById(R.id.tvUsername);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvUserType = view.findViewById(R.id.tvUserType);
        ivProfile = view.findViewById(R.id.ivProfile); // Ensure ID matches XML
        btnLogout = view.findViewById(R.id.btnLogout);
        btnEditProfile = view.findViewById(R.id.btnEditProfile);
    }

    private void setupListeners() {
        btnLogout.setOnClickListener(v -> {
            sessionManager.logoutUser();
            Intent intent = new Intent(getActivity(), HomeActivity.class);
            startActivity(intent);
            if (getActivity() != null) getActivity().finishAffinity();
        });

        btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), EditProfileActivity.class);
            startActivity(intent);
        });
    }
}