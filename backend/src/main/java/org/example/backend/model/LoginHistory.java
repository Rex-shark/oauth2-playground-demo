package org.example.backend.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "login_history")
@Data
@NoArgsConstructor
public class LoginHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 50)
    private String provider; // 使用哪個 OAuth2 提供商登入

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime loginTime;

    private LocalDateTime logoutTime; // 登出時間（可為 null）

    @Column(length = 45)
    private String ipAddress;

    @Column(length = 500)
    private String userAgent;

    @Column(nullable = false)
    private Boolean success = true; // 登入是否成功

    @Column(length = 500)
    private String errorMessage; // 失敗時的錯誤訊息
}
