package com.max.hotel;

import java.awt.Desktop;
import java.awt.GraphicsEnvironment;
import java.net.URI;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 启动完成后自动打开浏览器
 * 可用 app.open-browser=false 关闭（服务器部署时建议关闭）
 *
 * 优先用 Desktop.browse；如果 JVM 判定为无图形界面（比如从后台任务启动），
 * 退回到 Windows 的 start 命令，由系统外壳唤起默认浏览器。
 */
@Component
public class BrowserLauncher {

    private static final Logger log = LoggerFactory.getLogger(BrowserLauncher.class);

    @Value("${app.open-browser:true}")
    private boolean enabled;

    @Value("${server.port:8080}")
    private int port;

    @EventListener(ApplicationReadyEvent.class)
    public void openBrowser() {
        if (!enabled) {
            return;
        }

        String url = "http://localhost:" + port + "/index.html";
        try {
            // 给 Tomcat 一点时间把静态资源准备好
            Thread.sleep(800);

            if (!GraphicsEnvironment.isHeadless()
                    && Desktop.isDesktopSupported()
                    && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
                log.info("已自动打开浏览器（Desktop）：{}", url);
                return;
            }

            openByShell(url);
        } catch (Exception e) {
            log.warn("自动打开浏览器失败（{}），请手动访问 {}", e.getMessage(), url);
        }
    }

    private void openByShell(String url) {
        String os = System.getProperty("os.name", "").toLowerCase();
        try {
            if (os.contains("win")) {
                new ProcessBuilder("cmd", "/c", "start", "\"\"", url)
                        .redirectErrorStream(true)
                        .start();
            } else if (os.contains("mac")) {
                new ProcessBuilder("open", url).start();
            } else {
                new ProcessBuilder("xdg-open", url).start();
            }
            log.info("已通过系统命令打开浏览器：{}", url);
        } catch (Exception e) {
            log.info("无法自动打开浏览器，请手动访问：{}", url);
        }
    }
}
