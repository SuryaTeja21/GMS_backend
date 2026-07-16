package com.gms.backend.hr.employeemaster.controller;

import com.gms.backend.hr.employeemaster.dto.EmployeeMasterRequestDto;
import com.gms.backend.hr.employeemaster.dto.EmployeeMasterResponseDto;
import com.gms.backend.hr.employeemaster.service.EmployeeMasterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("hrEmployeemasterEmployeeMasterController")
@RequestMapping("/api/employees")
public class EmployeeMasterController {

    @Autowired
    private EmployeeMasterService employeeMasterService;

    @PostMapping
    public String createEmployee(
            @RequestBody EmployeeMasterRequestDto employeeMasterRequestDto) {

        return employeeMasterService.createEmployee(employeeMasterRequestDto);
    }

    @GetMapping
    public List<EmployeeMasterResponseDto> getAllEmployees() {

        return employeeMasterService.getAllEmployees();
    }

    @GetMapping("/{id}")
    public EmployeeMasterResponseDto getEmployeeById(
            @PathVariable Long id) {

        return employeeMasterService.getEmployeeById(id);
    }

    @PutMapping("/{id}")
    public String updateEmployee(
            @PathVariable Long id,
            @RequestBody EmployeeMasterRequestDto employeeMasterRequestDto) {

        return employeeMasterService.updateEmployee(id,
                employeeMasterRequestDto);
    }

    @DeleteMapping("/{id}")
    public String deleteEmployee(
            @PathVariable Long id) {

        return employeeMasterService.deleteEmployee(id);
    }

    @PostMapping(value = "/{id}/documents", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public String uploadDocuments(
            @PathVariable Long id,
            @RequestParam(value = "aadharFile", required = false) org.springframework.web.multipart.MultipartFile aadharFile,
            @RequestParam(value = "panFile", required = false) org.springframework.web.multipart.MultipartFile panFile,
            @RequestParam(value = "chequeFile", required = false) org.springframework.web.multipart.MultipartFile chequeFile,
            @RequestParam(value = "educationalCertificates", required = false) org.springframework.web.multipart.MultipartFile educationalCertificates,
            @RequestParam(value = "experienceLetters", required = false) org.springframework.web.multipart.MultipartFile experienceLetters) {
        return employeeMasterService.uploadDocuments(id, aadharFile, panFile, chequeFile, educationalCertificates, experienceLetters);
    }
}
