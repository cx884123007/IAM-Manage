package com.iam.service;

import com.iam.dto.DeptCreateDTO;
import com.iam.dto.DeptUpdateDTO;
import com.iam.vo.DeptVO;

import java.util.List;

public interface DeptService {
    List<DeptVO> getDeptTree();
    List<DeptVO> getDeptTree(String types, String view);
    DeptVO getDeptById(Long id);
    void createDept(DeptCreateDTO dto);
    void updateDept(Long id, DeptUpdateDTO dto);
    void deleteDept(Long id);
}
