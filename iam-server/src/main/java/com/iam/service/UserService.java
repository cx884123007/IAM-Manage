package com.iam.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iam.dto.*;
import com.iam.vo.UserVO;

import com.iam.vo.BizAccountVO;
import java.util.List;

public interface UserService {
    Page<UserVO> getUserPage(UserQueryDTO query);
    UserVO getUserById(Long id);
    void createUser(UserCreateDTO dto);
    void updateUser(Long id, UserUpdateDTO dto);
    void deleteUser(Long id);
    void resetPassword(Long id, PasswordResetDTO dto);
    void updateProfile(Long userId, UserUpdateDTO dto);
    void changePassword(Long userId, ChangePasswordDTO dto);

    /** 获取未被授权的业务账号列表（供用户管理"授权后台登录"下拉选择） */
    List<BizAccountVO> getAvailableAccounts();
}
