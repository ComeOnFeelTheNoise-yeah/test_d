package com.example.groot;

import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;

public class MainActivity extends AppCompatActivity {

    // 1. 네이티브 라이브러리 로드
    static {
        System.loadLibrary("native-lib");
    }

    // 2. 네이티브 함수 선언
    public native boolean detectFrida();

    TextView rel_content;
    Button reset_btn;
    Button start_btn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        rel_content = findViewById(R.id.relContent);
        reset_btn = findViewById(R.id.resetBtn);
        start_btn = findViewById(R.id.startBtn);

        // 검사 시작 버튼
        start_btn.setOnClickListener(v -> {
            String result = checkSecurityStatus(); // 통합 검사 실행
            rel_content.setText(result);

            if (result.contains("감지") || result.contains("발견")) {
                Toast.makeText(this, "보안 위협이 감지되었습니다!", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "기기가 안전합니다.", Toast.LENGTH_SHORT).show();
            }
        });

        // 리셋 버튼
        reset_btn.setOnClickListener(v -> {
            rel_content.setText(". . .");
            Toast.makeText(this, "초기화되었습니다.", Toast.LENGTH_SHORT).show();
        });
    }

    // 루팅 + Frida 통합 검사 로직
    private String checkSecurityStatus() {
        // 1. Frida 탐지 (Native C++)
        if (detectFrida()) {
            return "Frida 후킹 도구 감지됨";
        }

        // 2. 루팅 바이너리 체크
        String binaryPath = checkBinary();
        if (binaryPath != null) return "su 바이너리 발견\n(" + binaryPath + ")";

        // 3. 루팅 패키지 체크
        String packageName = checkPackage();
        if (packageName != null) return "루팅 앱 설치 확인\n(" + packageName + ")";

        // 4. 빌드 태그 체크
        if (checkBuildTags()) return "커스텀 롬(test-keys) 감지";

        return "순정 폰 입니다";
    }

    private String checkBinary() {
        String[] paths = { "/system/bin/su", "/system/xbin/su", "/sbin/su", "/system/sd/xbin/su",
                "/system/bin/failsafe/su", "/data/local/xbin/su", "/data/local/bin/su", "/data/local/su" };
        for (String path : paths) {
            if (new File(path).exists()) return path;
        }
        return null;
    }

    private String checkPackage() {
        String[] rootPackages = { "com.noshufou.android.su", "com.thirdparty.superuser",
                "eu.chainfire.supersu", "com.topjohnwu.magisk" };
        PackageManager pm = getPackageManager();
        for (String pkg : rootPackages) {
            try {
                pm.getPackageInfo(pkg, 0);
                return pkg;
            } catch (PackageManager.NameNotFoundException e) {
                // 정상
            }
        }
        return null;
    }

    private boolean checkBuildTags() {
        String buildTags = Build.TAGS;
        return buildTags != null && buildTags.contains("test-keys");
    }
}