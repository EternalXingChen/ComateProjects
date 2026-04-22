package org.fileorganizer;

import javax.swing.*;
import java.awt.*;

/**
 * GUI 环境测试程序
 * 用于测试当前环境是否支持Swing图形界面
 */
public class GuiEnvironmentTest {

    public static void main(String[] args) {
        System.out.println("=================================");
        System.out.println("  GUI 环境测试程序");
        System.out.println("=================================");
        System.out.println("");

        //1. 测试Java版本
        System.out.println("【1. Java版本检查】");
        String javaVersion = System.getProperty("java.version");
        System.out.println("  Java版本: " + javaVersion);
        System.out.println("  状态: " + (isJavaVersionOK() ? "✓ 符合要求" : "✗ 版本过低"));
        System.out.println("");

        // 2. 测试图形界面支持
        System.out.println("【2. 图形界面支持检查】");
        boolean headless = GraphicsEnvironment.isHeadless();
        System.out.println("  Headless模式: " + headless);
        System.out.println("  状态: " + (!headless ? "✓ 支持图形界面" : "✗ 不支持图形界面"));
        System.out.println("");

        // 3. 测试Swing
        System.out.println("【3. Swing支持检查】");
        try {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            System.out.println("  UIManager: ✓ 可用");
        } catch (Exception e) {
            System.out.println("  UIManager: ✗ 不可用 - " + e.getMessage());
        }

            // 测试创建简单窗口
            JFrame testFrame = new JFrame("测试窗口");
            testFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            testFrame.setSize(300, 200);
            testFrame.setLocationRelativeTo(null);

            JLabel label = new JLabel("✓ GUI测试成功！可以正常使用图形界面。", JLabel.CENTER);
            testFrame.add(label);

            System.out.println("  窗口创建: ✓ 成功");
            System.out.println("");

            // 显示测试窗口
            testFrame.setVisible(true);

            // 等待用户关闭窗口
            System.out.println("【测试窗口已打开】");
            System.out.println("  如果看到窗口，说明图形界面正常工作");
            System.out.println("  关闭窗口后程序将退出");
            System.out.println("");

            // 等待窗口关闭
            while (testFrame.isVisible()) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    break;
                }
            }

            System.out.println("【测试完成】");
            System.out.println("  结论: 当前环境支持GUI，可以正常运行 run_gui.sh");
            System.exit(0);

        } catch (HeadlessException e) {
            System.out.println("  Swing: ✗ HeadlessException - 不支持图形界面");
            System.out.println("");
            System.out.println("【解决方案】");
            System.out.println("  1. 当前环境不支持图形界面");
            System.out.println("  2. 请使用命令行版本: ./run.sh <源目录>");
            System.out.println("  3. 或在有图形界面的环境中运行");
            System.out.println("  4. 使用SSH X11转发: ssh -X user@host");
            System.exit(1);

        } catch (Exception e) {
            System.out.println("  Swing: ✗ 未知错误 - " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static boolean isJavaVersionOK() {
        String version = System.getProperty("java.version");
        if (version.startsWith("1.")) {
            return Integer.parseInt(version.substring(2, 3)) >= 8;
        } else {
            return javaVersion >= 11;
        }
    }
    
    private static int javaVersion = Integer.parseInt(System.getProperty("java.version").split("[.]")[0]);
}