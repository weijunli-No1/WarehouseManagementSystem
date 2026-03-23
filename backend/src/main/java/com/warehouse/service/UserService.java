package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.common.exception.BizException;
import com.warehouse.entity.User;
import com.warehouse.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public Page<User> page(int current, int size, String keyword) {
        LambdaQueryWrapper<User> w = new LambdaQueryWrapper<User>()
            .select(User::getId, User::getUsername, User::getRealName,
                    User::getRole, User::getPhone, User::getAvatar,
                    User::getStatus, User::getCreateTime);
        if (StringUtils.hasText(keyword)) {
            w.like(User::getUsername, keyword).or().like(User::getRealName, keyword);
        }
        w.orderByDesc(User::getCreateTime);
        return userMapper.selectPage(new Page<>(current, size), w);
    }

    public void save(User user) {
        if (StringUtils.hasText(user.getPassword())) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        if (user.getStatus() == null) user.setStatus(1);
        userMapper.insert(user);
    }

    public void update(User user) {
        if (StringUtils.hasText(user.getPassword())) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            user.setPassword(null);
        }
        userMapper.updateById(user);
    }

    public void delete(Long id) {
        userMapper.deleteById(id);
    }

    public void updatePassword(Long userId, String oldPwd, String newPwd) {
        User u = userMapper.selectOne(new LambdaQueryWrapper<User>()
            .eq(User::getId, userId)
            .select(User::getId, User::getPassword));
        if (!passwordEncoder.matches(oldPwd, u.getPassword())) {
            throw new BizException("原密码错误");
        }
        User update = new User();
        update.setId(userId);
        update.setPassword(passwordEncoder.encode(newPwd));
        userMapper.updateById(update);
    }

    public User getById(Long id) {
        return userMapper.selectOne(new LambdaQueryWrapper<User>()
            .eq(User::getId, id)
            .select(User::getId, User::getUsername, User::getRealName,
                    User::getRole, User::getPhone, User::getAvatar, User::getStatus));
    }
}
