package com.example.educationevaluation.utils;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Service
public class DifyService {

    // Dify API 配置
    private static final String API_KEY = "app-HwpyJi0VVIYxzpe3mMaYAS7K";
    private static final String USER_ID = "abc-123";
    private static final String UPLOAD_URL = "https://api.dify.ai/v1/files/upload";
    private static final String WORKFLOW_URL = "https://api.dify.ai/v1/workflows/run";

    // 上传文件并返回文件ID
    private static String uploadFile(String filePath) {
        RestTemplate restTemplate = new RestTemplate();
        File file = new File(filePath);
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new FileSystemResource(file));

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + API_KEY);

        HttpEntity<MultiValueMap<String, Object>> entity = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange(UPLOAD_URL, HttpMethod.POST, entity, String.class);

        if (response.getStatusCode() == HttpStatus.CREATED) {
            // 提取文件 ID
            JSONObject jsonResponse = new JSONObject(response.getBody());
            return jsonResponse.getString("id");
        } else {
            System.out.println("文件上传失败，响应: " + response.getBody());
            return null;
        }
    }


    // 运行工作流并返回结果
    private static JSONObject runWorkflow(String fileId) {
        RestTemplate restTemplate = new RestTemplate();

        // 创建请求体
        Map<String, Object> inputs = new HashMap<>();
        Map<String, Object> rawText = new HashMap<>();
        rawText.put("transfer_method", "local_file");
        rawText.put("upload_file_id", fileId);
        rawText.put("type", "document");
        inputs.put("raw_text", rawText);

        Map<String, Object> data = new HashMap<>();
        data.put("inputs", inputs);
        data.put("response_mode", "blocking");
        data.put("user", USER_ID);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + API_KEY);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(data, headers);
        ResponseEntity<String> response = restTemplate.exchange(WORKFLOW_URL, HttpMethod.POST, entity, String.class);

        if (response.getStatusCode() == HttpStatus.OK) {
            // 解析并返回 JSON
            return new JSONObject(response.getBody());
        } else {
            System.out.println("工作流执行失败，响应: " + response.getBody());
            return null;
        }
    }

    // 提取工作流返回的 JSON 数据
    // 提取工作流返回的 JSON 数据
    private static JSONArray extractJsonFromWorkflowOutput(JSONObject workflowOutput) {
        try {
            // 获取 'text' 字段，该字段是包含 JSON 数组的字符串
            String outputText = workflowOutput.getJSONObject("data")
                    .getJSONObject("outputs")
                    .getString("text");

            // 将字符串解析为 JSON 数组
            JSONArray jsonArray = new JSONArray(outputText);

            // 返回 JSON 数组
            return jsonArray;
        } catch (Exception e) {
            System.out.println("解析 JSON 错误: " + e.getMessage());
            return null;
        }
    }


    // 静态方法：接收文件路径并返回提取的 JSON 数据
    public static JSONArray processFile(String filePath) {
        // 1. 上传文件
        String fileId = uploadFile(filePath);
        if (fileId != null) {
            // 2. 运行工作流
            JSONObject workflowResult = runWorkflow(fileId);

            if (workflowResult != null) {
                // 打印返回的工作流结果
//                System.out.println("工作流返回的数据: " + Objects.requireNonNull(extractJsonFromWorkflowOutput(workflowResult)).toString(4));  // 格式化输出，4 表示缩进的空格数

                // 3. 提取并返回 JSON 数据
                return extractJsonFromWorkflowOutput(workflowResult);
            }
        }
        return null;
    }

}
