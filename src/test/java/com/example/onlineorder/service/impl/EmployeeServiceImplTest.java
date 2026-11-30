package com.example.onlineorder.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.onlineorder.common.constant.RoleEnum;
import com.example.onlineorder.common.exception.BusinessException;
import com.example.onlineorder.mapper.EmployeeMapper;
import com.example.onlineorder.mapper.OrderMapper;
import com.example.onlineorder.mapper.PickupWindowMapper;
import com.example.onlineorder.pojo.entity.Employee;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 19/23 号接口（员工列表 / 删除员工）的业务逻辑单测，纯 Mockito 不连库。
 */
@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeMapper employeeMapper;
    @Mock
    private PickupWindowMapper pickupWindowMapper;
    @Mock
    private OrderMapper orderMapper;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee employee(Long id) {
        Employee emp = new Employee();
        emp.setEmployeeId(id);
        emp.setUsername("emp" + id);
        emp.setRole(RoleEnum.EMPLOYEE);
        emp.setName("员工" + id);
        return emp;
    }

    // ==================== 19 号：员工列表 ====================

    @Test
    @DisplayName("19 号：page<1 修正为 1，size>100 截断为 100")
    void listEmployees_clampsPaging() {
        Page<Employee> dbPage = new Page<>(1, 100, 0);
        dbPage.setRecords(List.of());
        when(employeeMapper.selectPage(any(Page.class), any())).thenReturn(dbPage);

        employeeService.listEmployees(0, 1000);

        ArgumentCaptor<Page> pageCaptor = ArgumentCaptor.forClass(Page.class);
        verify(employeeMapper).selectPage(pageCaptor.capture(), any());
        assertEquals(1L, pageCaptor.getValue().getCurrent());
        assertEquals(100L, pageCaptor.getValue().getSize());
    }

    @Test
    @DisplayName("19 号：返回总数与当页记录")
    void listEmployees_returnsPage() {
        Page<Employee> dbPage = new Page<>(1, 10, 10);
        dbPage.setRecords(List.of(employee(1L), employee(2L)));
        when(employeeMapper.selectPage(any(Page.class), any())).thenReturn(dbPage);

        Page<Employee> result = employeeService.listEmployees(1, 10);

        assertEquals(10, result.getTotal());
        assertEquals(2, result.getRecords().size());
        assertEquals("emp1", result.getRecords().get(0).getUsername());
    }

    // ==================== 23 号：删除员工 ====================

    @Test
    @DisplayName("23 号：员工不存在时报业务异常")
    void deleteEmployee_notFound() {
        when(employeeMapper.selectById(999L)).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> employeeService.deleteEmployee(999L));
        assertTrue(ex.getMessage().contains("999"));
        verify(employeeMapper, never()).deleteById(any(Long.class));
    }

    @Test
    @DisplayName("23 号：员工仍负责窗口时拒绝删除")
    void deleteEmployee_hasWindows() {
        when(employeeMapper.selectById(2L)).thenReturn(employee(2L));
        when(pickupWindowMapper.selectCount(any())).thenReturn(2L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> employeeService.deleteEmployee(2L));
        assertTrue(ex.getMessage().contains("2 个取餐窗口"), "提示应带窗口数量：" + ex.getMessage());
        verify(employeeMapper, never()).deleteById(any(Long.class));
    }

    @Test
    @DisplayName("23 号：不负责窗口的员工可以正常删除")
    void deleteEmployee_ok() {
        when(employeeMapper.selectById(2L)).thenReturn(employee(2L));
        when(pickupWindowMapper.selectCount(any())).thenReturn(0L);

        employeeService.deleteEmployee(2L);

        verify(employeeMapper).deleteById(2L);
    }

    @Test
    @DisplayName("23 号：employeeId 为空时报业务异常")
    void deleteEmployee_nullId() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> employeeService.deleteEmployee(null));
        assertEquals("员工编号不能为空", ex.getMessage());
    }
}
