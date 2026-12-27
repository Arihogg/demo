package com.example.demo.service;

import com.example.demo.mapper.UserMapper;
import com.example.demo.model.AppUser;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

/**
 * 用户注册、登录所需的数据加载以及密码哈希。
 *
 * <p>密码永远不会以明文写入数据库，登录认证由 Spring Security 完成；
 * 本类只负责加载用户和完成注册。</p>
 */
@Service
@Transactional(readOnly = true)
public class UserService implements UserDetailsService {
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[\\p{L}\\p{N}_]{3,30}$");

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void register(String rawUsername, String password, String confirmPassword) {
        String username = rawUsername == null ? "" : rawUsername.trim();
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            throw new IllegalArgumentException("用户名需为 3–30 位文字、数字或下划线");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("密码至少需要 6 位");
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("密码过长，请控制在 72 字节以内");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("两次输入的密码不一致");
        }
        if (userMapper.findByUsername(username) != null) {
            throw new IllegalArgumentException("该用户名已被注册");
        }

        AppUser user = new AppUser();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setEnabled(true);
        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException exception) {
            throw new IllegalArgumentException("该用户名已被注册");
        }
    }

    public Long findUserId(String username) {
        if (username == null || username.isBlank()) {
            return null;
        }
        AppUser user = userMapper.findByUsername(username);
        return user == null ? null : user.getId();
    }

    /** 返回当前登录用户 ID；匿名或用户已不存在时返回 null。 */
    public Long currentUserId(Authentication authentication) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }
        return findUserId(authentication.getName());
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser user = userMapper.findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在");
        }
        return User.withUsername(user.getUsername())
                .password(user.getPasswordHash())
                .disabled(!user.isEnabled())
                .authorities(AuthorityUtils.createAuthorityList("ROLE_USER"))
                .build();
    }
}
