package com.example.onlineorder.pojo.VO.admin;

import com.example.onlineorder.common.constant.GenderEnum;
import com.example.onlineorder.common.constant.RoleEnum;
import lombok.Data;

@Data
public class EmployeeVO {
    private Long employeeId;
    private String userName;
    private String name;
    private RoleEnum role;
    private GenderEnum gender;
}
