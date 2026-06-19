// ═══════════════════════════════════════════════
// File: app/src/main/java/com/ptithcm/tiki_app/ui/login/LoginActivity.java
// ═══════════════════════════════════════════════
package com.ptithcm.tiki_app.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.ptithcm.tiki_app.MainActivity;
import com.ptithcm.tiki_app.data.model.AuthResponse;
import com.ptithcm.tiki_app.data.network.ApiClient;
import com.ptithcm.tiki_app.data.repository.TikiRepository;
import com.ptithcm.tiki_app.data.repository.TikiRepository.RepositoryCallback;
import com.ptithcm.tiki_app.databinding.ActivityLoginBinding;
import com.ptithcm.tiki_app.utils.AuthPrefs;

public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;
    private AuthPrefs authPrefs;
    private TikiRepository repository = TikiRepository.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authPrefs = new AuthPrefs(this);

        // Nếu đã đăng nhập thì vào thẳng MainActivity
        if (authPrefs.isLoggedIn()) {
            ApiClient.setToken(authPrefs.getToken());
            goToMain();
            return;
        }

        binding.btnLogin.setOnClickListener(v -> doLogin());

        binding.tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }

    private void doLogin() {
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        if (email.isEmpty()) {
            binding.tilEmail.setError("Vui lòng nhập email");
            return;
        }
        if (password.isEmpty()) {
            binding.tilPassword.setError("Vui lòng nhập mật khẩu");
            return;
        }

        binding.tilEmail.setError(null);
        binding.tilPassword.setError(null);
        setLoading(true);

        repository.login(email, password, new RepositoryCallback<AuthResponse>() {
            @Override
            public void onSuccess(AuthResponse data) {
                setLoading(false);
                authPrefs.save(data.token, data.user);
                ApiClient.setToken(data.token);
                goToMain();
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                Toast.makeText(LoginActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnLogin.setEnabled(!loading);
        binding.btnLogin.setText(loading ? "Đang đăng nhập..." : "Đăng nhập");
    }

    private void goToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
