package com.ams.controller;

import com.ams.config.SessionManager;
import com.ams.dao.HoKhauDAO;
import com.ams.dao.HoKhauDAO.HeadChangeMember;
import com.ams.dao.HoKhauDAO.HeadChangeRejected;
import com.ams.dao.HoKhauDAO.HeadChangeSnapshot;
import com.ams.dao.HoKhauDAO.SplitHouseholdMember;
import com.ams.dao.HoKhauDAO.SplitHouseholdRejected;
import com.ams.dao.HoKhauDAO.SplitHouseholdTarget;
import com.ams.model.TaiKhoan;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Window;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class SplitHouseholdDialog extends Dialog<String> {
    private final TextField householdCode = new TextField();
    private final TextField houseNumber = new TextField();
    private final TextField street = new TextField();
    private final TextField ward = new TextField();
    private final TextField district = new TextField();
    private final ComboBox<String> newHead = new ComboBox<>();
    private final Label notice = new Label();
    private final Map<String, TransferRow> rows = new LinkedHashMap<>();
    private boolean saving;

    private record TransferRow(CheckBox choice, TextField relationship, Label headRelationship) {
    }

    SplitHouseholdDialog(Window owner, HeadChangeSnapshot snapshot, HeadChangeMember sourceHead,
                         TaiKhoan actor, HoKhauDAO dao) {
        initOwner(owner);
        setTitle("Tách hộ");
        setResizable(true);
        setResultConverter(button -> null);
        var pane = getDialogPane();
        var bounds = Screen.getScreensForRectangle(owner.getX(), owner.getY(), owner.getWidth(), owner.getHeight())
                .stream().findFirst().orElse(Screen.getPrimary()).getVisualBounds();
        pane.setPrefSize(Math.min(700, bounds.getWidth() - 48), Math.min(690, bounds.getHeight() - 72));
        pane.setMinSize(Math.min(460, pane.getPrefWidth()), Math.min(380, pane.getPrefHeight()));
        Label source = new Label("Hộ nguồn: " + snapshot.householdCode() + " · Chủ hiện tại: " + display(sourceHead));
        source.setWrapText(true);
        pane.setHeader(source);

        VBox members = new VBox(8);
        var sourceHeadRow = new CheckBox(display(sourceHead) + " · Chủ hộ ở lại");
        sourceHeadRow.setDisable(true);
        members.getChildren().add(sourceHeadRow);
        snapshot.members().stream().filter(member -> member.isCandidate(snapshot.currentHead()))
                .forEach(member -> members.getChildren().add(transferRow(member)));
        newHead.setPromptText("Chọn trong nhóm được chuyển");
        newHead.setMaxWidth(Double.MAX_VALUE);
        newHead.setConverter(new StringConverter<>() {
            @Override
            public String toString(String code) {
                return code == null ? "" : rows.get(code).choice().getText();
            }

            @Override
            public String fromString(String text) {
                return null;
            }
        });
        newHead.valueProperty().addListener((observable, previous, selected) -> updateRelationshipFields(true));

        VBox body = new VBox(10,
                labelled("Mã hộ mới", householdCode), labelled("Số nhà", houseNumber),
                labelled("Đường phố", street), labelled("Phường/xã", ward), labelled("Quận/huyện", district),
                labelled("Chủ hộ mới", newHead), new Label("Nhân khẩu chuyển sang hộ mới"), members);
        body.setPadding(new Insets(8, 12, 8, 8));
        ScrollPane scroll = new ScrollPane(body);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        notice.setWrapText(true);
        notice.setStyle("-fx-text-fill: #b91c1c;");
        notice.visibleProperty().bind(notice.textProperty().isNotEmpty());
        notice.managedProperty().bind(notice.visibleProperty());
        VBox content = new VBox(8, scroll, notice);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        pane.setContent(content);

        ButtonType save = new ButtonType("Xác nhận", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancel = new ButtonType("Hủy", ButtonBar.ButtonData.CANCEL_CLOSE);
        pane.getButtonTypes().addAll(save, cancel);
        var saveButton = pane.lookupButton(save);
        var cancelButton = pane.lookupButton(cancel);
        setOnCloseRequest(event -> {
            if (saving) {
                event.consume();
            }
        });
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            event.consume();
            if (saving) {
                return;
            }
            if (!canSave(actor)) {
                notice.setText("Chỉ tài khoản Tổ trưởng đang hoạt động được tách hộ.");
                return;
            }
            String selected = newHead.getValue();
            SplitHouseholdTarget target;
            List<SplitHouseholdMember> transfers;
            try {
                target = new SplitHouseholdTarget(
                        required(householdCode, "Mã hộ mới", 20), required(houseNumber, "Số nhà", 50),
                        required(street, "Đường phố", 100), required(ward, "Phường/xã", 100),
                        required(district, "Quận/huyện", 100));
                if (target.code().equals(snapshot.householdCode())) {
                    throw new IllegalArgumentException("Mã hộ mới phải khác mã hộ nguồn.");
                }
                transfers = readTransfers(selected);
            } catch (IllegalArgumentException failure) {
                notice.setText(failure.getMessage());
                return;
            }
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Hộ nguồn: " + snapshot.householdCode() + "\nHộ mới: " + target.code()
                            + "\nChủ mới: " + display(snapshot.members().stream()
                                    .filter(member -> member.code().equals(selected)).findFirst().orElseThrow())
                            + "\nSố người chuyển: " + transfers.size());
            confirm.initOwner(pane.getScene().getWindow());
            confirm.setHeaderText("Xác nhận tách hộ");
            if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
                return;
            }
            if (!canSave(actor)) {
                notice.setText("Phiên đăng nhập không còn quyền tách hộ.");
                return;
            }
            saving = true;
            saveButton.setDisable(true);
            cancelButton.setDisable(true);
            scroll.setDisable(true);
            notice.setText("Đang tách hộ…");
            Task<Void> task = new Task<>() {
                @Override
                protected Void call() throws Exception {
                    dao.splitHousehold(snapshot, target, selected, transfers, actor.getMaTaiKhoan());
                    return null;
                }
            };
            task.setOnSucceeded(eventDone -> {
                saving = false;
                setResult(target.code());
                close();
            });
            task.setOnFailed(eventFailed -> {
                saving = false;
                saveButton.setDisable(false);
                cancelButton.setDisable(false);
                scroll.setDisable(false);
                Throwable failure = task.getException();
                notice.setText(failure instanceof SplitHouseholdRejected || failure instanceof HeadChangeRejected
                        ? failure.getMessage() : "Không thể xác nhận kết quả. Hãy kiểm tra mã hộ mới trước khi thử lại.");
            });
            Thread.ofVirtual().name("ho-khau-split").start(task);
        });
    }

    private VBox transferRow(HeadChangeMember member) {
        var choice = new CheckBox(display(member));
        var relation = new TextField();
        relation.setPromptText("Nhập quan hệ với chủ hộ mới");
        relation.setAccessibleText("Quan hệ mới của " + display(member));
        var fixed = new Label("Quan hệ mới: Chủ hộ");
        relation.setVisible(false);
        fixed.setVisible(false);
        relation.managedProperty().bind(relation.visibleProperty());
        fixed.managedProperty().bind(fixed.visibleProperty());
        rows.put(member.code(), new TransferRow(choice, relation, fixed));
        choice.selectedProperty().addListener((observable, previous, selected) -> {
            if (selected) {
                newHead.getItems().add(member.code());
            } else {
                if (member.code().equals(newHead.getValue())) {
                    newHead.setValue(null);
                }
                newHead.getItems().remove(member.code());
                relation.clear();
            }
            updateRelationshipFields(false);
        });
        return new VBox(4, choice, new Label("Quan hệ hiện tại: " + member.relationship()), relation, fixed);
    }

    private void updateRelationshipFields(boolean changedHead) {
        rows.forEach((code, row) -> {
            if (changedHead) {
                row.relationship().clear();
            }
            boolean isHead = code.equals(newHead.getValue());
            row.relationship().setVisible(newHead.getValue() != null && row.choice().isSelected() && !isHead);
            row.headRelationship().setVisible(isHead);
        });
    }

    private List<SplitHouseholdMember> readTransfers(String selected) {
        if (newHead.getItems().isEmpty()) {
            throw new IllegalArgumentException("Hãy chọn ít nhất một nhân khẩu để chuyển.");
        }
        if (selected == null || !newHead.getItems().contains(selected)) {
            throw new IllegalArgumentException("Hãy chọn chủ mới trong nhóm được chuyển.");
        }
        List<SplitHouseholdMember> transfers = new ArrayList<>();
        rows.forEach((code, row) -> {
            if (!row.choice().isSelected()) {
                return;
            }
            String relation = code.equals(selected) ? HoKhauDAO.HEAD_RELATIONSHIP
                    : required(row.relationship(), "Quan hệ của " + code, 50);
            if (!code.equals(selected) && HoKhauDAO.HEAD_RELATIONSHIP.equalsIgnoreCase(relation)) {
                throw new IllegalArgumentException("Chỉ chủ hộ mới có quan hệ “Chủ hộ”.");
            }
            transfers.add(new SplitHouseholdMember(code, relation));
        });
        return List.copyOf(transfers);
    }

    private static String required(TextField field, String label, int limit) {
        String value = field.getText().strip();
        if (value.isEmpty() || value.codePointCount(0, value.length()) > limit) {
            field.requestFocus();
            throw new IllegalArgumentException(label + " phải có từ 1 đến " + limit + " ký tự.");
        }
        return value;
    }

    private static boolean canSave(TaiKhoan actor) {
        return actor == SessionManager.getCurrentUser() && actor.isTrangThai()
                && "TO_TRUONG".equals(actor.getVaiTro());
    }

    private static VBox labelled(String name, Control control) {
        Label label = new Label(name);
        label.setLabelFor(control);
        return new VBox(3, label, control);
    }

    private static String display(HeadChangeMember member) {
        return member.name() + " (" + member.code() + ")";
    }
}
