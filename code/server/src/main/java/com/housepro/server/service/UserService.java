package com.housepro.server.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.housepro.server.common.BizException;
import com.housepro.server.common.TokenService;
import com.housepro.server.dto.req.RegisterReq;
import com.housepro.server.dto.req.UserLoginReq;
import com.housepro.server.entity.User;
import com.housepro.server.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * C 端用户：注册 / 登录（演示环境手机号+密码、明文）。
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final TokenService tokenService;

    public void register(RegisterReq req) {
        if (req == null || !StringUtils.hasText(req.getPhone()) || !StringUtils.hasText(req.getPassword())) {
            throw new BizException("手机号和密码不能为空");
        }
        Long count = userMapper.selectCount(new QueryWrapper<User>().eq("phone", req.getPhone()));
        if (count != null && count > 0) {
            throw new BizException("手机号已注册");
        }
        User user = new User();
        user.setPhone(req.getPhone());
        user.setPassword(req.getPassword()); // 演示明文存储
        user.setNickname(StringUtils.hasText(req.getNickname()) ? req.getNickname()
                : "用户" + req.getPhone().substring(Math.max(0, req.getPhone().length() - 4)));
        user.setAvatar("https://via.placeholder.com/100x100?text=avatar");
        userMapper.insert(user);
    }

    /** 登录成功返回 {token, userInfo} */
    public Map<String, Object> login(UserLoginReq req) {
        if (req == null || !StringUtils.hasText(req.getPhone()) || !StringUtils.hasText(req.getPassword())) {
            throw new BizException("手机号和密码不能为空");
        }
        User user = userMapper.selectOne(new QueryWrapper<User>().eq("phone", req.getPhone()));
        if (user == null || !req.getPassword().equals(user.getPassword())) {
            throw new BizException("手机号或密码错误");
        }
        String token = tokenService.createUserToken(user.getId());
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("phone", user.getPhone());
        userInfo.put("nickname", user.getNickname());
        userInfo.put("avatar", user.getAvatar());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", userInfo);
        return result;
    }
}
