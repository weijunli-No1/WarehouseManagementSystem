package com.warehouse.controller;

import com.warehouse.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class UploadController {

    @Value("${app.upload-path}")
    private String uploadPath;

    @PostMapping
    public Result<?> upload(@RequestParam("file") MultipartFile file) throws IOException {
        String ext = "";
        String orig = file.getOriginalFilename();
        if (orig != null && orig.contains(".")) ext = orig.substring(orig.lastIndexOf("."));
        String filename = UUID.randomUUID() + ext;
        File dest = new File(uploadPath + filename);
        dest.getParentFile().mkdirs();
        file.transferTo(dest);
        return Result.success("/uploads/" + filename);
    }
}
