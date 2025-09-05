package com.zbn.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Dict;
import com.zbn.common.Result;
import com.zbn.exception.CustomerException;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * 处理文件上传和下载的接口
 */
@RestController
@RequestMapping("/files")
public class FileController {
    /**
     * 文件上传
     */
    @PostMapping("/upload")
    public Result upload(@RequestParam("file") MultipartFile file) throws IOException {
        String filepath = System.getProperty("user.dir") + "/springboot_vue_zbn/files/";//获取当前项目的根目录
        if (!FileUtil.isDirectory(filepath)){
            FileUtil.mkdir(filepath);
        }
        byte[] bytes = file.getBytes();
        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();//设置文件名
        //写入文件
        FileUtil.writeBytes(bytes, filepath + fileName);
        String url = "http://localhost:9999/files/download/" + fileName;// 设置返回的下载图片地址
        return Result.success(url);
    }

    /**
     * 文件下载
     *  http://localhost:9999/files/download/1742109749019_(G36%{S2JYX@HZ0VDH2XR75.png
     */
    @GetMapping("/download/{fileName}")
    public void download(@PathVariable String fileName, HttpServletResponse response) throws Exception {
        // 找到文件的位置， 名字路径
        String filepath = System.getProperty("user.dir") + "/springboot_vue_zbn/files/";//获取当前项目的根目录
        String realpath = filepath + fileName;
        boolean exist = FileUtil.exist(realpath);
        if(!exist) {
            throw new CustomerException("文件不存在");
        }
        //读取文件的字节流
        byte[] bytes = FileUtil.readBytes(realpath);
        //创建响应的输出流，输出到对应的前端
        ServletOutputStream os = response.getOutputStream();
        os.write(bytes);
        os.flush();
        os.close();
    }
    /**
     * 实现富文本编辑器的图片上传
     */
    @PostMapping("/wang/upload")
    public Map<String, Object> wangEditorUpload(@RequestParam("file") MultipartFile file) {
        String flag = System.currentTimeMillis() + "";
        String fileName = file.getOriginalFilename();
        String savePath = System.getProperty("user.dir") + "/springboot_vue_zbn/files/";
        File targetFile = new File(savePath + flag + "-" + fileName);
        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("上传失败", e);
        }

        String fileUrl = "http://localhost:9999/files/download/" + flag + "-" + fileName;

        Map<String, Object> result = new HashMap<>();
        result.put("errno", 0);
        result.put("data", Collections.singletonList(Collections.singletonMap("url", fileUrl)));
        return result;
    }


}
