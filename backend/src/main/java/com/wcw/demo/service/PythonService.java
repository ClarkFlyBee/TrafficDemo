package com.wcw.demo.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

@Service    // Spring Service 类
public class PythonService {
    private static final String PYTHON = System.getProperty("os.name").toLowerCase().startsWith("win") ? "python" : "python3";     // 指定使用系统安装的 Python 命令
    private final ResourceLoader loader;                // 用于加载资源文件（Python 脚本）
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());   // 将 Python 输出的 JSON 转换为 Java 对象

    public PythonService(@Qualifier("webApplicationContext") ResourceLoader loader) {
        this.loader = loader;
    }

    // 泛型方法，可以返回任意类型的列表
    public <T> List<T> process(String cmd, Path file, TypeReference<List<T>> type) throws Exception {
        String script = loader.getResource("classpath:python/data_processor.py").getFile().getAbsolutePath();

        // 构建一个系统进程，运行：python3 /path/to/data_processor.py <cmd> <file>
        ProcessBuilder processBuilder = new ProcessBuilder(PYTHON, script, cmd, file.toString());
        processBuilder.redirectErrorStream(true);   // 把 Python 的错误输出也合并到标准输出，方便调试
        Process process = processBuilder.start();

        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        int exit = process.waitFor();
        if (exit != 0) {   // 如果 Python 脚本返回非 0 状态码，说明执行失败，抛出异常
            throw new RuntimeException("Python exit=" + exit + ", msg=" + output);
        }
        // 把 JSON 字符串反序列化为 Java 的 List<T>
        return objectMapper.readValue(output, type);
    }
}
