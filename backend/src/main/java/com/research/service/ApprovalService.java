package com.research.service;

import com.research.common.PageResult;
import com.research.dto.request.ApprovalRequest;
import com.research.dto.request.ExpenseApplyRequest;
import com.research.dto.response.ApprovalVO;
import com.research.dto.response.ExpenseVO;

public interface ApprovalService {

    PageResult<ApprovalVO> getPendingList(Integer current, Integer size, String approvalType);

    ApprovalVO getApprovalDetail(Long id);

    void approve(Long id, Long approverId, ApprovalRequest request);

    void reject(Long id, Long approverId, ApprovalRequest request);

    PageResult<ApprovalVO> getMyApplications(Long applicantId, Integer current, Integer size, String type, Integer status);

    void withdrawApplication(Long id, Long applicantId);
}
