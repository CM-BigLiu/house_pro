package com.housepro.server.controller;

import com.housepro.server.common.AuthContext;
import com.housepro.server.common.R;
import com.housepro.server.dto.vo.FavoriteVO;
import com.housepro.server.service.FavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** 收藏（需登录） */
@RestController
@RequestMapping("/api/favorite")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    /** 收藏/取消收藏（切换），返回 {favorited} */
    @PostMapping("/{houseType}/{houseId}")
    public R<Map<String, Object>> toggle(@PathVariable Integer houseType,
                                         @PathVariable Long houseId) {
        return R.ok(favoriteService.toggle(AuthContext.getUserId(), houseType, houseId));
    }

    /** 我的收藏列表 */
    @GetMapping("/my")
    public R<List<FavoriteVO>> my() {
        return R.ok(favoriteService.my(AuthContext.getUserId()));
    }
}
