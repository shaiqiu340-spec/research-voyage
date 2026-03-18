package com.research.service;

import com.research.common.PageResult;
import com.research.dto.request.ExpenseApplyRequest;
import com.research.dto.response.ExpenseVO;

public interface ExpenseService {

    PageResult<ExpenseVO> getExpenseList(Integer current, Integer size, Long projectId, Integer status);

    PageResult<ExpenseVO> getMyExpenses(Long applicantId, Integer current, Integer size, Integer status);

    ExpenseVO getExpenseDetail(Long id);

    void applyExpense(Long applicantId, ExpenseApplyRequest request);

    void deleteExpense(Long id);
}
