package com.ptithcm.tiki_app.ui.account;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import com.ptithcm.tiki_app.R;
import com.ptithcm.tiki_app.databinding.FragmentAccountBinding;
import com.ptithcm.tiki_app.ui.login.LoginActivity;
import com.ptithcm.tiki_app.ui.orders.OrdersActivity;
import com.ptithcm.tiki_app.utils.AuthPrefs;
import com.ptithcm.tiki_app.utils.Logger;

/**
 * AccountFragment - PHIÊN BẢN CẬP NHẬT
 *
 * ĐÃ THÊM SO VỚI BẢN CŨ:
 * - btnEditProfile  → mở UpdateProfileActivity
 * - btnChangePassword → mở ChangePasswordActivity
 * - Hiển thị số điện thoại (nếu có)
 *
 * HƯỚNG DẪN: Thay thế toàn bộ file
 *   app/src/main/java/com/ptithcm/tiki_app/ui/account/AccountFragment.java
 *
 * SAU ĐÓ: Thêm vào fragment_account.xml các nút:
 *   android:id="@+id/btn_edit_profile"   → "Chỉnh sửa thông tin"
 *   android:id="@+id/btn_change_password" → "Đổi mật khẩu"
 *   android:id="@+id/tv_user_phone"      → hiển thị SĐT
 */
public class AccountFragment extends Fragment {
    private FragmentAccountBinding binding;
    private AuthPrefs authPrefs;
    private static final String TAG = "AccountFragment";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentAccountBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authPrefs = new AuthPrefs(getContext());
        updateUI();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Làm mới UI sau khi quay về từ UpdateProfileActivity
        updateUI();
    }

    private void updateUI() {
        if (authPrefs.isLoggedIn()) {
            binding.layoutLoggedIn.setVisibility(View.VISIBLE);
            binding.layoutLoggedOut.setVisibility(View.GONE);

            String name = authPrefs.getUserName();
            String email = authPrefs.getUserEmail();
            String phone = authPrefs.getUserPhone();

            String firstLetter = name != null && !name.isEmpty()
                ? String.valueOf(name.charAt(0)).toUpperCase() : "U";

            binding.tvUserName.setText(name != null ? name : "Người dùng");
            binding.tvUserEmail.setText(email != null ? email : "");

            // [MỚI] Hiển thị SĐT nếu có - use safe lookup in case layout wasn't updated
            View root = binding.getRoot();
            int tvPhoneId = getResources().getIdentifier("tv_user_phone", "id", requireContext().getPackageName());
            if (tvPhoneId != 0) {
                View tvPhone = root.findViewById(tvPhoneId);
                if (tvPhone instanceof android.widget.TextView) {
                    android.widget.TextView tv = (android.widget.TextView) tvPhone;
                    tv.setVisibility(phone != null && !phone.isEmpty() ? View.VISIBLE : View.GONE);
                    if (phone != null) tv.setText("SĐT: " + phone);
                }
            }

            binding.tvAvatarLetter.setText(firstLetter);

            // Xem đơn hàng
            binding.btnOrders.setOnClickListener(v ->
                startActivity(new Intent(getContext(), OrdersActivity.class)));

            // [MỚI] Chỉnh sửa thông tin / Đổi mật khẩu — safe lookup
            int btnEditId = getResources().getIdentifier("btn_edit_profile", "id", requireContext().getPackageName());
            if (btnEditId != 0) {
                View btnEdit = root.findViewById(btnEditId);
                if (btnEdit != null) btnEdit.setOnClickListener(v ->
                    startActivity(new Intent(getContext(), UpdateProfileActivity.class)));
            }

            int btnChangeId = getResources().getIdentifier("btn_change_password", "id", requireContext().getPackageName());
            if (btnChangeId != 0) {
                View btnChange = root.findViewById(btnChangeId);
                if (btnChange != null) btnChange.setOnClickListener(v ->
                    startActivity(new Intent(getContext(), ChangePasswordActivity.class)));
            }

            // Đăng xuất
            binding.btnLogout.setOnClickListener(v ->
                new AlertDialog.Builder(requireContext())
                    .setTitle("Đăng xuất")
                    .setMessage("Bạn có chắc muốn đăng xuất không?")
                    .setPositiveButton("Đăng xuất", (dialog, which) -> {
                        authPrefs.clear();
                        Toast.makeText(getContext(),
                            getString(R.string.success_logout), Toast.LENGTH_SHORT).show();
                        updateUI();
                    })
                    .setNegativeButton("Hủy", null)
                    .show());

        } else {
            binding.layoutLoggedIn.setVisibility(View.GONE);
            binding.layoutLoggedOut.setVisibility(View.VISIBLE);
            binding.btnGoLogin.setOnClickListener(v ->
                startActivity(new Intent(getContext(), LoginActivity.class)));
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
