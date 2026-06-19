package com.ptithcm.tiki_app.ui.account;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.ptithcm.tiki_app.R;
import com.ptithcm.tiki_app.data.model.UpdateProfileRequest;
import com.ptithcm.tiki_app.data.model.User;
import com.ptithcm.tiki_app.data.network.ApiClient;
import com.ptithcm.tiki_app.databinding.ActivityUpdateProfileBinding;
import com.ptithcm.tiki_app.utils.AuthPrefs;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Màn hình Cập nhật thông tin cá nhân
 * - Hiển thị tên và số điện thoại hiện tại
 * - Cho phép cập nhật tên (fullName) và số điện thoại (phone)
 * - Sau khi cập nhật thành công tự quay về màn trước
 *
 * Cách dùng: gọi từ AccountFragment
 *   startActivity(new Intent(getContext(), UpdateProfileActivity.class));
 */
public class UpdateProfileActivity extends AppCompatActivity {

    private ActivityUpdateProfileBinding binding;
    private AuthPrefs authPrefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUpdateProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Cập nhật thông tin");
        }

        authPrefs = new AuthPrefs(this);

        // Điền dữ liệu hiện tại
        String name = authPrefs.getUserName();
        String phone = authPrefs.getUserPhone();
        if (name != null) binding.etFullName.setText(name);
        if (phone != null) binding.etPhone.setText(phone);

        binding.btnSaveProfile.setOnClickListener(v -> saveProfile());
    }

    private void saveProfile() {
        String name = binding.etFullName.getText().toString().trim();
        String phone = binding.etPhone.getText().toString().trim();

        // Validate
        if (TextUtils.isEmpty(name)) {
            binding.etFullName.setError("Vui lòng nhập họ tên");
            binding.etFullName.requestFocus();
            return;
        }
        if (!TextUtils.isEmpty(phone) && phone.length() < 9) {
            binding.etPhone.setError("Số điện thoại không hợp lệ");
            binding.etPhone.requestFocus();
            return;
        }

        binding.btnSaveProfile.setEnabled(false);
        binding.progressBar.setVisibility(View.VISIBLE);

        UpdateProfileRequest request = new UpdateProfileRequest();
        request.fullName = name;
        request.phone = phone.isEmpty() ? null : phone;

        ApiClient.getService().updateProfile(request)
            .enqueue(new Callback<User>() {
                @Override
                public void onResponse(Call<User> call, Response<User> response) {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.btnSaveProfile.setEnabled(true);
                    if (response.isSuccessful() && response.body() != null) {
                        User updated = response.body();
                        // Lưu lại thông tin mới
                        authPrefs.saveUserInfo(updated.fullName, updated.email, updated.phone);
                        Toast.makeText(UpdateProfileActivity.this,
                            "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(UpdateProfileActivity.this,
                            "Cập nhật thất bại, thử lại sau", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<User> call, Throwable t) {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.btnSaveProfile.setEnabled(true);
                    Toast.makeText(UpdateProfileActivity.this,
                        "Lỗi kết nối", Toast.LENGTH_SHORT).show();
                }
            });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

