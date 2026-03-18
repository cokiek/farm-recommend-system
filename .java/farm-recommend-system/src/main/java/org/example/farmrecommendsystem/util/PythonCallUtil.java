package org.example.farmrecommendsystem.util;

import com.alibaba.fastjson.JSON;
import java.io.*;
import java.net.URI;
import java.nio.file.*;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class PythonCallUtil {

    // 替换为你的Python绝对路径（比如 C:/Python39/python.exe）
    private static final String PYTHON_EXEC = "C:\\Users\\86191\\AppData\\Local\\Programs\\Python\\Python39\\python.exe";
    private static final String SCRIPT_PATH = resolveKmeansScriptPath();

    /** 解析 kmeans_farm.py 的绝对路径，优先从 classpath 取，避免工作目录导致找不到脚本 */
    private static String resolveKmeansScriptPath() {
        try {
            java.net.URL url = PythonCallUtil.class.getClassLoader().getResource("static/scripts/kmeans_farm.py");
            if (url != null && "file".equals(url.getProtocol())) {
                return Paths.get(url.toURI()).toAbsolutePath().toString();
            }
        } catch (Exception ignored) { }
        // 回退：项目根下的相对路径（以 user.dir 为 farm-recommend-system 或上级目录）
        String userDir = System.getProperty("user.dir", "");
        String[] tries = {
            userDir + "/src/main/resources/static/scripts/kmeans_farm.py",
            userDir + "/.java/farm-recommend-system/src/main/resources/static/scripts/kmeans_farm.py",
            "D:\\Graduation Project\\.java\\farm-recommend-system\\src\\main\\resources\\static\\scripts\\kmeans_farm.py"
        };
        for (String p : tries) {
            if (new File(p.replace('/', File.separatorChar)).exists()) {
                return new File(p.replace('/', File.separatorChar)).getAbsolutePath();
            }
        }
        return "src/main/resources/static/scripts/kmeans_farm.py";
    }

    // 重载方法：支持传入聚类数
    public static String callFarmClusterScript(List<?> farmLandList, Integer nClusters) {
        if (farmLandList == null || farmLandList.isEmpty()) {
            return "[]";
        }
        try {
            String dataJson = JSON.toJSONString(farmLandList);
            // 通过stdin传递数据，避免Windows命令行长度限制（约8191字符）
            ProcessBuilder pb = new ProcessBuilder(PYTHON_EXEC, SCRIPT_PATH, "--stdin", nClusters.toString());
            pb.redirectErrorStream(false);
            Process process = pb.start();

            // 通过stdin写入数据
            OutputStream os = process.getOutputStream();
            os.write(dataJson.getBytes("UTF-8"));
            os.flush();
            os.close();

            // 读取stdout输出
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            reader.close();

            // 读取stderr输出（用于调试）
            BufferedReader errReader = new BufferedReader(new InputStreamReader(process.getErrorStream(), "UTF-8"));
            StringBuilder errSb = new StringBuilder();
            while ((line = errReader.readLine()) != null) {
                errSb.append(line).append("\n");
            }
            errReader.close();

            boolean finished = process.waitFor(60, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                System.err.println("[PythonCallUtil] Python脚本执行超时");
                return "[]";
            }

            if (process.exitValue() != 0) {
                System.err.println("[PythonCallUtil] Python脚本执行失败，退出码: " + process.exitValue());
                System.err.println("[PythonCallUtil] 错误输出: " + errSb.toString());
                return "[]";
            }

            String result = sb.toString().trim();
            if (result.isEmpty() || (!result.startsWith("[") && !result.startsWith("{"))) {
                System.err.println("[PythonCallUtil] Python输出不是有效JSON: " + result);
                if (errSb.length() > 0) {
                    System.err.println("[PythonCallUtil] 错误输出: " + errSb.toString());
                }
                return "[]";
            }
            return result;
        } catch (Exception e) {
            System.err.println("[PythonCallUtil] 调用Python脚本异常: " + e.getMessage());
            e.printStackTrace();
            return "[]";
        }
    }

    public static String callFarmClusterScript(List<?> farmLandList) {
        return callFarmClusterScript(farmLandList, 4); // 默认聚类数4
    }
}
