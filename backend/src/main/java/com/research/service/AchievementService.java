package com.research.service;

import com.research.common.PageResult;
import com.research.dto.request.AchievementSubmitRequest;
import com.research.dto.response.AchievementVO;

public interface AchievementService {

    PageResult<AchievementVO> getAchievementList(Integer current, Integer size, Long projectId, String type, Integer status);

    PageResult<AchievementVO> getMyAchievements(Long applicantId, Integer current, Integer size, String type, Integer status);

    AchievementVO getAchievementDetail(Long id);

    void submitAchievement(Long applicantId, AchievementSubmitRequest request);

    void deleteAchievement(Long id);

    void togglePublicStatus(Long id, Long userId);

    PageResult<AchievementVO> getPublicAchievements(Integer current, Integer size, String keyword, String type);

    void adminTogglePublicStatus(Long id);
}
