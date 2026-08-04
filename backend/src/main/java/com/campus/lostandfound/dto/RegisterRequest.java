package com.campus.lostandfound.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "学号/工号不能为空")
    private String studentId;

    @NotBlank(message = "密码不能为空")
    private String password;

    @NotBlank(message = "姓名不能为空")
    private String name;

    @NotBlank(message = "院系/单位不能为空")
    private String department;

    @NotBlank(message = "联系方式不能为空")
    private String contact;

    private String email;
}
