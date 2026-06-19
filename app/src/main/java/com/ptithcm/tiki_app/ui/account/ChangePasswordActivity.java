package com.ptithcm.tiki_app.ui.account;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.ptithcm.tiki_app.data.model.ChangePasswordRequest;
import com.ptithcm.tiki_app.data.network.ApiClient;
import com.ptithcm.tiki_app.databinding.ActivityChangePasswordBinding;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Màn hình Đổi mật khẩu
 * - Nhập mật khẩu hiện tại, mật khẩu mới, xác nhận mật khẩu mới
 * - Gọi API PATCH /api/user/change-password
 *
 * Cách dùng: gọi từ AccountFragment
 *   startActivity(new Intent(getContext(), ChangePasswordActivity.class));
 */
public class ChangePasswordActivity extends AppCompatActivity {

    private ActivityChangePasswordBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityChangePasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Đổi mật khẩu");
        }

        binding.btnChangePassword.setOnClickListener(v -> changePassword());
    }

    private void changePassword() {
        String oldPwd = binding.etOldPassword.getText().toString().trim();
        String newPwd = binding.etNewPassword.getText().toString().trim();
        String confirmPwd = binding.etConfirmPassword.getText().toString().trim();

        // Validate
        if (TextUtils.isEmpty(oldPwd)) {
            binding.etOldPassword.setError("Nhập mật khẩu hiện tại");
            binding.etOldPassword.requestFocus();
            return;
        }
        if (newPwd.length() < 6) {
            binding.etNewPassword.setError("Mật khẩu mới tối thiểu 6 ký tự");
            binding.etNewPassword.requestFocus();
            return;
        }
        if (!newPwd.equals(confirmPwd)) {
            binding.etConfirmPassword.setError("Mật khẩu xác nhận không khớp");
            binding.etConfirmPassword.requestFocus();
            return;
        }

        binding.btnChangePassword.setEnabled(false);
        binding.progressBar.setVisibility(View.VISIBLE);

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.oldPassword = oldPwd;
        request.newPassword = newPwd;

        ApiClient.getService().changePassword(request)
            .enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.btnChangePassword.setEnabled(true);
                    if (response.isSuccessful()) {
                        Toast.makeText(ChangePasswordActivity.this,
                            "Đổi mật khẩu thành công!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else if (response.code() == 400) {
                        binding.etOldPassword.setError("Mật khẩu hiện tại không đúng");
                        binding.etOldPassword.requestFocus();
                    } else {
                        Toast.makeText(ChangePasswordActivity.this,
                            "Đổi mật khẩu thất bại", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.btnChangePassword.setEnabled(true);
                    Toast.makeText(ChangePasswordActivity.this,
                        "Lỗi kết nối", Toast.LENGTH_SHORT).show();
                }
            });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { onBackPressed(); return true; }
        return super.onOptionsItemSelected(item);
    }
}

