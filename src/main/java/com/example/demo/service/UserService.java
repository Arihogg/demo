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
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * 用户注册、登录所需的数据加载、密码哈希以及管理员用户操作。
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
        String username = validateUsername(rawUsername);
        validatePassword(password);
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("两次输入的密码不一致");
        }
        if (userMapper.findByUsername(username) != null) {
            throw new IllegalArgumentException("该用户名已被注册");
        }

        AppUser user = new AppUser();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(AppUser.ROLE_USER);
        user.setEnabled(true);
        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException exception) {
            throw new IllegalArgumentException("该用户名已被注册");
        }
    }

    /**
     * 启动时按环境变量创建初始管理员；如果同名账号已经存在，不重置密码，也不擅自提权。
     */
    @Transactional
    public boolean createAdminIfAbsent(String rawUsername, String rawPassword) {
        if (rawUsername == null || rawUsername.isBlank()
                || rawPassword == null || rawPassword.isBlank()) {
            return false;
        }
        String username = validateUsername(rawUsername);
        validatePassword(rawPassword);
        AppUser existing = userMapper.findByUsername(username);
        if (existing != null) {
            return existing.isAdmin();
        }
        AppUser admin = new AppUser();
        admin.setUsername(username);
        admin.setPasswordHash(passwordEncoder.encode(rawPassword));
        admin.setRole(AppUser.ROLE_ADMIN);
        admin.setEnabled(true);
        try {
            userMapper.insert(admin);
            return true;
        } catch (DuplicateKeyException exception) {
            AppUser concurrent = userMapper.findByUsername(username);
            return concurrent != null && concurrent.isAdmin();
        }
    }

    public List<AppUser> listUsers() {
        return userMapper.findAll();
    }

    public long countUsers() {
        return userMapper.countAll();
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

    @Transactional
    public void updateRole(long userId, String requestedRole, Long currentUserId) {
        AppUser user = requireUser(userId);
        if (currentUserId != null && currentUserId == userId) {
            throw new IllegalArgumentException("不能修改当前登录管理员自己的角色");
        }
        String role = normalizeRole(requestedRole);
        if (user.isAdmin() && !AppUser.ROLE_ADMIN.equals(role)
                && userMapper.countByRole(AppUser.ROLE_ADMIN) <= 1) {
            throw new IllegalArgumentException("至少需要保留一个管理员");
        }
        userMapper.updateRole(userId, role);
    }

    @Transactional
    public void toggleEnabled(long userId, Long currentUserId) {
        AppUser user = requireUser(userId);
        if (currentUserId != null && currentUserId == userId) {
            throw new IllegalArgumentException("不能禁用当前登录管理员自己");
        }
        boolean enabling = !user.isEnabled();
        if (!enabling && user.isAdmin() && userMapper.countByRole(AppUser.ROLE_ADMIN) <= 1) {
            throw new IllegalArgumentException("至少需要保留一个启用中的管理员");
        }
        userMapper.updateEnabled(userId, enabling);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser user = userMapper.findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在");
        }
        String role = normalizeRole(user.getRole());
        return User.withUsername(user.getUsername())
                .password(user.getPasswordHash())
                .disabled(!user.isEnabled())
                .authorities(AuthorityUtils.createAuthorityList("ROLE_" + role))
                .build();
    }

    private AppUser requireUser(long userId) {
        AppUser user = userMapper.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        return user;
    }

    private static String validateUsername(String rawUsername) {
        String username = rawUsername == null ? "" : rawUsername.trim();
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            throw new IllegalArgumentException("用户名需为 3–30 位文字、数字或下划线");
        }
        return username;
    }

    private static void validatePassword(String password) {
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("密码至少需要 6 位");
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("密码过长，请控制在 72 字节以内");
        }
    }

    private static String normalizeRole(String requestedRole) {
        String role = requestedRole == null ? AppUser.ROLE_USER : requestedRole.trim().toUpperCase(Locale.ROOT);
        if (!AppUser.ROLE_USER.equals(role) && !AppUser.ROLE_ADMIN.equals(role)) {
            throw new IllegalArgumentException("无效的用户角色");
        }
        return role;
    }
}
