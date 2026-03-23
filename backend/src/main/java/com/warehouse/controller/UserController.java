package com.warehouse.controller;

import com.warehouse.common.result.Result;
import com.warehouse.entity.User;
import com.warehouse.service.UserService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public Result<?> page(@RequestParam(defaultValue = "1") int current,
                          @RequestParam(defaultValue = "10") int size,
                          @RequestParam(required = false) String keyword) {
        return Result.success(userService.page(current, size, keyword));
    }

    @PostMapping
    public Result<?> save(@RequestBody User user) {
        userService.save(user);
        return Result.success("创建成功");
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        userService.update(user);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        userService.delete(id);
        return Result.success("删除成功");
    }

    @PutMapping("/password")
    public Result<?> updatePassword(@RequestBody PwdReq req, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        userService.updatePassword(userId, req.getOldPassword(), req.getNewPassword());
        return Result.success("密码修改成功");
    }

    @GetMapping("/me")
    public Result<?> me(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return Result.success(userService.getById(userId));
    }

    @Data
    static class PwdReq {
        private String oldPassword;
        private String newPassword;
    }
}
