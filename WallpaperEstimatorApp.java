import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;

public class WallpaperEstimatorApp extends JFrame {

    // ===== Room fields (mm) =====
    private final JTextField tfRoomLength = new JTextField("3600"); // 奥行(mm)
    private final JTextField tfRoomWidth  = new JTextField("3600"); // 間口(mm)
    private final JTextField tfRoomHeight = new JTextField("2400"); // 天井高(mm)

    // ===== Standard opening counts =====
    private final JSpinner spWinTallCount   = new JSpinner(new SpinnerNumberModel(0, 0, 100, 1)); // 吐き出し窓 W1650 H2000
    private final JSpinner spWinLowCount    = new JSpinner(new SpinnerNumberModel(0, 0, 100, 1)); // 腰窓     W1650 H1100
    private final JSpinner spDoorCount      = new JSpinner(new SpinnerNumberModel(0, 0, 100, 1)); // 片開きドア W850 H2000
    private final JSpinner spCloset4Count   = new JSpinner(new SpinnerNumberModel(0, 0, 100, 1)); // 4枚折れ戸 W2400 H2300
    private final JSpinner spCloset2Count   = new JSpinner(new SpinnerNumberModel(0, 0, 100, 1)); // 2枚折れ戸 W750  H2300

    // ===== Custom openings table (mm) =====
    private final DefaultTableModel openingsModel = new DefaultTableModel(new Object[]{"幅(mm)", "高さ(mm)", "枚数"}, 0);

    // ===== Extra surfaces (bumps: columns/soffits etc.) table (mm) =====
    private final DefaultTableModel bumpsModel = new DefaultTableModel(new Object[]{"幅(mm)", "高さ(mm)", "枚数"}, 0);

    // ===== Roll / repeat =====
    private final JTextField tfRollWidthMm   = new JTextField("900");   // mm
    private final JTextField tfRollLengthM   = new JTextField("50");    // m
    private final JTextField tfRepeatMm      = new JTextField("400");   // mm

    // ===== Output =====
    private final JTextArea taOutput = new JTextArea(17, 50);
    private final DecimalFormat df2 = new DecimalFormat("#,##0.00");

    public WallpaperEstimatorApp() {
        super("壁紙クロス積算（Swing版）");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        // ---------- LEFT: inputs ----------
        JPanel left = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4,4,4,4);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;

        int row = 0;

        // Room panel
        left.add(sectionLabel("① 部屋寸法（mm）"), pos(gc, 0, row++, 2));
        left.add(labeled("間口（W）", tfRoomWidth), pos(gc, 0, row++, 2));
        left.add(labeled("奥行（L）", tfRoomLength), pos(gc, 0, row++, 2));
        left.add(labeled("天井高（H）", tfRoomHeight), pos(gc, 0, row++, 2));

        // Standard openings
        left.add(sectionLabel("② 標準開口の枚数"), pos(gc, 0, row++, 2));
        left.add(labeledSpinner("吐き出し窓 W1650×H2000", spWinTallCount), pos(gc, 0, row++, 2));
        left.add(labeledSpinner("腰窓　　 W1650×H1100", spWinLowCount),  pos(gc, 0, row++, 2));
        left.add(labeledSpinner("片開ドア  W850 ×H2000", spDoorCount),    pos(gc, 0, row++, 2));
        left.add(labeledSpinner("収納4枚折 W2400×H2300", spCloset4Count), pos(gc, 0, row++, 2));
        left.add(labeledSpinner("収納2枚折 W750 ×H2300", spCloset2Count), pos(gc, 0, row++, 2));

        // Custom openings table
        left.add(sectionLabel("③ 任意の開口（控除）を追加（mm）"), pos(gc, 0, row++, 2));
        left.add(tableWithButtons(openingsModel, "開口を追加", 900, 900), pos(gc, 0, row++, 2));

        // Bumps table
        left.add(sectionLabel("④ でっぱり（袖壁・梁などの追加面）を追加（mm）"), pos(gc, 0, row++, 2));
        left.add(tableWithButtons(bumpsModel, "追加面を追加", 300, 300), pos(gc, 0, row++, 2));

        // Roll settings
        left.add(sectionLabel("⑤ ロール・リピート"), pos(gc, 0, row++, 2));
        left.add(labeled("ロール幅(mm)", tfRollWidthMm), pos(gc, 0, row++, 2));
        left.add(labeled("ロール長(m)",  tfRollLengthM), pos(gc, 0, row++, 2));
        left.add(labeled("リピート(mm)", tfRepeatMm),    pos(gc, 0, row++, 2));

        // Buttons
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btCalc = new JButton("計算");
        JButton btReset = new JButton("リセット");
        btns.add(btCalc);
        btns.add(btReset);
        left.add(btns, pos(gc, 0, row++, 2));

        add(new JScrollPane(left), BorderLayout.WEST);

        // ---------- RIGHT: output ----------
        taOutput.setEditable(false);
        taOutput.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        taOutput.setMargin(new Insets(8,8,8,8));
        add(new JScrollPane(taOutput), BorderLayout.CENTER);

        // ---------- Listeners ----------
        btCalc.addActionListener(e -> calculate());
        btReset.addActionListener(e -> {
            openingsModel.setRowCount(0);
            bumpsModel.setRowCount(0);
            spWinTallCount.setValue(0);
            spWinLowCount.setValue(0);
            spDoorCount.setValue(0);
            spCloset4Count.setValue(0);
            spCloset2Count.setValue(0);
            taOutput.setText("");
        });

        setSize(1100, 700);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private static GridBagConstraints pos(GridBagConstraints base, int x, int y, int w) {
        GridBagConstraints gc = (GridBagConstraints) base.clone();
        gc.gridx = x; gc.gridy = y; gc.gridwidth = w;
        return gc;
    }

    private JPanel labeled(String label, JComponent field) {
        JPanel p = new JPanel(new GridLayout(1, 2, 8, 0));
        p.add(new JLabel(label));
        p.add(field);
        return p;
    }

    private JPanel labeledSpinner(String label, JSpinner spinner) {
        ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField().setColumns(5);
        JPanel p = new JPanel(new GridLayout(1, 2, 8, 0));
        p.add(new JLabel(label));
        p.add(spinner);
        return p;
    }

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(l.getFont().deriveFont(Font.BOLD));
        return l;
    }

    private JPanel tableWithButtons(DefaultTableModel model, String addLabel, int defaultWmm, int defaultHmm) {
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        table.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);

        JScrollPane sp = new JScrollPane(table);
        sp.setPreferredSize(new Dimension(420, 120));

        JButton btAdd = new JButton(addLabel);
        JButton btRemove = new JButton("選択行を削除");

        btAdd.addActionListener(e -> model.addRow(new Object[]{defaultWmm, defaultHmm, 1}));
        btRemove.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) model.removeRow(row);
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        buttons.add(btAdd);
        buttons.add(btRemove);

        JPanel container = new JPanel(new BorderLayout(0, 4));
        container.add(sp, BorderLayout.CENTER);
        container.add(buttons, BorderLayout.SOUTH);
        return container;
    }

    private double mmToM(double mm) {
        return mm / 1000.0;
    }

    private double parseDouble(String s) {
        try {
            return Double.parseDouble(s.trim());
        } catch (Exception e) {
            return 0.0;
        }
    }

    private void calculate() {
        // --- room ---
        double W_mm = parseDouble(tfRoomWidth.getText());
        double L_mm = parseDouble(tfRoomLength.getText());
        double H_mm = parseDouble(tfRoomHeight.getText());
        if (W_mm <= 0 || L_mm <= 0 || H_mm <= 0) {
            JOptionPane.showMessageDialog(this, "部屋寸法（間口・奥行・天井高）をmmで入力してください。", "入力エラー", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double W = mmToM(W_mm);
        double L = mmToM(L_mm);
        double H = mmToM(H_mm);

        double perimeter = 2 * (W + L);     // m
        double ceilingArea = W * L;         // m^2
        double wallGross = perimeter * H;   // m^2

        // --- standard openings (m^2) ---
        double openingsAreaStd = 0.0;
        openingsAreaStd += ((int) spWinTallCount.getValue()) * mmToM(1650) * mmToM(2000);
        openingsAreaStd += ((int) spWinLowCount.getValue())  * mmToM(1650) * mmToM(1100);
        openingsAreaStd += ((int) spDoorCount.getValue())    * mmToM(850)  * mmToM(2000);
        openingsAreaStd += ((int) spCloset4Count.getValue()) * mmToM(2400) * mmToM(2300);
        openingsAreaStd += ((int) spCloset2Count.getValue()) * mmToM(750)  * mmToM(2300);

        // --- custom openings table (m^2) ---
        double openingsAreaCustom = 0.0;
        for (int r = 0; r < openingsModel.getRowCount(); r++) {
            double wmm = toDouble(openingsModel.getValueAt(r, 0));
            double hmm = toDouble(openingsModel.getValueAt(r, 1));
            double qty = toDouble(openingsModel.getValueAt(r, 2));
            if (wmm > 0 && hmm > 0 && qty > 0) {
                openingsAreaCustom += mmToM(wmm) * mmToM(hmm) * qty;
            }
        }
        double openingsArea = openingsAreaStd + openingsAreaCustom;

        // --- bumps table (m^2) ---
        double bumpsArea = 0.0;
        for (int r = 0; r < bumpsModel.getRowCount(); r++) {
            double wmm = toDouble(bumpsModel.getValueAt(r, 0));
            double hmm = toDouble(bumpsModel.getValueAt(r, 1));
            double qty = toDouble(bumpsModel.getValueAt(r, 2));
            if (wmm > 0 && hmm > 0 && qty > 0) {
                bumpsArea += mmToM(wmm) * mmToM(hmm) * qty;
            }
        }

        // --- net wall area ---
        double wallNet = wallGross - openingsArea + bumpsArea;
        if (wallNet < 0) wallNet = 0;

        // --- roll & repeat ---
        double rollWidthM = mmToM(parseDouble(tfRollWidthMm.getText())); // m
        double rollLengthM = parseDouble(tfRollLengthM.getText());       // m
        double repeatM     = mmToM(parseDouble(tfRepeatMm.getText()));   // m

        if (rollWidthM <= 0 || rollLengthM <= 0) {
            JOptionPane.showMessageDialog(this, "ロール幅(mm)・ロール長(m)は正の数で入力してください。", "入力エラー", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 有効ドロップ長（リピートで切上げ）
        double effectiveDropLen = (repeatM > 0) ? Math.ceil(H / repeatM) * repeatM : H;

        // ドロップ面積（1枚ぶん）
        double pieceArea = rollWidthM * effectiveDropLen;

        // 面積法：必要ドロップ枚数（小数点切上げ）
        long piecesByArea = (pieceArea > 0) ? (long) Math.ceil(wallNet / pieceArea) : 0;

        // ロール当たりの取れるドロップ枚数
        long piecesPerRoll = (effectiveDropLen > 0) ? (long) Math.floor(rollLengthM / effectiveDropLen) : 0;
        if (piecesPerRoll <= 0) piecesPerRoll = 1; // 安全側

        // 面積÷ロール面積でも算出（参考）
        double rollArea = rollWidthM * rollLengthM; // m^2
        long rollsByArea = (rollArea > 0) ? (long) Math.ceil(wallNet / rollArea) : 0;

        // ドロップ法のロール本数
        long rollsByPieces = (piecesByArea > 0) ? (long) Math.ceil((double) piecesByArea / piecesPerRoll) : 0;

        // 推奨本数：上記の大きい方
        long rollsRecommended = Math.max(rollsByArea, rollsByPieces);

        // 目安：周長ベースでのドロップ枚数（開口は無視して周長/幅で単純割）
        long dropsByPerimeter = (long) Math.ceil(perimeter / rollWidthM);

        // 出力
        StringBuilder sb = new StringBuilder();
        sb.append("=== 入力値 ===\n");
        sb.append(String.format("間口W: %s mm, 奥行L: %s mm, 天井H: %s mm\n", noComma(tfRoomWidth.getText()), noComma(tfRoomLength.getText()), noComma(tfRoomHeight.getText())));
        sb.append(String.format("周長: %s m, 天井面積: %s m²\n\n", df2.format(perimeter), df2.format(ceilingArea)));

        sb.append("=== 開口控除・でっぱり加算 ===\n");
        sb.append(String.format("壁（総）: %s m²\n", df2.format(wallGross)));
        sb.append(String.format("  標準開口控除: %s m²\n", df2.format(openingsAreaStd)));
        sb.append(String.format("  任意開口控除: %s m²\n", df2.format(openingsAreaCustom)));
        sb.append(String.format("  でっぱり加算: %s m²\n", df2.format(bumpsArea)));
        sb.append(String.format("壁（正味）: %s m²\n\n", df2.format(wallNet)));

        sb.append("=== ロール設定 ===\n");
        sb.append(String.format("ロール幅: %s m, ロール長: %s m, リピート: %s m\n", df2.format(rollWidthM), df2.format(rollLengthM), df2.format(repeatM)));
        sb.append(String.format("有効ドロップ長（リピート丸め）: %s m\n", df2.format(effectiveDropLen)));
        sb.append(String.format("1ドロップ面積: %s m²\n\n", df2.format(pieceArea)));

        sb.append("=== 見積り結果 ===\n");
        sb.append(String.format("面積法：必要ドロップ枚数 ≈ %d 枚\n", piecesByArea));
        sb.append(String.format("ロール当たり取得ドロップ枚数 ≈ %d 枚/本\n", piecesPerRoll));
        sb.append(String.format("ロール本数（面積割） ≈ %d 本\n", rollsByArea));
        sb.append(String.format("ロール本数（ドロップ割） ≈ %d 本\n", rollsByPieces));
        sb.append(String.format("▶ 推奨ロール本数 ≈ %d 本（大きい方を採用）\n\n", rollsRecommended));

        sb.append("=== 参考値 ===\n");
        sb.append(String.format("周長ベースのドロップ枚数（開口無視）: ≈ %d 枚\n", dropsByPerimeter));
        sb.append("※ 実務では巾継ぎ位置・柄合わせ・端材ロスで増減。10%上乗せの安全率を持たせるのが無難。\n");

        taOutput.setText(sb.toString());
        taOutput.setCaretPosition(0);
    }

    private double toDouble(Object val) {
        if (val == null) return 0.0;
        try {
            return Double.parseDouble(val.toString().trim());
        } catch (Exception e) {
            return 0.0;
        }
    }

    private String noComma(String s) {
        return s == null ? "" : s.replace(",", "");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(WallpaperEstimatorApp::new);
    }
}
