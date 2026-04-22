package org.fileorganizer.gui;

import org.fileorganizer.db.DatabaseManager;
import org.fileorganizer.model.FileRecord;
import org.fileorganizer.service.FileScanner;
import org.fileorganizer.util.FileClassifier;
import org.fileorganizer.util.MD5Calculator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 文件整理及去重工具 - Swing GUI版本
 * 所有操作都基于GUI界面操作
 */
public class FileOrganizerSwingGUI extends JFrame {

    private static final long serialVersionUID = 1L;
    private final DatabaseManager dbManager;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField sourceDirField;
    private JTextField targetDirField;
    private JTextField searchNameField;
    private JComboBox<String> fileTypeCombo;
    private JComboBox<String> movedStatusCombo;
    private JLabel statusBar;
    private JProgressBar progressBar;
    private JRadioButton recursiveRadio;
    private JRadioButton nonRecursiveRadio;

    public FileOrganizerSwingGUI() {
        dbManager = new DatabaseManager("file_organizer.db");
        
        try {
            dbManager.connect();
            // 确保数据库初始化
            org.fileorganizer.db.DatabaseInitializer initializer = 
                new org.fileorganizer.db.DatabaseInitializer(dbManager);
            if (!initializer.isInitialized()) {
                initializer.initialize();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "数据库连接失败: " + e.getMessage() + "\n\n" +
                "可能原因：\n" +
                "1. 数据库文件已损坏或锁定\n" +
                "2. 数据库表结构不完整\n" +
                "3. SQLite驱动未找到\n\n" +
                "解决方案：\n" +
                "1. 删除数据库文件: rm -f file_organizer.db\n" +
                "2. 重新运行程序（会自动创建新的数据库）\n\n" +
                "详细信息请查看: SIMPLE_DB_FIX.md",
                "数据库连接失败",
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        initializeUI();
        setTitle("文件整理及去重工具 v2 (GUI版本)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        loadAllRecords();
    }
            
            // 确保数据库初始化
            org.fileorganizer.db.DatabaseInitializer initializer = 
                new org.fileorganizer.db.DatabaseInitializer(dbManager);
            if (!initializer.isInitialized()) {
                initializer.initialize();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "数据库连接失败: " + e.getMessage(), 
                "错误", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        initializeUI();
        setTitle("文件整理及去重工具 v2 (GUI版本)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        loadAllRecords();
    }

    /**
     * 检查数据库表结构是否完整
     * 检查是否包含所有必需的新字段
     */
    private boolean checkDatabaseStructure() {
        try {
            // 检查表是否存在
            java.sql.Statement stmt = dbManager.getConnection().createStatement();
            java.sql.ResultSet rs = stmt.executeQuery(
                "SELECT name FROM sqlite_master WHERE type='table' AND name='file_records'");
            
            boolean tableExists = rs.next();
            rs.close();
            stmt.close();
            
            if (!tableExists) {
                return true; // 表不存在是正常的，初始化时会创建
            }
            
            // 检查必需字段是否存在
            java.sql.Statement checkStmt = dbManager.getConnection().createStatement();
            java.sql.ResultSet columns = checkStmt.executeQuery("PRAGMA table_info(file_records)");
            
            java.util.Set<String> requiredFields = new java.util.HashSet<>();
            requiredFields.add("duplicate_count");
            requiredFields.add("duplicate_info");
            requiredFields.add("is_shortest");
            
            java.util.Set<String> existingFields = new java.util.HashSet<>();
            while (columns.next()) {
                String columnName = columns.getString("name");
                existingFields.add(columnName);
            }
            
            columns.close();
            checkStmt.close();
            
            // 检查是否所有必需字段都存在
            for (String field : requiredFields) {
                if (!existingFields.contains(field)) {
                    System.out.println("缺少字段: " + field);
                    return false;
                }
            }
            
            System.out.println("数据库表结构检查完成，所有必需字段都存在");
            return true;
            
        } catch (Exception e) {
            System.err.println("检查数据库结构失败: " + e.getMessage());
            return false;
        }
    }
            
            // 检查数据库表结构完整性
            checkDatabaseStructure();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "数据库连接失败: " + e.getMessage() + "\n\n" +
                "可能原因：\n" +
                "1. 数据库文件已损坏\n" +
                "2. 数据库表结构不完整\n\n" +
                "解决方案：\n" +
                "运行数据库检查脚本: ./check_database.sh\n" +
                "或删除数据库文件重新运行程序",
                "数据库连接失败",
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        initializeUI();
        setTitle("文件整理及去重工具 v2 (GUI版本)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        loadAllRecords();
    }

    private void initializeUI() {
        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // 顶部控制面板
        JPanel controlPanel = createControlPanel();
        mainPanel.add(controlPanel, BorderLayout.NORTH);

        // 中间表格面板
        JPanel tablePanel = createTablePanel();
        mainPanel.add(tablePanel, BorderLayout.CENTER);

        // 底部状态栏
        JPanel statusPanel = createStatusPanel();
        mainPanel.add(statusPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new TitledBorder("操作控制"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 源目录选择
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("源目录:"), gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        sourceDirField = new JTextField(30);
        panel.add(sourceDirField, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        JButton browseSourceBtn = new JButton("浏览...");
        browseSourceBtn.addActionListener(this::browseSourceDirectory);
        panel.add(browseSourceBtn, gbc);

        // 目标目录选择
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("目标目录:"), gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        targetDirField = new JTextField(30);
        panel.add(targetDirField, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        JButton browseTargetBtn = new JButton("浏览...");
        browseTargetBtn.addActionListener(this::browseTargetDirectory);
        panel.add(browseTargetBtn, gbc);

        // 递归选项
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("扫描方式:"), gbc);

        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        recursiveRadio = new JRadioButton("递归扫描", true);
        nonRecursiveRadio = new JRadioButton("仅当前目录");
        ButtonGroup group = new ButtonGroup();
        group.add(recursiveRadio);
        group.add(nonRecursiveRadio);
        radioPanel.add(recursiveRadio);
        radioPanel.add(nonRecursiveRadio);

        gbc.gridx = 1; gbc.gridwidth = 2;
        panel.add(radioPanel, gbc);

        // 按钮面板
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 3;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));

        JButton scanBtn = new JButton("开始扫描");
        scanBtn.addActionListener(this::startScan);
        buttonPanel.add(scanBtn);

        JButton moveBtn = new JButton("移动文件");
        moveBtn.addActionListener(this::moveFiles);
        buttonPanel.add(moveBtn);

        JButton refreshBtn = new JButton("刷新列表");
        refreshBtn.addActionListener(this::loadAllRecords);
        buttonPanel.add(refreshBtn);

        JButton clearBtn = new JButton("清空数据库");
        clearBtn.addActionListener(this::clearDatabase);
        buttonPanel.add(clearBtn);

        panel.add(buttonPanel, gbc);

        // 查询面板
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 3;
        JPanel queryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        queryPanel.setBorder(new TitledBorder("查询条件"));

        queryPanel.add(new JLabel("文件名:"));
        searchNameField = new JTextField(15);
        queryPanel.add(searchNameField);

        queryPanel.add(new JLabel("类型:"));
        String[] fileTypes = {"全部", "图片", "视频", "音频", "文档", "压缩", "程序", "网页", "代码", "其他"};
        fileTypeCombo = new JComboBox<>(fileTypes);
        queryPanel.add(fileTypeCombo);

        queryPanel.add(new JLabel("状态:"));
        String[] statusOptions = {"全部", "未移动", "已移动"};
        movedStatusCombo = new JComboBox<>(statusOptions);
        queryPanel.add(movedStatusCombo);

        JButton searchBtn = new JButton("查询");
        searchBtn.addActionListener(this::searchRecords);
        queryPanel.add(searchBtn);

        JButton showStatsBtn = new JButton("统计信息");
        showStatsBtn.addActionListener(this::showStatistics);
        queryPanel.add(showStatsBtn);

        panel.add(queryPanel, gbc);

        return panel;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new TitledBorder("文件记录"));

        // 创建表格模型
        String[] columns = {"ID", "文件名", "路径", "大小(字节)", "MD5", "类型", "处理时间", "状态", "目标路径", "重复数量", "重复信息"};
        tableModel = new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 所有单元格都不可编辑
            }
        };

        table = new JTable(tableModel);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.getTableHeader().setReorderingAllowed(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // 单选模式
        table.setRowHeight(25); // 设置行高

        // 添加右键菜单
        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem editItem = new JMenuItem("编辑记录");
        JMenuItem deleteItem = new JMenuItem("删除记录");

        editItem.addActionListener(this::editRecord);
        deleteItem.addActionListener(this::deleteRecord);

        popupMenu.add(editItem);
        popupMenu.add(deleteItem);

        table.setComponentPopupMenu(popupMenu);

        // 添加滚动面板
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(1150, 500));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(new EmptyBorder(5, 5, 5, 5));

        // 进度条
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        panel.add(progressBar, BorderLayout.NORTH);

        // 状态栏
        statusBar = new JLabel("就绪");
        panel.add(statusBar, BorderLayout.CENTER);

        return panel;
    }

    private void browseSourceDirectory(ActionEvent e) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setDialogTitle("选择源目录");

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            sourceDirField.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void browseTargetDirectory(ActionEvent e) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setDialogTitle("选择目标目录");

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            targetDirField.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void startScan(ActionEvent e) {
        String sourcePath = sourceDirField.getText().trim();
        if (sourcePath.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请选择源目录", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        File sourceDir = new File(sourcePath);
        if (!sourceDir.exists() || !sourceDir.isDirectory()) {
            JOptionPane.showMessageDialog(this, "源目录无效: " + sourcePath, "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 清空表格
        tableModel.setRowCount(0);

        // 启动后台任务
        SwingWorker<Void, FileRecord> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                boolean recursive = recursiveRadio.isSelected();
                FileScanner scanner = new FileScanner();
                List<FileRecord> files = scanner.scanDirectory(sourceDir.toPath(), recursive);

                int total = files.size();
                
                // 第一阶段：计算所有文件的MD5
                for (int i = 0; i < total; i++) {
                    if (isCancelled()) break;

                    FileRecord file = files.get(i);
                    setProgress((i + 1) * 50 / total); // 前50%进度用于MD5计算

                    // 计算MD5
                    Path fullPath = sourceDir.toPath().resolve(file.getFilePath()).resolve(file.getFileName());
                    try {
                        String md5 = MD5Calculator.calculateMD5(fullPath);
                        file.setMd5Hash(md5);
                    } catch (Exception ex) {
                        System.err.println("计算MD5失败: " + file.getFileName());
                        file.setMd5Hash("error");
                    }

                    // 分类文件类型
                    String fileType = FileClassifier.classify(file.getFileName());
                    file.setFileType(fileType);
                    
                    // 检查数据库中是否已存在（通过文件路径和文件名）
                    try {
                        FileRecord existing = dbManager.findByPath(file.getFilePath(), file.getFileName());
                        if (existing == null) {
                            // 新文件，保存基础信息
                            dbManager.saveFileRecord(file);
                        } else {
                            // 文件已存在，更新MD5和类型
                            existing.setMd5Hash(file.getMd5Hash());
                            existing.setFileType(file.getFileType());
                            dbManager.saveFileRecord(existing);
                            // 使用已存在文件的ID
                            file.setId(existing.getId());
                        }
                    } catch (Exception ex) {
                        // 保存新记录
                        dbManager.saveFileRecord(file);
                    }
                }

                // 第二阶段：分析重复文件关系并更新数据库
                setProgress(60); // 进入第二阶段
                
                // 按MD5分组
                java.util.Map<String, java.util.List<FileRecord>> md5Groups = new java.util.HashMap<>();
                for (FileRecord file : files) {
                    String md5 = file.getMd5Hash();
                    if (!"error".equals(md5) && !md5.isEmpty()) {
                        if (!md5Groups.containsKey(md5)) {
                            md5Groups.put(md5, new java.util.ArrayList<>());
                        }
                        md5Groups.get(md5).add(file);
                    }
                }

                // 分析每组重复文件，更新重复信息
                int processedCount = 0;
                int totalGroups = md5Groups.size();
                
                for (java.util.List<FileRecord> group : md5Groups.values()) {
                    if (isCancelled()) break;

                    if (group.size() > 1) {
                        // 有重复文件
                        int duplicateCount = group.size();
                        
                        // 找出名称最短的文件
                        FileRecord shortest = group.get(0);
                        for (FileRecord file : group) {
                            if (file.getFileName().length() < shortest.getFileName().length()) {
                                shortest = file;
                            }
                        }

                        // 构建重复信息字符串
                        StringBuilder dupInfo = new StringBuilder();
                        for (FileRecord file : group) {
                            if (dupInfo.length() > 0) {
                                dupInfo.append(";");
                            }
                            dupInfo.append(file.getFileName());
                            if (file == shortest) {
                                dupInfo.append("(最短)");
                            }
                        }

                        // 更新该组所有文件的重复信息
                        for (FileRecord file : group) {
                            try {
                                // 从数据库重新获取文件记录
                                FileRecord dbRecord = dbManager.findByPath(file.getFilePath(), file.getFileName());
                                if (dbRecord != null) {
                                    dbRecord.setDuplicateCount(duplicateCount);
                                    dbRecord.setDuplicateInfo(dupInfo.toString());
                                    dbRecord.setShortest(file == shortest);
                                    dbManager.saveFileRecord(dbRecord);
                                }
                            } catch (Exception ex) {
                                System.err.println("更新重复信息失败: " + file.getFileName());
                            }
                        }
                    }
                    
                    processedCount++;
                    setProgress(60 + processedCount * 40 / totalGroups); // 后40%进度用于重复分析
                }

                return null;
            }

            @Override
            protected void process(List<FileRecord> chunks) {
                // 移除此方法，避免重复添加数据
                // 数据已经在done()方法中统一处理
            }

            @Override
            protected void done() {
                try {
                    get();
                    // 扫描完成后，重新从数据库加载所有记录，避免重复
                    loadAllRecords();
                    statusBar.setText("扫描完成，共处理 " + tableModel.getRowCount() + " 个文件");
                    progressBar.setValue(100);
                } catch (Exception e) {
                    statusBar.setText("扫描失败: " + e.getMessage());
                    JOptionPane.showMessageDialog(FileOrganizerSwingGUI.this, 
                        "扫描失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        };

        worker.addPropertyChangeListener(evt -> {
            if ("progress".equals(evt.getPropertyName())) {
                progressBar.setValue((Integer) evt.getNewValue());
            }
        });

        worker.execute();
        statusBar.setText("正在扫描文件...");
        progressBar.setValue(0);
    }

    private void moveFiles(ActionEvent e) {
        String targetPath = targetDirField.getText().trim();
        if (targetPath.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请选择目标目录", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        File targetDir = new File(targetPath);
        if (!targetDir.exists()) {
            int result = JOptionPane.showConfirmDialog(this, 
                "目标目录不存在，是否创建？", "确认", JOptionPane.YES_NO_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                if (!targetDir.mkdirs()) {
                    JOptionPane.showMessageDialog(this, "创建目标目录失败", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } else {
                return;
            }
        }

        // 获取表格中未移动的记录
        java.util.List<Integer> rowsToMove = new java.util.ArrayList<>();
        java.util.List<FileRecord> filesToProcess = new java.util.ArrayList<>();
        
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String status = (String) tableModel.getValueAt(i, 7);
            if ("未移动".equals(status)) {
                rowsToMove.add(i);
                
                // 构建FileRecord对象用于重复检测
                int id = (Integer) tableModel.getValueAt(i, 0);
                String fileName = (String) tableModel.getValueAt(i, 1);
                String filePath = (String) tableModel.getValueAt(i, 2);
                long fileSize = (Long) tableModel.getValueAt(i, 3);
                String md5Hash = (String) tableModel.getValueAt(i, 4);
                String fileType = (String) tableModel.getValueAt(i, 5);
                
                FileRecord record = new FileRecord(filePath, fileName, fileSize, md5Hash, fileType);
                record.setId(id);
                record.setTableRow(i); // 存储行号
                filesToProcess.add(record);
            }
        }

        if (rowsToMove.isEmpty()) {
            JOptionPane.showMessageDialog(this, "没有可移动的文件", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // 按MD5分组，找出重复文件
        java.util.Map<String, java.util.List<FileRecord>> md5Groups = new java.util.HashMap<>();
        for (FileRecord file : filesToProcess) {
            String md5 = file.getMd5Hash();
            if (!md5Groups.containsKey(md5)) {
                md5Groups.put(md5, new java.util.ArrayList<>());
            }
            md5Groups.get(md5).add(file);
        }

        // 找出每组重复文件中名称最短的那个
        java.util.Set<Integer> rowsToActuallyMove = new java.util.HashSet<>();
        java.util.List<String> duplicateInfo = new java.util.ArrayList<>();

        for (String md5 : md5Groups.keySet()) {
            java.util.List<FileRecord> group = md5Groups.get(md5);
            if (group.size() > 1) {
                // 有重复文件，找到名称最短的
                FileRecord shortest = group.get(0);
                for (FileRecord file : group) {
                    if (file.getFileName().length() < shortest.getFileName().length()) {
                        shortest = file;
                    }
                }
                rowsToActuallyMove.add(shortest.getTableRow());
                duplicateInfo.add("重复组 MD5: " + md5.substring(0, 8) + "... (" + group.size() + "个文件)");
                duplicateInfo.add("  移动: " + shortest.getFileName());
                for (FileRecord file : group) {
                    if (file != shortest) {
                        duplicateInfo.add("  保留: " + file.getFileName() + " (名称更长)");
                    }
                }
            } else {
                // 没有重复，直接移动
                rowsToActuallyMove.add(group.get(0).getTableRow());
            }
        }

        // 显示重复文件处理信息
        if (!duplicateInfo.isEmpty()) {
            StringBuilder info = new StringBuilder();
            info.append("发现重复文件，将按以下规则处理：\n\n");
            info.append("规则：重复文件中，只移动名称最短的到目标目录\n");
            info.append("      其他重复文件保留在原目录\n\n");
            for (String line : duplicateInfo) {
                info.append(line).append("\n");
            }
            info.append("\n确定要移动文件吗？");
            
            int confirm = JOptionPane.showConfirmDialog(this, 
                info.toString(), "重复文件处理", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
        } else {
            int confirm = JOptionPane.showConfirmDialog(this, 
                "确定要移动 " + rowsToActuallyMove.size() + " 个文件吗？", "确认", 
                JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
        }

        // 启动后台任务
        SwingWorker<Integer, Void> worker = new SwingWorker<>() {
            @Override
            protected Integer doInBackground() throws Exception {
                int movedCount = 0;
                int total = rowsToActuallyMove.size();

                for (int row : rowsToActuallyMove) {
                    if (isCancelled()) break;

                    int id = (Integer) tableModel.getValueAt(row, 0);
                    String fileName = (String) tableModel.getValueAt(row, 1);
                    String filePath = (String) tableModel.getValueAt(row, 2);
                    String fileType = (String) tableModel.getValueAt(row, 5);

                    setProgress((movedCount + 1) * 100 / total);

                    // 获取源文件路径（修复：处理相对路径）
                    File sourceFile;
                    if (filePath == null || filePath.trim().isEmpty()) {
                        // 如果文件路径为空，使用最后扫描的源目录
                        sourceFile = new File(sourceDirField.getText().trim(), fileName);
                    } else {
                        // 检查是否为相对路径
                        if (!new File(filePath).isAbsolute()) {
                            sourceFile = new File(sourceDirField.getText().trim(), filePath + File.separator + fileName);
                        } else {
                            sourceFile = new File(filePath, fileName);
                        }
                    }

                    // 检查源文件是否存在
                    if (!sourceFile.exists()) {
                        System.err.println("源文件不存在: " + sourceFile.getAbsolutePath());
                        continue; // 跳过不存在的文件
                    }

                    // 创建目标目录（按文件类型分类）
                    File typePath = new File(targetDir, fileType);
                    typePath.mkdirs();

                    // 移动文件
                    File targetFile = new File(typePath, fileName);

                    // 处理重名
                    if (targetFile.exists()) {
                        String baseName = fileName;
                        String extension = "";
                        int lastDot = fileName.lastIndexOf('.');
                        if (lastDot > 0) {
                            extension = fileName.substring(lastDot);
                            baseName = fileName.substring(0, lastDot);
                        }

                        int counter = 1;
                        while (targetFile.exists() && counter < 100) {
                            targetFile = new File(typePath, baseName + "_" + counter + extension);
                            counter++;
                        }
                    }

                    if (Files.move(sourceFile.toPath(), targetFile.toPath()) != null) {
                        // 更新记录
                        FileRecord record = new FileRecord(filePath, fileName, sourceFile.length(), "", fileType);
                        record.setId(id);
                        record.setMoved(true);
                        record.setTargetPath(targetFile.getAbsolutePath());
                        dbManager.saveFileRecord(record);

                        // 更新表格
                        tableModel.setValueAt("已移动", row, 7);
                        tableModel.setValueAt(targetFile.getAbsolutePath(), row, 8);
                        movedCount++;
                    }
                }

                return movedCount;
            }

            @Override
            protected void done() {
                try {
                    int movedCount = get();
                    statusBar.setText("移动完成，共移动 " + movedCount + " 个文件");
                    progressBar.setValue(100);
                    JOptionPane.showMessageDialog(FileOrganizerSwingGUI.this, 
                        "移动完成！共移动 " + movedCount + " 个文件", "完成", 
                        JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception e) {
                    statusBar.setText("移动失败: " + e.getMessage());
                    JOptionPane.showMessageDialog(FileOrganizerSwingGUI.this, 
                        "移动失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        };

        worker.addPropertyChangeListener(evt -> {
            if ("progress".equals(evt.getPropertyName())) {
                progressBar.setValue((Integer) evt.getNewValue());
            }
        });

        worker.execute();
        statusBar.setText("正在移动文件...");
        progressBar.setValue(0);
    }

    private void searchRecords(ActionEvent e) {
        String fileName = searchNameField.getText().trim();
        String fileType = (String) fileTypeCombo.getSelectedItem();
        String status = (String) movedStatusCombo.getSelectedItem();

        Boolean moved = null;
        if ("已移动".equals(status)) {
            moved = true;
        } else if ("未移动".equals(status)) {
            moved = false;
        }

        String fileTypeQuery = "全部".equals(fileType) ? "" : fileType;

        try {
            List<FileRecord> records = dbManager.searchRecords(fileName, fileTypeQuery, moved);
            tableModel.setRowCount(0);
            for (FileRecord record : records) {
                addRecordToTable(record);
            }
            statusBar.setText("查询完成，找到 " + records.size() + " 条记录");
        } catch (Exception ex) {
            statusBar.setText("查询失败: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, "查询失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadAllRecords(ActionEvent e) {
        loadAllRecords();
    }

    private void loadAllRecords() {
        try {
            List<FileRecord> records = dbManager.searchRecords(null, null, null);
            tableModel.setRowCount(0);
            for (FileRecord record : records) {
                addRecordToTable(record);
            }
            statusBar.setText("已加载 " + records.size() + " 条记录");
        } catch (Exception e) {
            statusBar.setText("加载失败: " + e.getMessage());
        }
    }

    private void clearDatabase(ActionEvent e) {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "确定要清空所有记录吗？此操作不可恢复！", "警告", 
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int count = dbManager.clearAllRecords();
                tableModel.setRowCount(0);
                statusBar.setText("已清空 " + count + " 条记录");
                JOptionPane.showMessageDialog(this, "已清空 " + count + " 条记录", "完成", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                statusBar.setText("清空失败: " + ex.getMessage());
                JOptionPane.showMessageDialog(this, "清空失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showStatistics(ActionEvent event) {
        try {
            DatabaseManager.Statistics stats = dbManager.getStatistics();
            
            StringBuilder message = new StringBuilder();
            message.append("【统计信息】\n\n");
            message.append("总文件数: ").append(stats.totalFiles).append("\n");
            message.append("已移动: ").append(stats.movedFiles).append("\n");
            message.append("重复文件: ").append(stats.duplicateFiles).append("\n\n");
            message.append("【文件分类统计】\n");
            
            for (String type : stats.filesByType.keySet()) {
                message.append(type).append(": ").append(stats.filesByType.get(type)).append(" 个\n");
            }

            JOptionPane.showMessageDialog(this, message.toString(), "统计信息", JOptionPane.INFORMATION_MESSAGE);
            statusBar.setText("统计信息已显示");
        } catch (Exception e) {
            statusBar.setText("获取统计信息失败: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "获取统计信息失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addRecordToTable(FileRecord record) {
        String status = record.isMoved() ? "已移动" : "未移动";
        String targetPath = record.getTargetPath() != null ? record.getTargetPath() : "";
        String timeStr = record.getProcessedTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        
        // 重复文件信息显示
        String duplicateInfo = "";
        if (record.getDuplicateCount() > 1) {
            if (record.isShortest()) {
                duplicateInfo = "重复(" + record.getDuplicateCount() + ") - 最短名称";
            } else {
                duplicateInfo = "重复(" + record.getDuplicateCount() + ") - 较长名称";
            }
        }

        tableModel.addRow(new Object[]{
            record.getId(),
            record.getFileName(),
            record.getFilePath(),
            record.getFileSize(),
            record.getMd5Hash(),
            record.getFileType(),
            timeStr,
            status,
            targetPath,
            record.getDuplicateCount() > 0 ? record.getDuplicateCount() : 0,
            duplicateInfo
        });
    }

    private void editRecord(ActionEvent e) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择要编辑的记录", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (Integer) tableModel.getValueAt(selectedRow, 0);
        String fileName = (String) tableModel.getValueAt(selectedRow, 1);
        String filePath = (String) tableModel.getValueAt(selectedRow, 2);
        String fileType = (String) tableModel.getValueAt(selectedRow, 5);
        String status = (String) tableModel.getValueAt(selectedRow, 7);

        // 创建编辑对话框
        JPanel editPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        JTextField nameField = new JTextField(fileName);
        JTextField pathField = new JTextField(filePath);
        String[] fileTypes = {"图片", "视频", "音频", "文档", "压缩", "程序", "网页", "代码", "其他"};
        JComboBox<String> typeCombo = new JComboBox<>(fileTypes);
        typeCombo.setSelectedItem(fileType);
        String[] statuses = {"已移动", "未移动"};
        JComboBox<String> statusCombo = new JComboBox<>(statuses);
        statusCombo.setSelectedItem(status);

        editPanel.add(new JLabel("文件名:"));
        editPanel.add(nameField);
        editPanel.add(new JLabel("路径:"));
        editPanel.add(pathField);
        editPanel.add(new JLabel("类型:"));
        editPanel.add(typeCombo);
        editPanel.add(new JLabel("状态:"));
        editPanel.add(statusCombo);

        int result = JOptionPane.showConfirmDialog(this, editPanel, 
            "编辑记录 ID: " + id, JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            try {
                // 获取其他字段值
                long fileSize = (Long) tableModel.getValueAt(selectedRow, 3);
                String md5Hash = (String) tableModel.getValueAt(selectedRow, 4);

                // 创建更新后的记录
                FileRecord record = new FileRecord(
                    pathField.getText().trim(),
                    nameField.getText().trim(),
                    fileSize,
                    md5Hash,
                    (String) typeCombo.getSelectedItem()
                );
                record.setId(id);
                record.setMoved("已移动".equals(statusCombo.getSelectedItem()));
                
                // 如果是已移动状态，需要保持目标路径
                if (record.isMoved()) {
                    record.setTargetPath((String) tableModel.getValueAt(selectedRow, 8));
                }

                // 更新数据库
                dbManager.saveFileRecord(record);

                // 更新表格
                tableModel.setValueAt(nameField.getText().trim(), selectedRow, 1);
                tableModel.setValueAt(pathField.getText().trim(), selectedRow, 2);
                tableModel.setValueAt(typeCombo.getSelectedItem(), selectedRow, 5);
                tableModel.setValueAt(statusCombo.getSelectedItem(), selectedRow, 7);

                statusBar.setText("记录已更新");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "更新失败: " + ex.getMessage(), 
                    "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteRecord(ActionEvent e) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择要删除的记录", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (Integer) tableModel.getValueAt(selectedRow, 0);
        String fileName = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this, 
            "确定要删除记录: " + fileName + " (ID: " + id + ") 吗？", 
            "确认删除", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean deleted = dbManager.deleteRecord(id);
                if (deleted) {
                    tableModel.removeRow(selectedRow);
                    statusBar.setText("记录已删除");
                } else {
                    JOptionPane.showMessageDialog(this, "删除失败，记录可能不存在", 
                        "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "删除失败: " + ex.getMessage(), 
                    "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        // 设置系统外观
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            FileOrganizerSwingGUI gui = new FileOrganizerSwingGUI();
            gui.setVisible(true);
        });
    }
}