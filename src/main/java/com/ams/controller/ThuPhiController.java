package com.ams.controller;

import com.ams.config.SessionManager;
import com.ams.dao.*;
import com.ams.model.*;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.function.Function;

public class ThuPhiController {
    @FXML private VBox root;
    private final KhoanThuDAO fees = new KhoanThuDAO();
    private final DotThuDAO periods = new DotThuDAO();
    private final ChiTietThuDAO payments = new ChiTietThuDAO();
    private final TableView<KhoanThu> feeTable = new TableView<>();
    private final TableView<DotThu> periodTable = new TableView<>();
    private final TableView<ChiTietThu> paymentTable = new TableView<>();
    private final ComboBox<DotThu> period = new ComboBox<>();
    private final ComboBox<KhoanThu> fee = new ComboBox<>();
    private final TextField search = new TextField();
    private final TextField household = new TextField();
    private final TextField amount = new TextField();
    private final TextField note = new TextField();
    private final DatePicker paymentDate = new DatePicker(LocalDate.now());
    private final Label collected = new Label("0 ₫");

    @FXML public void initialize() {
        if (!SessionManager.isKeToan()) throw new SecurityException("Chỉ kế toán được mở màn hình thu phí.");
        column(feeTable, "Mã khoản", KhoanThu::getMaKhoanThu);
        column(feeTable, "Tên khoản thu", KhoanThu::getTenKhoanThu);
        column(feeTable, "Loại", k -> "BAT_BUOC".equals(k.getLoai()) ? "Bắt buộc" : "Đóng góp");
        column(feeTable, "Đơn giá (VNĐ)", k -> money(k.getDonGia()));
        column(feeTable, "Đơn vị", KhoanThu::getDonVi);
        column(periodTable, "Mã đợt", DotThu::getMaDotThu);
        column(periodTable, "Tên đợt", DotThu::getTenDot);
        column(periodTable, "Năm", DotThu::getNamThu);
        column(periodTable, "Bắt đầu", DotThu::getNgayBatDau);
        column(periodTable, "Hạn nộp", DotThu::getHanNop);
        column(paymentTable, "Mã hộ", ChiTietThu::getMaHo);
        column(paymentTable, "Khoản thu", ChiTietThu::getMaKhoanThu);
        column(paymentTable, "Nhân khẩu tính", ChiTietThu::getSoNhanKhauTinh);
        column(paymentTable, "Phải nộp (VNĐ)", r -> money(r.getSoTienPhaiNop()));
        column(paymentTable, "Đã nộp (VNĐ)", r -> money(r.getSoTienDaNop()));
        column(paymentTable, "Ngày nộp gần nhất", ChiTietThu::getNgayNop);
        column(paymentTable, "Người thu", ChiTietThu::getNguoiThu);
        column(paymentTable, "Ghi chú gần nhất", ChiTietThu::getGhiChu);
        period.setConverter(converter(d -> d.getMaDotThu() + " — " + d.getTenDot()));
        fee.setConverter(converter(k -> k.getMaKhoanThu() + " — " + k.getTenKhoanThu()));
        period.setOnAction(e -> run(this::reloadPayments));
        search.setPromptText("Tìm mã hộ hoặc tên chủ hộ"); search.setPrefColumnCount(22);
        search.setOnAction(e -> run(this::reloadPayments));
        household.setPromptText("Mã hộ nộp tiền"); amount.setPromptText("Số tiền nộp thêm (VNĐ)");
        note.setPromptText("Ghi chú");
        paymentTable.getSelectionModel().selectedItemProperty().addListener((o, old, row) -> {
            if (row != null) {
                household.setText(row.getMaHo());
                fee.getItems().stream().filter(k -> k.getMaKhoanThu().equals(row.getMaKhoanThu())).findFirst().ifPresent(fee::setValue);
            }
        });
        period.setPrefWidth(300); fee.setPrefWidth(300);
        period.setPromptText("Chọn đợt thu");
        FlowPane filters = new FlowPane(10, 10, period, search,
                button("Tìm", this::reloadPayments), button("Lập danh sách", this::generate));
        filters.setAlignment(javafx.geometry.Pos.BOTTOM_LEFT);
        Region toolbarSpace = new Region(); HBox.setHgrow(toolbarSpace, Priority.ALWAYS);
        HBox paymentActions = new HBox(12, styled("Danh sách thu", "section-title"), toolbarSpace,
                primary("+  Ghi nhận nộp tiền", () -> form("Ghi nhận nộp tiền",
                    new String[]{"Mã hộ", "Khoản thu", "Nộp thêm (VNĐ)", "Ngày nộp", "Ghi chú"},
                    new javafx.scene.Node[]{household, fee, amount, paymentDate, note}, this::pay)));
        paymentActions.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        collected.getStyleClass().add("muted");
        VBox paymentPane = new VBox(18, paymentActions, filters, paymentTable, collected);
        paymentPane.getStyleClass().add("content-card");
        VBox.setVgrow(paymentTable, Priority.ALWAYS);
        TabPane tabs = new TabPane(
                tab("Khoản thu", pane(feeTable, primary("+  Thêm khoản thu", () -> editFee(null)), button("Chỉnh sửa", () -> editFee(selected(feeTable))))),
                tab("Đợt thu", pane(periodTable, primary("+  Thêm đợt thu", () -> editPeriod(null)), button("Chỉnh sửa", () -> editPeriod(selected(periodTable))))),
                tab("Thu tiền", paymentPane));
        for (TableView<?> table : new TableView<?>[]{feeTable, periodTable, paymentTable}) {
            table.setMinWidth(0);
            table.setMinHeight(120);
            table.setFixedCellSize(48);
            table.setPlaceholder(styled("Chưa có dữ liệu để hiển thị", "muted"));
        }
        feeTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        periodTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        feeTable.getColumns().get(1).setPrefWidth(310);
        feeTable.getColumns().get(4).setPrefWidth(220);
        root.getChildren().addAll(styled("Thu phí & đóng góp", "page-title"), tabs);
        VBox.setVgrow(tabs, Priority.ALWAYS);
        tabs.setMinWidth(0); tabs.setMinHeight(0);
        run(this::reload);
    }

    private void reload() throws SQLException {
        String id = period.getValue() == null ? null : period.getValue().getMaDotThu();
        feeTable.getItems().setAll(fees.findAll()); fee.getItems().setAll(feeTable.getItems());
        periodTable.getItems().setAll(periods.findAll()); period.getItems().setAll(periodTable.getItems());
        period.getItems().stream().filter(d -> d.getMaDotThu().equals(id)).findFirst().ifPresent(period::setValue);
        if (period.getValue() == null && !period.getItems().isEmpty()) period.getSelectionModel().selectFirst();
        reloadPayments();
    }

    private void reloadPayments() throws SQLException {
        paymentTable.getItems().clear();
        if (period.getValue() != null) paymentTable.getItems().setAll(payments.findByDot(period.getValue().getMaDotThu(), search.getText()));
        collected.setText(paymentTable.getItems().size() + " khoản thu    ·    Đã thu: " + money(paymentTable.getItems().stream().mapToLong(ChiTietThu::getSoTienDaNop).sum()) + " ₫");
    }

    private String periodId() {
        if (period.getValue() == null) throw new IllegalArgumentException("Chọn đợt thu trước.");
        return period.getValue().getMaDotThu();
    }

    private void generate() throws SQLException {
        String id = periodId();
        if (!confirm("Lập danh sách phí vệ sinh cho đợt " + id + "? Các dòng đã có được giữ nguyên.")) return;
        int count = payments.generateSanitation(id); reloadPayments();
        new Alert(Alert.AlertType.INFORMATION, "Đã thêm " + count + " hộ vào danh sách.").showAndWait();
    }

    private void pay() throws SQLException {
        String id = periodId();
        if (fee.getValue() == null) throw new IllegalArgumentException("Chọn khoản thu.");
        long value = number(amount.getText());
        if (!confirm("Ghi nhận nộp thêm " + value + " VNĐ cho hộ " + household.getText() + "?")) return;
        payments.recordPayment(id, household.getText(), fee.getValue().getMaKhoanThu(), value, paymentDate.getValue(), note.getText());
        amount.clear(); note.clear(); reloadPayments();
        new Alert(Alert.AlertType.INFORMATION, "Đã ghi nhận nộp tiền.").showAndWait();
    }

    private void editFee(KhoanThu old) {
        TextField id = new TextField(old == null ? "" : old.getMaKhoanThu()); id.setDisable(old != null);
        TextField name = new TextField(old == null ? "" : old.getTenKhoanThu());
        ComboBox<String> type = new ComboBox<>(FXCollections.observableArrayList("BAT_BUOC", "DONG_GOP"));
        type.setValue(old == null ? "DONG_GOP" : old.getLoai());
        TextField price = new TextField(old == null ? "0" : Long.toString(old.getDonGia()));
        TextField unit = new TextField(old == null ? "VNĐ" : old.getDonVi());
        form("Khoản thu", new String[]{"Mã khoản", "Tên khoản", "Loại", "Đơn giá", "Đơn vị"},
                new javafx.scene.Node[]{id,name,type,price,unit}, () -> {
                    KhoanThu k = new KhoanThu(); k.setMaKhoanThu(id.getText()); k.setTenKhoanThu(name.getText());
                    k.setLoai(type.getValue()); k.setDonGia(number(price.getText())); k.setDonVi(unit.getText());
                    fees.save(k, old == null); reload();
                });
    }

    private void editPeriod(DotThu old) {
        TextField id = new TextField(old == null ? "" : old.getMaDotThu()); id.setDisable(old != null);
        TextField name = new TextField(old == null ? "" : old.getTenDot());
        TextField year = new TextField(Integer.toString(old == null ? LocalDate.now().getYear() : old.getNamThu()));
        DatePicker start = new DatePicker(old == null ? LocalDate.now() : old.getNgayBatDau());
        DatePicker end = new DatePicker(old == null ? LocalDate.now().plusMonths(1) : old.getHanNop());
        form("Đợt thu", new String[]{"Mã đợt", "Tên đợt", "Năm thu", "Bắt đầu", "Hạn nộp"},
                new javafx.scene.Node[]{id,name,year,start,end}, () -> {
                    DotThu d = new DotThu(); d.setMaDotThu(id.getText()); d.setTenDot(name.getText());
                    long y = number(year.getText());
                    if (y > 9999) throw new IllegalArgumentException("Năm thu tối đa 9999.");
                    d.setNamThu((int)y); d.setNgayBatDau(start.getValue()); d.setHanNop(end.getValue());
                    periods.save(d, old == null); reload();
                });
    }

    private void form(String title, String[] labels, javafx.scene.Node[] inputs, Action save) {
        Dialog<ButtonType> dialog = new Dialog<>(); dialog.setTitle(title);
        dialog.initOwner(root.getScene().getWindow());
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/com/ams/css/thu_phi.css").toExternalForm());
        // Let JavaFX measure the dialog before showing it. Window dimensions in
        // onShown can still be NaN; assigning them collapses the native dialog.
        var owner = root.getScene().getWindow();
        var bounds = javafx.stage.Screen.getScreensForRectangle(owner.getX(), owner.getY(), 1, 1)
                .stream().findFirst().orElse(javafx.stage.Screen.getPrimary()).getVisualBounds();
        dialog.getDialogPane().setPrefWidth(Math.min(520, bounds.getWidth() * 0.85));
        GridPane grid = new GridPane(); grid.setHgap(12); grid.setVgap(12);
        for (int i=0; i<labels.length; i++) {
            grid.add(new Label(labels[i]),0,i); grid.add(inputs[i],1,i);
            if (inputs[i] instanceof javafx.scene.layout.Region region) region.setMaxWidth(Double.MAX_VALUE);
            GridPane.setHgrow(inputs[i], Priority.ALWAYS);
        }
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        ((Button) dialog.getDialogPane().lookupButton(ButtonType.OK)).setText("Lưu");
        ((Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL)).setText("Hủy");
        dialog.getDialogPane().lookupButton(ButtonType.OK).addEventFilter(javafx.event.ActionEvent.ACTION, e -> {
            try { save.run(); } catch (Exception ex) { e.consume(); error(ex); }
        });
        dialog.showAndWait();
    }

    private static <T> T selected(TableView<T> table) {
        T value = table.getSelectionModel().getSelectedItem();
        if (value == null) throw new IllegalArgumentException("Chọn một dòng để sửa.");
        return value;
    }
    private static long number(String value) {
        try { return Long.parseLong(value.strip()); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Nhập số nguyên VNĐ, không dùng dấu phân cách."); }
    }
    private static <T> void column(TableView<T> table, String name, Function<T, ?> getter) {
        TableColumn<T,Object> col = new TableColumn<>(name);
        col.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(getter.apply(c.getValue())));
        col.setPrefWidth(145); table.getColumns().add(col);
    }
    private static <T> StringConverter<T> converter(Function<T,String> display) {
        return new StringConverter<>() {
            public String toString(T value) { return value == null ? "" : display.apply(value); }
            public T fromString(String value) { throw new UnsupportedOperationException(); }
        };
    }
    private Button button(String text, Action action) {
        Button b = new Button(text); b.setOnAction(e -> run(action)); return b;
    }
    private Button primary(String text, Action action) {
        Button b = button(text, action); b.getStyleClass().add("primary-button"); return b;
    }
    private static String money(long value) { return String.format(java.util.Locale.forLanguageTag("vi-VN"), "%,d", value); }
    private static Label styled(String text, String style) {
        Label label = new Label(text); label.getStyleClass().add(style); return label;
    }
    private static VBox pane(TableView<?> table, Button... buttons) {
        VBox box = new VBox(18, new HBox(10, buttons), table);
        box.getStyleClass().add("content-card"); VBox.setVgrow(table, Priority.ALWAYS); return box;
    }
    private static Tab tab(String title, javafx.scene.Node content) {
        Tab tab = new Tab(title, content); tab.setClosable(false); return tab;
    }
    private static boolean confirm(String text) {
        return new Alert(Alert.AlertType.CONFIRMATION, text, ButtonType.OK, ButtonType.CANCEL).showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }
    private void run(Action action) { try { action.run(); } catch (Exception e) { error(e); } }
    private void error(Exception e) {
        String message = e.getMessage();
        if (e instanceof SQLException sql) {
            message = switch (sql.getSQLState() == null ? "" : sql.getSQLState()) {
                case "23505" -> "Mã đã tồn tại. Vui lòng dùng mã khác.";
                case "23503" -> "Mã hộ, khoản thu hoặc đợt thu không tồn tại.";
                default -> "Không thể lưu hoặc tải dữ liệu. Kiểm tra kết nối cơ sở dữ liệu.";
            };
        }
        new Alert(Alert.AlertType.ERROR, message == null ? "Thao tác thất bại." : message).showAndWait();
    }
    @FunctionalInterface private interface Action { void run() throws Exception; }
}
