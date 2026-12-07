package com.ams.controller;

import com.ams.config.SessionManager;
import com.ams.dao.HoKhauDAO;
import com.ams.dao.HoKhauDAO.HeadChangeMember;
import com.ams.dao.HoKhauDAO.HeadChangeRejected;
import com.ams.dao.HoKhauDAO.HeadChangeSnapshot;
import com.ams.dao.HoKhauDAO.HouseholdAddress;
import com.ams.dao.HoKhauDAO.HouseholdWriteDenied;
import com.ams.model.HoKhau;
import com.ams.model.NhanKhau;
import com.ams.model.TaiKhoan;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class HoKhauController {
    private static final String MEMBER_HEADING = "Thành viên đang cư trú";

    @FXML private VBox root;
    @FXML private HBox searchBar;
    @FXML private TextField keywordField;
    @FXML private Button addHouseholdButton;
    @FXML private Button editAddressButton;
    @FXML private Button changeHeadButton;
    @FXML private Button splitHouseholdButton;
    @FXML private VBox addForm;
    @FXML private TextField householdCodeField;
    @FXML private TextField houseNumberField;
    @FXML private TextField streetField;
    @FXML private TextField wardField;
    @FXML private TextField districtField;
    @FXML private Label formNotice;
    @FXML private Label addSuccessNotice;
    @FXML private Button saveHouseholdButton;
    @FXML private Button cancelAddButton;
    @FXML private Label accessNotice;
    @FXML private Label memberHeading;
    @FXML private TableView<HoKhau> householdTable;
    @FXML private TableColumn<HoKhau, String> householdIdColumn;
    @FXML private TableColumn<HoKhau, String> headNameColumn;
    @FXML private TableColumn<HoKhau, String> addressColumn;
    @FXML private TableColumn<HoKhau, LocalDate> createdDateColumn;
    @FXML private TableColumn<HoKhau, Integer> residentCountColumn;
    @FXML private TableView<NhanKhau> memberTable;
    @FXML private TableColumn<NhanKhau, String> memberIdColumn;
    @FXML private TableColumn<NhanKhau, String> memberNameColumn;
    @FXML private TableColumn<NhanKhau, String> relationshipColumn;
    @FXML private TableColumn<NhanKhau, String> residenceColumn;

    private final HoKhauDAO dao = new HoKhauDAO();
    private final SimpleBooleanProperty householdDialogActive = new SimpleBooleanProperty();
    private Task<List<HoKhau>> householdTask;
    private Task<List<NhanKhau>> memberTask;
    private String editingMaHo;
    private HouseholdAddress originalAddress;
    private String appliedKeyword = "";

    @FXML
    private void initialize() {
        householdIdColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getMaHo()));
        headNameColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getTenChuHo()));
        addressColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getDiaChiDayDu()));
        createdDateColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getNgayLap()));
        residentCountColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getSoNhanKhau()));
        memberIdColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getMaNhanKhau()));
        memberNameColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getHoTen()));
        relationshipColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getQuanHeChuHo()));
        residenceColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                "TAM_TRU".equals(cell.getValue().getTrangThai()) ? "Tạm trú" : "Thường trú"));
        householdTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        memberTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        memberTable.setPlaceholder(new Label("Chọn một hộ khẩu để xem thành viên."));
        var operationActive = householdDialogActive.or(addForm.managedProperty());
        addHouseholdButton.visibleProperty().bind(addHouseholdButton.managedProperty());
        addHouseholdButton.setManaged(canWrite());
        addHouseholdButton.disableProperty().bind(operationActive);
        editAddressButton.visibleProperty().bind(editAddressButton.managedProperty());
        editAddressButton.setManaged(canWrite());
        editAddressButton.disableProperty().bind(
                householdTable.getSelectionModel().selectedItemProperty().isNull().or(operationActive));
        changeHeadButton.visibleProperty().bind(changeHeadButton.managedProperty());
        changeHeadButton.setManaged(canWrite());
        changeHeadButton.disableProperty().bind(Bindings.createBooleanBinding(() -> {
            HoKhau household = householdTable.getSelectionModel().getSelectedItem();
            return operationActive.get() || household == null
                    || household.getMaChuHo() == null || memberTable.getItems().stream().noneMatch(
                    member -> household.getMaHo().equals(member.getMaHo())
                            && "THUONG_TRU".equals(member.getTrangThai())
                            && !household.getMaChuHo().equals(member.getMaNhanKhau()));
        }, operationActive,
                householdTable.getSelectionModel().selectedItemProperty(), memberTable.getItems()));
        splitHouseholdButton.visibleProperty().bind(splitHouseholdButton.managedProperty());
        splitHouseholdButton.setManaged(canWrite());
        splitHouseholdButton.disableProperty().bind(Bindings.createBooleanBinding(() -> {
            HoKhau selected = householdTable.getSelectionModel().getSelectedItem();
            if (selected == null || selected.getMaChuHo() == null || operationActive.get()) {
                return true;
            }
            var permanentMembers = memberTable.getItems().stream()
                    .filter(member -> selected.getMaHo().equals(member.getMaHo())
                            && "THUONG_TRU".equals(member.getTrangThai()))
                    .map(NhanKhau::getMaNhanKhau).toList();
            return !permanentMembers.contains(selected.getMaChuHo()) || permanentMembers.size() < 2;
        }, operationActive,
                householdTable.getSelectionModel().selectedItemProperty(), memberTable.getItems()));
        addForm.visibleProperty().bind(addForm.managedProperty());
        formNotice.visibleProperty().bind(formNotice.managedProperty());
        addSuccessNotice.visibleProperty().bind(addSuccessNotice.managedProperty());

        if (!canView()) {
            searchBar.setDisable(true);
            householdTable.setPlaceholder(new Label("Tài khoản hiện tại không có quyền xem hộ khẩu."));
            return;
        }
        if (SessionManager.isKeToan()) {
            accessNotice.setText("Chế độ chỉ xem dành cho kế toán");
            accessNotice.setVisible(true);
            accessNotice.setManaged(true);
        }

        householdTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, previous, selected) -> loadMembers(selected));
        root.sceneProperty().addListener((observable, previous, current) -> {
            if (current == null) {
                cancel(householdTask);
                cancel(memberTask);
            }
        });
        loadHouseholds("");
    }

    @FXML
    private void handleSearch() {
        if (canView()) {
            loadHouseholds(keywordField.getText());
        }
    }

    @FXML
    private void handleAddHousehold() {
        if (!canWrite() || addHouseholdButton.isDisabled()) {
            return;
        }
        addSuccessNotice.setManaged(false);
        addForm.setManaged(true);
        householdCodeField.requestFocus();
    }

    @FXML
    private void handleEditAddress() {
        HoKhau selected = householdTable.getSelectionModel().getSelectedItem();
        if (!canWrite() || selected == null || editAddressButton.isDisabled()) {
            return;
        }
        editingMaHo = selected.getMaHo();
        originalAddress = new HouseholdAddress(
                selected.getSoNha(), selected.getDuongPho(), selected.getPhuongXa(), selected.getQuanHuyen());
        householdCodeField.setText(editingMaHo);
        householdCodeField.setEditable(false);
        houseNumberField.setText(selected.getSoNha());
        streetField.setText(selected.getDuongPho());
        wardField.setText(selected.getPhuongXa());
        districtField.setText(selected.getQuanHuyen());
        addSuccessNotice.setManaged(false);
        addForm.setManaged(true);
        houseNumberField.requestFocus();
    }

    @FXML
    private void handleChangeHead() {
        if (!canWrite() || changeHeadButton.isDisabled()) {
            return;
        }
        HoKhau selected = householdTable.getSelectionModel().getSelectedItem();
        TaiKhoan actor = SessionManager.getCurrentUser();
        openHouseholdDialog(selected, actor, () -> dao.loadHeadChange(selected.getMaHo()),
                snapshot -> showHeadChangeDialog(snapshot, actor),
                failure -> showHeadChangeError(headChangeMessage(failure,
                        "Không thể tải dữ liệu đổi chủ hộ. Hãy thử lại.")));
    }

    @FXML
    private void handleSplitHousehold() {
        if (!canWrite() || splitHouseholdButton.isDisabled()) {
            return;
        }
        HoKhau source = householdTable.getSelectionModel().getSelectedItem();
        TaiKhoan actor = SessionManager.getCurrentUser();
        openHouseholdDialog(source, actor, () -> dao.loadSplitHousehold(source.getMaHo()), snapshot -> {
            HeadChangeMember head = snapshot.members().stream()
                    .filter(member -> member.code().equals(snapshot.currentHead())
                            && "THUONG_TRU".equals(member.status()))
                    .findFirst().orElse(null);
            if (head == null || snapshot.members().stream().noneMatch(member -> member.isCandidate(head.code()))) {
                showSplitError("Hộ nguồn cần có chủ hộ hợp lệ và ít nhất một thành viên thường trú khác.");
                return;
            }
            var dialog = new SplitHouseholdDialog(root.getScene().getWindow(), snapshot, head, actor, dao);
            dialog.showAndWait().ifPresent(destination -> {
                addSuccessNotice.setText("Đã tách hộ " + source.getMaHo() + " sang hộ mới " + destination + ".");
                addSuccessNotice.setManaged(true);
                keywordField.clear();
                loadHouseholds("", destination);
            });
        }, failure -> showSplitError(headChangeMessage(failure, "Không thể tải dữ liệu tách hộ. Hãy thử lại.")));
    }

    private void openHouseholdDialog(HoKhau household, TaiKhoan actor, Callable<HeadChangeSnapshot> query,
                                     Consumer<HeadChangeSnapshot> showDialog, Consumer<Throwable> showError) {
        householdDialogActive.set(true);
        Task<HeadChangeSnapshot> task = new Task<>() {
            @Override
            protected HeadChangeSnapshot call() throws Exception {
                return query.call();
            }
        };
        task.setOnSucceeded(event -> finishHouseholdDialog(household, actor, () -> showDialog.accept(task.getValue())));
        task.setOnFailed(event -> finishHouseholdDialog(household, actor, () -> showError.accept(task.getException())));
        task.setOnCancelled(event -> householdDialogActive.set(false));
        Thread.ofVirtual().name("ho-khau-load-dialog").start(task);
    }

    private void finishHouseholdDialog(HoKhau household, TaiKhoan actor, Runnable showDialog) {
        try {
            if (root.getScene() != null && canWrite() && SessionManager.getCurrentUser() == actor
                    && householdTable.getSelectionModel().getSelectedItem() == household) {
                showDialog.run();
            }
        } finally {
            householdDialogActive.set(false);
        }
    }

    private void showSplitError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.initOwner(root.getScene().getWindow());
        alert.setHeaderText("Không thể tách hộ");
        alert.showAndWait();
    }

    private void showHeadChangeDialog(HeadChangeSnapshot snapshot, TaiKhoan actor) {
        HeadChangeMember currentHead = snapshot.members().stream()
                .filter(member -> member.code().equals(snapshot.currentHead())).findFirst().orElse(null);
        List<HeadChangeMember> candidates = snapshot.members().stream()
                .filter(member -> member.isCandidate(snapshot.currentHead())).toList();
        if (currentHead == null || candidates.isEmpty()) {
            showHeadChangeError(currentHead == null
                    ? "Hộ chưa có chủ hợp lệ. Hãy kiểm tra lại thông tin hộ khẩu."
                    : "Hộ không có thành viên thường trú khác đủ điều kiện làm chủ hộ.");
            return;
        }

        Dialog<Void> dialog = new Dialog<>();
        var owner = root.getScene().getWindow();
        dialog.initOwner(owner);
        dialog.setTitle("Đổi chủ hộ");
        dialog.setResizable(true);
        var pane = dialog.getDialogPane();
        var screen = Screen.getScreensForRectangle(owner.getX(), owner.getY(), owner.getWidth(), owner.getHeight())
                .stream().findFirst().orElse(Screen.getPrimary()).getVisualBounds();
        pane.setPrefSize(Math.min(680, screen.getWidth() - 48), Math.min(620, screen.getHeight() - 72));
        pane.setMinSize(Math.min(460, pane.getPrefWidth()), Math.min(390, pane.getPrefHeight()));

        Label household = new Label("Mã hộ: " + snapshot.householdCode());
        household.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        Label head = new Label("Chủ hiện tại: " + currentHead.name() + " (" + currentHead.code() + ")");
        head.setWrapText(true);
        pane.setHeader(new VBox(4, household, head));

        var save = new ButtonType("Xác nhận", ButtonBar.ButtonData.OK_DONE);
        var cancel = new ButtonType("Hủy", ButtonBar.ButtonData.CANCEL_CLOSE);
        pane.getButtonTypes().addAll(save, cancel);
        Button saveButton = (Button) pane.lookupButton(save);
        ComboBox<HeadChangeMember> candidate = new ComboBox<>();
        candidate.setMaxWidth(Double.MAX_VALUE);
        candidate.setVisibleRowCount(8);
        candidate.setPromptText("Chọn nhân khẩu thường trú");
        candidate.setEditable(false);
        candidate.setConverter(new StringConverter<>() {
            @Override
            public String toString(HeadChangeMember member) {
                return member == null ? "" : member.name() + " (" + member.code() + ")";
            }

            @Override
            public HeadChangeMember fromString(String text) {
                return null;
            }
        });
        candidate.getItems().setAll(candidates);
        Label candidateLabel = new Label("Chủ hộ mới");
        candidateLabel.setLabelFor(candidate);
        Label relationshipsLabel = new Label("Quan hệ của các thành viên với chủ hộ mới");
        relationshipsLabel.setStyle("-fx-font-weight: bold;");
        Label chooseCandidate = new Label("Chọn chủ hộ mới để nhập quan hệ của từng thành viên.");
        chooseCandidate.setWrapText(true);
        VBox rows = new VBox(10, chooseCandidate);
        rows.setPadding(new Insets(10));
        ScrollPane relations = new ScrollPane(rows);
        relations.setFitToWidth(true);
        relations.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        relations.setMinHeight(80);
        VBox.setVgrow(relations, Priority.ALWAYS);
        Label notice = new Label();
        notice.setWrapText(true);
        notice.setStyle("-fx-text-fill: #b91c1c;");
        notice.visibleProperty().bind(notice.textProperty().isNotEmpty());
        notice.managedProperty().bind(notice.visibleProperty());
        VBox content = new VBox(8, candidateLabel, candidate, relationshipsLabel, relations, notice);
        pane.setContent(content);

        Map<String, TextField> fields = new LinkedHashMap<>();
        candidate.valueProperty().addListener((observable, previous, selected) -> {
            fields.clear();
            rows.getChildren().clear();
            notice.setText("");
            relations.setVvalue(0);
            if (selected != null) {
                for (HeadChangeMember member : snapshot.members()) {
                    Label name = new Label(member.code() + " · " + member.name());
                    name.setWrapText(true);
                    name.setStyle("-fx-font-weight: bold;");
                    Label current = new Label("Quan hệ hiện tại: " + member.relationship());
                    current.setWrapText(true);
                    VBox row = new VBox(4, name, current);
                    row.setPadding(new Insets(8));
                    row.setStyle("-fx-background-color: #f1f5f9; -fx-background-radius: 4;");
                    if (member.equals(selected)) {
                        row.getChildren().add(new Label("Quan hệ mới: Chủ hộ"));
                    } else {
                        TextField field = new TextField();
                        field.setPromptText("Nhập quan hệ mới");
                        field.setAccessibleText("Quan hệ mới của " + member.name() + " (" + member.code() + ")");
                        row.getChildren().add(field);
                        fields.put(member.code(), field);
                    }
                    rows.getChildren().add(row);
                }
            } else {
                rows.getChildren().add(chooseCandidate);
            }
        });
        SimpleBooleanProperty saving = new SimpleBooleanProperty();
        saveButton.disableProperty().bind(candidate.valueProperty().isNull().or(saving));
        pane.lookupButton(cancel).disableProperty().bind(saving);
        content.disableProperty().bind(saving);
        dialog.setOnCloseRequest(event -> {
            if (saving.get()) {
                event.consume();
            }
        });
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            event.consume();
            if (saving.get() || candidate.getValue() == null) {
                return;
            }
            if (!canWrite() || SessionManager.getCurrentUser() != actor) {
                notice.setText("Chỉ tài khoản Tổ trưởng đang đăng nhập được đổi chủ hộ.");
                return;
            }
            HeadChangeMember newHead = candidate.getValue();
            Map<String, String> relationships = new LinkedHashMap<>();
            try {
                for (var entry : fields.entrySet()) {
                    String value = requiredValue(entry.getValue(), "Quan hệ của " + entry.getKey(), 50);
                    if (HoKhauDAO.HEAD_RELATIONSHIP.equalsIgnoreCase(value)) {
                        entry.getValue().requestFocus();
                        throw new IllegalArgumentException("Chỉ người được chọn có quan hệ “Chủ hộ”.");
                    }
                    relationships.put(entry.getKey(), value);
                }
            } catch (IllegalArgumentException error) {
                notice.setText(error.getMessage());
                return;
            }
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Đổi chủ hộ " + snapshot.householdCode() + " từ " + currentHead.name()
                            + " sang " + newHead.name() + "?");
            confirm.initOwner(dialog.getDialogPane().getScene().getWindow());
            confirm.setHeaderText("Xác nhận đổi chủ hộ");
            if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
                return;
            }
            if (!canWrite() || SessionManager.getCurrentUser() != actor) {
                notice.setText("Phiên đăng nhập không còn quyền đổi chủ hộ.");
                return;
            }
            saveHeadChange(dialog, saving, notice, snapshot, newHead.code(), Map.copyOf(relationships), actor);
        });
        dialog.showAndWait();
    }

    private void saveHeadChange(Dialog<Void> dialog, SimpleBooleanProperty saving, Label notice,
                                HeadChangeSnapshot snapshot, String newHead, Map<String, String> relationships,
                                TaiKhoan actor) {
        saving.set(true);
        notice.setText("Đang lưu thay đổi…");
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                dao.changeHouseholdHead(snapshot, newHead, relationships, actor.getMaTaiKhoan());
                return null;
            }
        };
        task.setOnSucceeded(event -> {
            saving.set(false);
            dialog.close();
            addSuccessNotice.setText("Đã đổi chủ hộ " + snapshot.householdCode() + ".");
            addSuccessNotice.setManaged(true);
            if (root.getScene() != null) {
                keywordField.clear();
                loadHouseholds("", snapshot.householdCode());
            }
        });
        task.setOnFailed(event -> {
            saving.set(false);
            notice.setText(headChangeMessage(task.getException(),
                    "Không thể xác nhận kết quả. Hãy tải lại thông tin hộ trước khi thử lại."));
        });
        Thread.ofVirtual().name("ho-khau-change-head").start(task);
    }

    private void showHeadChangeError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.initOwner(root.getScene().getWindow());
        alert.setHeaderText("Không thể đổi chủ hộ");
        alert.showAndWait();
    }

    private static String headChangeMessage(Throwable error, String fallback) {
        return error instanceof HeadChangeRejected ? error.getMessage() : fallback;
    }

    @FXML
    private void handleCancelAdd() {
        if (saveHouseholdButton.isDisabled()) {
            return;
        }
        for (TextField field : List.of(householdCodeField, houseNumberField, streetField, wardField, districtField)) {
            field.clear();
        }
        formNotice.setManaged(false);
        addForm.setManaged(false);
        editingMaHo = null;
        originalAddress = null;
        householdCodeField.setEditable(true);
    }

    @FXML
    private void handleSaveHousehold() {
        if (!addForm.isManaged() || saveHouseholdButton.isDisabled()) {
            return;
        }
        if (!canWrite()) {
            showFormNotice("Chỉ tài khoản Tổ trưởng được lưu thông tin hộ khẩu.", true);
            return;
        }

        boolean editing = editingMaHo != null;
        HouseholdAddress expectedAddress = originalAddress;
        int actorId = SessionManager.getCurrentUser().getMaTaiKhoan();
        String maHo;
        HouseholdAddress replacement;
        try {
            maHo = editing ? editingMaHo : requiredValue(householdCodeField, "Mã hộ khẩu", 20);
            replacement = new HouseholdAddress(
                    requiredValue(houseNumberField, "Số nhà", 50),
                    requiredValue(streetField, "Đường phố", 100),
                    requiredValue(wardField, "Phường/xã", 100),
                    requiredValue(districtField, "Quận/huyện", 100));
        } catch (IllegalArgumentException exception) {
            showFormNotice(exception.getMessage(), true);
            return;
        }

        setSaving(true);
        showFormNotice("Đang lưu hộ khẩu…", false);
        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() throws Exception {
                return editing
                        ? dao.updateAddress(maHo, expectedAddress, replacement, actorId)
                        : dao.insertHoKhau(maHo, replacement, actorId);
            }
        };
        task.setOnSucceeded(event -> {
            setSaving(false);
            if (!task.getValue()) {
                if (editing) {
                    showFormNotice("Địa chỉ đã thay đổi hoặc hộ không còn tồn tại. "
                            + "Hãy tải lại danh sách rồi mở lại biểu mẫu.", true);
                } else {
                    showFormNotice("Mã hộ khẩu đã tồn tại. Hãy nhập mã khác.", true);
                    householdCodeField.requestFocus();
                }
                return;
            }
            handleCancelAdd();
            addSuccessNotice.setText(editing
                    ? "Đã cập nhật địa chỉ hộ khẩu " + maHo + "."
                    : "Đã thêm hộ khẩu " + maHo + ".");
            addSuccessNotice.setManaged(true);
            if (!editing) {
                keywordField.clear();
            }
            if (root.getScene() != null) {
                loadHouseholds(editing ? appliedKeyword : "", maHo);
            }
        });
        task.setOnFailed(event -> {
            setSaving(false);
            Throwable failure = task.getException();
            showFormNotice(failure instanceof HouseholdWriteDenied ? failure.getMessage()
                    : "Không thể xác nhận đã lưu. Hãy tìm theo mã hộ trước khi thử lại.", true);
        });
        Thread.ofVirtual().name("ho-khau-save").start(task);
    }

    private void setSaving(boolean saving) {
        saveHouseholdButton.setDisable(saving);
        cancelAddButton.setDisable(saving);
        householdCodeField.setEditable(!saving && editingMaHo == null);
        for (TextField field : List.of(houseNumberField, streetField, wardField, districtField)) {
            field.setEditable(!saving);
        }
    }

    private void showFormNotice(String message, boolean error) {
        formNotice.setText(message);
        formNotice.setStyle(error ? "-fx-text-fill: #b91c1c;" : "-fx-text-fill: #475569;");
        formNotice.setManaged(true);
    }

    private static String requiredValue(TextField field, String label, int maxLength) {
        String value = field.getText().strip();
        if (value.isEmpty() || value.codePointCount(0, value.length()) > maxLength) {
            field.requestFocus();
            throw new IllegalArgumentException(label + " phải có từ 1 đến " + maxLength + " ký tự.");
        }
        return value;
    }

    private static boolean canWrite() {
        TaiKhoan user = SessionManager.getCurrentUser();
        return user != null && user.isTrangThai() && "TO_TRUONG".equals(user.getVaiTro());
    }

    private void loadHouseholds(String keyword) {
        loadHouseholds(keyword, null);
    }

    private void loadHouseholds(String keyword, String selectedMaHo) {
        appliedKeyword = keyword;
        cancel(householdTask);
        householdTable.getSelectionModel().clearSelection();
        householdTable.getItems().clear();
        boolean listingAll = keyword.isBlank();
        householdTask = load(householdTable, () -> listingAll ? dao.findAll() : dao.search(keyword),
                "Đang tải danh sách hộ khẩu…",
                listingAll ? "Chưa có hộ khẩu." : "Không tìm thấy hộ khẩu phù hợp.",
                "Không thể tải danh sách hộ khẩu. Hãy thử lại bằng nút Tìm kiếm.");
        if (selectedMaHo != null) {
            Task<List<HoKhau>> task = householdTask;
            var applyRows = task.getOnSucceeded();
            task.setOnSucceeded(event -> {
                applyRows.handle(event);
                if (task == householdTask && root.getScene() != null) {
                    householdTable.getItems().stream()
                            .filter(household -> selectedMaHo.equals(household.getMaHo()))
                            .findFirst().ifPresent(household -> {
                                householdTable.getSelectionModel().select(household);
                                householdTable.scrollTo(household);
                            });
                }
            });
        }
    }

    private void loadMembers(HoKhau household) {
        cancel(memberTask);
        memberTable.getItems().clear();
        if (household == null || !canView()) {
            memberHeading.setText(MEMBER_HEADING);
            memberTable.setPlaceholder(new Label("Chọn một hộ khẩu để xem thành viên."));
            return;
        }
        String maHo = household.getMaHo();
        memberHeading.setText(MEMBER_HEADING + " — " + maHo);
        memberTask = load(memberTable, () -> dao.findMembersByMaHo(maHo),
                "Đang tải thành viên…", "Hộ này không có thành viên đang cư trú.",
                "Không thể tải danh sách thành viên. Hãy tải lại danh sách hộ rồi chọn hộ.");
    }

    private static boolean canView() {
        return SessionManager.isToTruongOrPho() || SessionManager.isKeToan();
    }

    private static <T> Task<List<T>> load(TableView<T> table, Callable<List<T>> query,
                                         String loading, String empty, String failure) {
        Label loadingNotice = new Label(loading);
        table.setPlaceholder(loadingNotice);
        Task<List<T>> task = new Task<>() {
            @Override
            protected List<T> call() throws Exception {
                return query.call();
            }
        };
        task.setOnSucceeded(event -> {
            if (table.getPlaceholder() == loadingNotice) {
                table.setPlaceholder(new Label(empty));
                table.getItems().setAll(task.getValue());
            }
        });
        task.setOnFailed(event -> {
            if (table.getPlaceholder() == loadingNotice) {
                table.setPlaceholder(new Label(failure));
            }
        });
        Thread.ofVirtual().name("ho-khau-read").start(task);
        return task;
    }

    private static void cancel(Task<?> task) {
        if (task != null) {
            task.cancel();
        }
    }
}
