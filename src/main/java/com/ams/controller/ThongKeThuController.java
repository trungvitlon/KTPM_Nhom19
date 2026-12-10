package com.ams.controller;

import com.ams.dao.ThongKeThuDAO;
import com.ams.dao.ThongKeThuDAO.DongThu;
import com.ams.dao.ThongKeThuDAO.DotItem;
import com.ams.dao.ThongKeThuDAO.HoItem;
import com.ams.dao.ThongKeThuDAO.TongHop;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDate;
import java.util.List;

public class ThongKeThuController {
    @FXML private ComboBox<DotItem> cbDotThu;
    @FXML private CheckBox chkChuaNop;
    @FXML private Label lblDaThu, lblConThieu, lblHoDaNop, lblHoChuaNop;
    @FXML private ComboBox<HoItem> cbHo;

    @FXML private TableView<DongThu> tblThu;
    @FXML private TableColumn<DongThu, String> colMaHo, colChuHo, colKhoan;
    @FXML private TableColumn<DongThu, Long> colPhaiNop, colDaNop, colConThieu;
    @FXML private TableColumn<DongThu, LocalDate> colNgayNop;

    @FXML private TableView<DongThu> tblLichSu;
    @FXML private TableColumn<DongThu, String> colLsDot, colLsKhoan;
    @FXML private TableColumn<DongThu, Long> colLsPhaiNop, colLsDaNop;
    @FXML private TableColumn<DongThu, LocalDate> colLsNgay;

    private final ThongKeThuDAO dao = new ThongKeThuDAO();

    @FXML
    public void initialize() {
        colMaHo.setCellValueFactory(new PropertyValueFactory<>("maHo"));
        colChuHo.setCellValueFactory(new PropertyValueFactory<>("chuHo"));
        colKhoan.setCellValueFactory(new PropertyValueFactory<>("tenKhoan"));
        colPhaiNop.setCellValueFactory(new PropertyValueFactory<>("phaiNop"));
        colDaNop.setCellValueFactory(new PropertyValueFactory<>("daNop"));
        colConThieu.setCellValueFactory(new PropertyValueFactory<>("conThieu"));
        colNgayNop.setCellValueFactory(new PropertyValueFactory<>("ngayNop"));

        colLsDot.setCellValueFactory(new PropertyValueFactory<>("tenDot"));
        colLsKhoan.setCellValueFactory(new PropertyValueFactory<>("tenKhoan"));
        colLsPhaiNop.setCellValueFactory(new PropertyValueFactory<>("phaiNop"));
        colLsDaNop.setCellValueFactory(new PropertyValueFactory<>("daNop"));
        colLsNgay.setCellValueFactory(new PropertyValueFactory<>("ngayNop"));

        dinhDangTien(colPhaiNop);
        dinhDangTien(colDaNop);
        dinhDangTien(colConThieu);
        dinhDangTien(colLsPhaiNop);
        dinhDangTien(colLsDaNop);

        tblThu.setPlaceholder(new Label("Chọn một đợt thu để xem thống kê"));
        tblLichSu.setPlaceholder(new Label("Chọn một hộ khẩu để tra cứu"));

        try {
            cbDotThu.setItems(FXCollections.observableArrayList(dao.layDanhSachDot()));
            cbHo.setItems(FXCollections.observableArrayList(dao.layDanhSachHo()));
        } catch (Exception e) {
            loi("Không tải được dữ liệu ban đầu: " + e.getMessage());
        }
        cbDotThu.setOnAction(e -> taiThongKe());
        chkChuaNop.setOnAction(e -> taiThongKe());
        cbHo.setOnAction(e -> onTraCuuHo());
    }

    /** Hiển thị số tiền dạng 216,000 và căn phải */
    private void dinhDangTien(TableColumn<DongThu, Long> col) {
        col.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(Long v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("%,d", v));
                setStyle("-fx-alignment: CENTER-RIGHT;");
            }
        });
    }

    private void taiThongKe() {
        DotItem dot = cbDotThu.getValue();
        if (dot == null) return;
        try {
            TongHop t = dao.tongHop(dot.getMaDot());
            lblDaThu.setText("Đã thu: " + String.format("%,d", t.daThu) + " đ");
            lblConThieu.setText("Còn thiếu: " + String.format("%,d", t.conThieu) + " đ");
            lblHoDaNop.setText("Hộ đã nộp: " + t.soHoDaNop);
            lblHoChuaNop.setText("Hộ chưa nộp đủ: " + t.soHoChuaNop);
            tblThu.setItems(FXCollections.observableArrayList(
                    dao.danhSachTheoDot(dot.getMaDot(), chkChuaNop.isSelected())));
        } catch (Exception e) {
            loi("Lỗi thống kê: " + e.getMessage());
        }
    }

    @FXML
    private void onTraCuuHo() {
        HoItem ho = cbHo.getValue();
        if (ho == null) {
            canhBao("Vui lòng chọn một hộ khẩu.");
            return;
        }
        try {
            List<DongThu> ds = dao.lichSuTheoHo(ho.getMaHo());
            tblLichSu.setItems(FXCollections.observableArrayList(ds));
            if (ds.isEmpty()) {
                canhBao("Hộ " + ho.getMaHo() + " chưa có khoản thu nào trong hệ thống.");
            }
        } catch (Exception e) {
            loi("Lỗi tra cứu: " + e.getMessage());
        }
    }

    @FXML
    private void onXuatExcel() {
        DotItem dot = cbDotThu.getValue();
        if (dot == null) {
            canhBao("Vui lòng chọn đợt thu trước khi xuất Excel.");
            return;
        }
        List<DongThu> ds = tblThu.getItems();
        if (ds.isEmpty()) {
            canhBao("Không có dữ liệu để xuất.");
            return;
        }

        FileChooser fc = new FileChooser();
        fc.setInitialFileName("bao_cao_thu_phi_" + dot.getMaDot() + ".xlsx");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Excel (*.xlsx)", "*.xlsx"));
        File f = fc.showSaveDialog(tblThu.getScene().getWindow());
        if (f == null) return;

        try (Workbook wb = new XSSFWorkbook(); FileOutputStream out = new FileOutputStream(f)) {
            TongHop th = dao.tongHop(dot.getMaDot());
            Sheet sh = wb.createSheet("Thu phí");

            Font bold = wb.createFont();
            bold.setBold(true);
            CellStyle headStyle = wb.createCellStyle();
            headStyle.setFont(bold);

            DataFormat df = wb.createDataFormat();
            CellStyle moneyStyle = wb.createCellStyle();
            moneyStyle.setDataFormat(df.getFormat("#,##0"));
            CellStyle moneyBold = wb.createCellStyle();
            moneyBold.setDataFormat(df.getFormat("#,##0"));
            moneyBold.setFont(bold);

            int r = 0;
            Cell title = sh.createRow(r++).createCell(0);
            title.setCellValue("BÁO CÁO THU PHÍ - " + dot);
            title.setCellStyle(headStyle);
            r++;

            // Phần tổng hợp toàn đợt
            String[] nhan = {"Tổng đã thu (đ)", "Tổng còn thiếu - phí bắt buộc (đ)",
                    "Số hộ đã nộp", "Số hộ chưa nộp đủ"};
            long[] giaTri = {th.daThu, th.conThieu, th.soHoDaNop, th.soHoChuaNop};
            for (int i = 0; i < nhan.length; i++) {
                Row row = sh.createRow(r++);
                Cell a = row.createCell(2);
                a.setCellValue(nhan[i]);
                a.setCellStyle(headStyle);
                Cell b = row.createCell(3);
                b.setCellValue(giaTri[i]);
                b.setCellStyle(moneyStyle);
            }
            r++;

            // Tiêu đề bảng chi tiết
            String[] heads = {"Mã hộ", "Chủ hộ", "Khoản thu", "Phải nộp", "Đã nộp", "Còn thiếu", "Ngày nộp"};
            Row hr = sh.createRow(r++);
            for (int i = 0; i < heads.length; i++) {
                Cell c = hr.createCell(i);
                c.setCellValue(heads[i]);
                c.setCellStyle(headStyle);
            }

            // Dữ liệu chi tiết
            long tongPhai = 0, tongDa = 0, tongThieu = 0;
            for (DongThu d : ds) {
                Row row = sh.createRow(r++);
                row.createCell(0).setCellValue(d.getMaHo());
                row.createCell(1).setCellValue(d.getChuHo() == null ? "" : d.getChuHo());
                row.createCell(2).setCellValue(d.getTenKhoan());
                Cell c3 = row.createCell(3);
                c3.setCellValue(d.getPhaiNop());
                c3.setCellStyle(moneyStyle);
                Cell c4 = row.createCell(4);
                c4.setCellValue(d.getDaNop());
                c4.setCellStyle(moneyStyle);
                Cell c5 = row.createCell(5);
                c5.setCellValue(d.getConThieu());
                c5.setCellStyle(moneyStyle);
                row.createCell(6).setCellValue(d.getNgayNop() == null ? "" : d.getNgayNop().toString());
                tongPhai += d.getPhaiNop();
                tongDa += d.getDaNop();
                tongThieu += d.getConThieu();
            }

            // Dòng tổng cộng của bảng đang xuất
            Row tong = sh.createRow(r + 1);
            Cell t0 = tong.createCell(0);
            t0.setCellValue("TỔNG CỘNG");
            t0.setCellStyle(headStyle);
            Cell t3 = tong.createCell(3);
            t3.setCellValue(tongPhai);
            t3.setCellStyle(moneyBold);
            Cell t4 = tong.createCell(4);
            t4.setCellValue(tongDa);
            t4.setCellStyle(moneyBold);
            Cell t5 = tong.createCell(5);
            t5.setCellValue(tongThieu);
            t5.setCellStyle(moneyBold);

            for (int i = 0; i < heads.length; i++) sh.autoSizeColumn(i);
            wb.write(out);
            thongTin("Đã xuất file: " + f.getAbsolutePath());
        } catch (Exception e) {
            loi("Lỗi xuất file: " + e.getMessage());
        }
    }

    private void loi(String m) { new Alert(Alert.AlertType.ERROR, m).show(); }
    private void canhBao(String m) { new Alert(Alert.AlertType.WARNING, m).show(); }
    private void thongTin(String m) { new Alert(Alert.AlertType.INFORMATION, m).show(); }
}