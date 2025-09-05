package com.zbn.controller;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.zbn.common.Result;
import com.zbn.entity.MessageRequest;
import com.zbn.exception.CustomerException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestTemplate;

import javax.swing.undo.CannotUndoException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/ai")
public class CustomerServiceController {

    private static final Logger logger = LoggerFactory.getLogger(CustomerServiceController.class);

    @Autowired
    private RestTemplate restTemplate; // 自动注入
    @PostMapping("/message")
    public Result message(@RequestBody MessageRequest request) {

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("message", request.getMessage());
            requestBody.put("mode", "chat");
            requestBody.put("userId", 1);

            HttpHeaders requestHeaders = new HttpHeaders();
            requestHeaders.setContentType(MediaType.APPLICATION_JSON);
            requestHeaders.set("accept", "application/json");
            requestHeaders.set("Authorization", "Bearer ZMEECK6-DRB47EE-H3AMVT2-NYV6GP4");

            String url = "http://localhost:3001/api/v1/workspace/34a408a3-92bf-4efd-a525-bff895e341b8/thread/a85c47dd-ddea-48c8-8843-c0f27568268f/chat";
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, requestHeaders);
            String content = restTemplate.postForObject(url, entity, String.class);

            JSONObject jsonObject = JSONUtil.parseObj(content);
            String aiAnswer = jsonObject.getStr("textResponse");
            content = aiAnswer.split("</think>")[1];

            return Result.success(content);


    }
}
