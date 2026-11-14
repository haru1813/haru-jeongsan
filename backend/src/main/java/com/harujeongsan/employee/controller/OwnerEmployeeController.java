package com.harujeongsan.employee.controller;

import com.harujeongsan.business.service.BusinessService;
import com.harujeongsan.employee.dto.EmployeeRequest;
import com.harujeongsan.employee.dto.EmployeeResponse;
import com.harujeongsan.employee.service.EmployeeRemoveService;
import com.harujeongsan.employee.service.EmployeeService;
import com.harujeongsan.global.security.LoginUser;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/owner/employees")
@RequiredArgsConstructor
public class OwnerEmployeeController {

    private final BusinessService businessService;
    private final EmployeeService employeeService;
    private final EmployeeRemoveService employeeRemoveService;

    @GetMapping
    public List<EmployeeResponse> list(@AuthenticationPrincipal LoginUser user) {
        Long businessId = businessService.approvedOf(user.id()).getId();
        return employeeService.listWithContractStatus(businessId);
    }

    @PostMapping
    public ResponseEntity<EmployeeResponse> add(@AuthenticationPrincipal LoginUser user,
                                                @Valid @RequestBody EmployeeRequest request) {
        Long businessId = businessService.approvedOf(user.id()).getId();
        return ResponseEntity.status(HttpStatus.CREATED).body(employeeService.add(businessId, request));
    }

    /** 주소의 {id} 는 "어느 직원" 을 고르는 값일 뿐 — 내 사업장 직원인지는 서비스가 다시 확인한다 */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remove(@AuthenticationPrincipal LoginUser user, @PathVariable Long id) {
        Long businessId = businessService.approvedOf(user.id()).getId();
        employeeRemoveService.remove(businessId, id);
        return ResponseEntity.noContent().build();
    }
}
