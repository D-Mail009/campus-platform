package com.campus.lostandfound.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 更新个人资料请求 DTO。
 * 注意：学号/工号不可修改，不包含在此 DTO 中。
 */
@Data
public class UpdateProfileRequest {

    @NotBlank(message = "姓名不能为空")
    private String name;

    @NotBlank(message = "院系/单位不能为空")
    private String department;

    @NotBlank(message = "联系方式不能为空")
    private String contact;

    private String email;
}
