import javax.swing.*;
import java.awt.*;
import java.text.DecimalFormat;

public class SimpleWallCeilingCalc extends JFrame {

    private final JTextField tfWidth = new JTextField("3600");   // 間口(mm)
    private final JTextField tfLength = new JTextField("3600");  // 奥行(mm)
    private final JTextField tfHeight = new JTextField("2400");  // 天井高(mm)
    private final JTextArea taResult = new JTextArea(5, 30);

    public SimpleWallCeilingCalc() {
        setTitle("Wallpaper");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // --- 入力部 ---
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 8, 8));
        inputPanel.add(new JLabel("間口（幅・㎜）"));
        inputPanel.add(tfWidth);
        inputPanel.add(new JLabel("奥行（長さ・㎜）"));
        inputPanel.add(tfLength);
        inputPanel.add(new JLabel("天井高（㎜）"));
        inputPanel.add(tfHeight);

        JButton btnCalc = new JButton("計算");
        inputPanel.add(btnCalc);

        add(inputPanel, BorderLayout.NORTH);

        // --- 結果表示 ---
        taResult.setEditable(false);
        taResult.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        add(new JScrollPane(taResult), BorderLayout.CENTER);

        btnCalc.addActionListener(e -> calculate());

        setSize(400, 250);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void calculate() {
        double width  = parse(tfWidth.getText()) / 1000.0;   // mm → m
        double length = parse(tfLength.getText()) / 1000.0;
        double height = parse(tfHeight.getText()) / 1000.0;

        double wallArea = 2 * (width + length) * height; // 壁4面
        double ceilingArea = width * length;             // 天井

        DecimalFormat df = new DecimalFormat("#,##0.00");

        String result = "=== 結果 ===\n"
                + "壁面積（4面合計）： " + df.format(wallArea) + " ㎡\n"
                + "天井面積　　　　： " + df.format(ceilingArea) + " ㎡\n"
                + "総合計　　　　　： " + df.format(wallArea + ceilingArea) + " ㎡";

        taResult.setText(result);
    }

    private double parse(String s) {
        try {
            return Double.parseDouble(s.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    public static void main(String[] args) {
        // ===== フォントを強制設定 =====
        try {
            Font jpFont = new Font("MS UI Gothic", Font.PLAIN, 14);
            java.util.Enumeration<Object> keys = UIManager.getDefaults().keys();
            while (keys.hasMoreElements()) {
                Object key = keys.nextElement();
                Object value = UIManager.get(key);
                if (value instanceof Font) {
                    UIManager.put(key, jpFont);
                }
            }
        } catch (Exception e) {
            // フォント設定に失敗してもスルー
        }

        SwingUtilities.invokeLater(SimpleWallCeilingCalc::new);
    }
}

