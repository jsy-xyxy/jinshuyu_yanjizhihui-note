// Author: jinshuyu_
package com.yanji.zhihui.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.awt.Desktop;
import java.net.URI;

/**
 * 服务启动完成后，自动用系统默认浏览器打开登录页，免去手动输入地址。
 * 可通过环境变量 APP_OPEN_BROWSER=false 或配置 app.open-browser=false 关闭
 * （启动脚本已自行打开页面时使用，避免弹出两个标签页）。
 */
@Component
public class BrowserLauncher implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(BrowserLauncher.class);

    @Value("${server.port:8080}")
    private int port;

    @Value("${app.open-browser:true}")
    private boolean openBrowser;

    @Override
    public void run(ApplicationArguments args) {
        if (!openBrowser || "false".equalsIgnoreCase(System.getenv("APP_OPEN_BROWSER"))) {
            log.info("自动打开浏览器已关闭（APP_OPEN_BROWSER=false / app.open-browser=false）");
            return;
        }
        String url = "http://localhost:" + port + "/login.html";
        try {
            if (Desktop.isDesktopSupported()
                    && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI.create(url));
            } else {
                // 无头模式（Spring Boot 默认 headless）下降级为系统命令打开
                String os = System.getProperty("os.name", "").toLowerCase();
                ProcessBuilder pb;
                if (os.contains("win")) {
                    pb = new ProcessBuilder("cmd", "/c", "start", "", url);
                } else if (os.contains("mac")) {
                    pb = new ProcessBuilder("open", url);
                } else {
                    pb = new ProcessBuilder("xdg-open", url);
                }
                pb.redirectErrorStream(true);
                pb.start();
            }
            log.info("已自动打开浏览器：{}", url);
        } catch (Exception e) {
            log.warn("自动打开浏览器失败，请手动访问 {}（{}）", url, e.getMessage());
        }
    }
}
