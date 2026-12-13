package com.agripredict.farmer.controller;

import com.agripredict.auth.security.CustomUserDetails;
import com.agripredict.farmer.dto.MyCropResponse;
import com.agripredict.farmer.service.MyCropService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * The authenticated farmer's own crops: planting crops (PLANNED/GROWING on
 * their farms) plus active profile (custom) crops.
 *
 * <p>Protected by the general {@code /api/v1/** → authenticated()} rule.
 * Powers the personalized "my crops" section of the cultivation-guides
 * page.</p>
 */
@RestController
@RequestMapping("/api/v1/my/crops")
@RequiredArgsConstructor
public class MyCropController {

    private final MyCropService myCropService;

    @GetMapping
    public List<MyCropResponse> listMyCrops(
            @AuthenticationPrincipal CustomUserDetails principal) {
        return myCropService.listForUser(principal.getId());
    }
}
