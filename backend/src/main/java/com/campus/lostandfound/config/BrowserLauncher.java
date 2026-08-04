package com.campus.lostandfound.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.net.URI;

/**
 * 应用启动完成后自动打开浏览器访问前端页面。
 */
@Component
public class BrowserLauncher implements ApplicationRunner {

    @Value("${app.open-browser-on-start:true}")
    private boolean openBrowserOnStart;

    @Value("${server.port:8080}")
    private int serverPort;

    @Override
    public void run(ApplicationArguments args) {
        if (!openBrowserOnStart) {
            return;
        }
        String url = "http://localhost:" + serverPort;
        try {
            Thread.sleep(500); // 等待服务器完全就绪
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
            } else {
                openBrowserFallback(url);
            }
        } catch (Exception e) {
            openBrowserFallback(url);
        }
    }

    private void openBrowserFallback(String url) {
        try {
            String os = System.getProperty("os.name", "").toLowerCase();
            if (os.contains("win")) {
                Runtime.getRuntime().exec("cmd /c start " + url);
            } else if (os.contains("mac")) {
                Runtime.getRuntime().exec("open " + url);
            } else if (os.contains("nix") || os.contains("nux")) {
                Runtime.getRuntime().exec("xdg-open " + url);
            }
        } catch (Exception ignored) {
            // 静默忽略，不影响应用启动
        }
    }
}
