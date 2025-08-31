// UserService.java
package com.charity.spring_boot_post_upload_tools.service;

import com.charity.spring_boot_post_upload_tools.exception.ServiceException;
import com.charity.spring_boot_post_upload_tools.model.User;
import com.charity.spring_boot_post_upload_tools.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    /**
     * 验证用户凭证
     */
    public boolean validateUser(String username, String password) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return false;
        }
        return user.getPassword().equals(password);
    }

    /**
     * 注册新用户
     */
    public void registerUser(String username, String password, String name, String phone, String email, String address) {
        if (userRepository.existsByUsername(username)) {
            throw new ServiceException("用户名已存在");
        }

        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPassword(password); // 注意：在生产环境中，请使用加密密码（如 BCrypt）
        newUser.setName(name);
        newUser.setPhone(phone);
        newUser.setEmail(email);
        newUser.setAddress(address);
        newUser.setAvatar(""); // 默认头像
        newUser.setRole("user"); // 默认角色
        newUser.setToken(""); // 登录后生成
        // 如果需要保留 employeeId 和 employeeName，可以在此设置

        userRepository.save(newUser);
    }
}
