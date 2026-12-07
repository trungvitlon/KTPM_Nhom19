package com.ams.dao;

import com.ams.config.DatabaseConfig;
import com.ams.model.HoKhau;
import com.ams.model.NhanKhau;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class HoKhauDAO {
    public static final String HEAD_RELATIONSHIP = "Chủ hộ";
    private static final String TRANG_THAI_DANG_CU_TRU = "trang_thai IN ('THUONG_TRU', 'TAM_TRU')";

    private static final String SELECT_HO_KHAU = """
            SELECT h.ma_ho, h.ma_chu_ho, chu_ho.ho_ten AS ten_chu_ho,
                   h.so_nha, h.duong_pho, h.phuong_xa, h.quan_huyen, h.ngay_lap,
                   (SELECT COUNT(*)
                    FROM nhan_khau
                    WHERE ma_ho = h.ma_ho AND %s) AS so_nhan_khau
            FROM ho_khau h
            LEFT JOIN nhan_khau chu_ho
                ON chu_ho.ma_nhan_khau = h.ma_chu_ho AND chu_ho.ma_ho = h.ma_ho
            """.formatted(TRANG_THAI_DANG_CU_TRU);

    private static final String SEARCH_HO_KHAU = SELECT_HO_KHAU + """
            WHERE strpos(lower(h.ma_ho), lower(?)) > 0
               OR strpos(lower(chu_ho.ho_ten), lower(?)) > 0
               OR strpos(lower(concat(h.so_nha, ' ', h.duong_pho, ', ',
                                      h.phuong_xa, ', ', h.quan_huyen)), lower(?)) > 0
            ORDER BY h.ma_ho
            """;

    private static final String SELECT_THANH_VIEN = """
            SELECT ma_nhan_khau, ma_ho, ho_ten, bi_danh, ngay_sinh, gioi_tinh,
                   noi_sinh, nguyen_quan, dan_toc, nghe_nghiep, noi_lam_viec,
                   so_cccd, ngay_cap_cccd, noi_cap_cccd, noi_thuong_tru_truoc,
                   quan_he_chu_ho, trang_thai
            FROM nhan_khau
            WHERE ma_ho = ? AND %s
            ORDER BY ho_ten, ma_nhan_khau
            """.formatted(TRANG_THAI_DANG_CU_TRU);

    public List<HoKhau> findAll() throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_HO_KHAU + "ORDER BY h.ma_ho")) {
            return readHoKhau(statement);
        }
    }

    public List<HoKhau> search(String keyword) throws SQLException {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }

        String term = keyword.strip();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(SEARCH_HO_KHAU)) {
            statement.setString(1, term);
            statement.setString(2, term);
            statement.setString(3, term);
            return readHoKhau(statement);
        }
    }

    public List<NhanKhau> findMembersByMaHo(String maHo) throws SQLException {
        List<NhanKhau> members = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_THANH_VIEN)) {
            statement.setString(1, maHo);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    members.add(mapNhanKhau(rows));
                }
            }
        }
        return members;
    }

    public record HouseholdAddress(String houseNumber, String street, String ward, String district) {
    }

    public static final class HouseholdWriteDenied extends SQLException {
        public HouseholdWriteDenied() {
            super("Quyền ghi hộ khẩu đã bị thu hồi hoặc tài khoản đã bị khóa.");
        }
    }

    /** Returns false when the household code already exists. */
    public boolean insertHoKhau(String maHo, HouseholdAddress address, int actorId) throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection()) {
            return insertHoKhau(connection, maHo, address, actorId);
        }
    }

    boolean insertHoKhau(Connection connection, String maHo, HouseholdAddress address, int actorId)
            throws SQLException {
        String sql = """
                INSERT INTO ho_khau (ma_ho, so_nha, duong_pho, phuong_xa, quan_huyen)
                VALUES (?, ?, ?, ?, ?)
                """;
        try {
            return writeAsLeader(connection, actorId, () -> {
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, maHo);
                    bindAddress(statement, address, 2);
                    requireOneRow(statement);
                }
                return true;
            });
        } catch (SQLException failure) {
            if ("23505".equals(failure.getSQLState()) && failure.getSuppressed().length == 0) {
                return false;
            }
            throw failure;
        }
    }

    /** Returns false when the household is missing or its address no longer matches the form. */
    public boolean updateAddress(String maHo, HouseholdAddress original, HouseholdAddress replacement, int actorId)
            throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection()) {
            return updateAddress(connection, maHo, original, replacement, actorId);
        }
    }

    boolean updateAddress(Connection connection, String maHo, HouseholdAddress original,
                          HouseholdAddress replacement, int actorId) throws SQLException {
        String sql = """
                UPDATE ho_khau
                SET so_nha = ?, duong_pho = ?, phuong_xa = ?, quan_huyen = ?
                WHERE ma_ho = ?
                  AND so_nha IS NOT DISTINCT FROM ?
                  AND duong_pho IS NOT DISTINCT FROM ?
                  AND phuong_xa IS NOT DISTINCT FROM ?
                  AND quan_huyen IS NOT DISTINCT FROM ?
                """;
        return writeAsLeader(connection, actorId, () -> {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                bindAddress(statement, replacement, 1);
                statement.setString(5, maHo);
                bindAddress(statement, original, 6);
                return statement.executeUpdate() == 1;
            }
        });
    }

    private static void bindAddress(PreparedStatement statement, HouseholdAddress address, int first)
            throws SQLException {
        statement.setString(first, address.houseNumber());
        statement.setString(first + 1, address.street());
        statement.setString(first + 2, address.ward());
        statement.setString(first + 3, address.district());
    }

    @FunctionalInterface
    private interface HouseholdWrite {
        boolean execute() throws SQLException;
    }

    private static boolean writeAsLeader(Connection connection, int actorId, HouseholdWrite write)
            throws SQLException {
        connection.setAutoCommit(false);
        try {
            if (!isActiveLeader(connection, actorId)) {
                throw new HouseholdWriteDenied();
            }
            boolean changed = write.execute();
            connection.commit();
            return changed;
        } catch (SQLException | RuntimeException failure) {
            rollback(connection, failure);
            throw failure;
        }
    }

    public record HeadChangeMember(String code, String name, String status, String relationship) {
        public boolean isCandidate(String currentHead) {
            return "THUONG_TRU".equals(status) && !code.equals(currentHead);
        }
    }

    public record HeadChangeSnapshot(String householdCode, String currentHead, List<HeadChangeMember> members) {
        public HeadChangeSnapshot {
            members = List.copyOf(members);
        }
    }

    public static class HeadChangeRejected extends Exception {
        public HeadChangeRejected(String message) {
            super(message);
        }
    }

    public HeadChangeSnapshot loadHeadChange(String maHo) throws SQLException, HeadChangeRejected {
        String sql = """
                SELECT h.ma_chu_ho, n.ma_nhan_khau, n.ho_ten, n.trang_thai, n.quan_he_chu_ho
                FROM ho_khau h
                LEFT JOIN nhan_khau n ON n.ma_ho = h.ma_ho
                    AND (n.trang_thai IN ('THUONG_TRU', 'TAM_TRU') OR n.ma_nhan_khau = h.ma_chu_ho)
                WHERE h.ma_ho = ?
                ORDER BY n.ma_nhan_khau
                """;
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, maHo);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new HeadChangeRejected("Hộ khẩu không còn tồn tại.");
                }
                String currentHead = rows.getString("ma_chu_ho");
                List<HeadChangeMember> members = new ArrayList<>();
                do {
                    if (rows.getString("ma_nhan_khau") != null) {
                        members.add(mapHeadChangeMember(rows));
                    }
                } while (rows.next());
                return new HeadChangeSnapshot(maHo, currentHead, members);
            }
        }
    }

    public void changeHouseholdHead(HeadChangeSnapshot snapshot, String newHead,
                                    Map<String, String> relationships, int actorId)
            throws SQLException, HeadChangeRejected {
        try (Connection connection = DatabaseConfig.getConnection()) {
            changeHouseholdHead(connection, snapshot, newHead, relationships, actorId);
        }
    }

    public record SplitHouseholdTarget(String code, String houseNumber, String street, String ward, String district) {
    }

    public record SplitHouseholdMember(String code, String relationship) {
    }

    public static class SplitHouseholdRejected extends Exception {
        public SplitHouseholdRejected(String message) {
            super(message);
        }
    }

    public HeadChangeSnapshot loadSplitHousehold(String sourceCode) throws SQLException, HeadChangeRejected {
        return loadHeadChange(sourceCode);
    }

    public void splitHousehold(HeadChangeSnapshot expected, SplitHouseholdTarget target, String newHead,
                               List<SplitHouseholdMember> transfers, int actorId)
            throws SQLException, HeadChangeRejected, SplitHouseholdRejected {
        try (Connection connection = DatabaseConfig.getConnection()) {
            splitHousehold(connection, expected, target, newHead, transfers, actorId);
        }
    }

    void splitHousehold(Connection connection, HeadChangeSnapshot expected, SplitHouseholdTarget target,
                        String newHead, List<SplitHouseholdMember> transfers, int actorId)
            throws SQLException, HeadChangeRejected, SplitHouseholdRejected {
        connection.setAutoCommit(false);
        try {
            if (!isActiveLeader(connection, actorId)) {
                throw new SplitHouseholdRejected("Tài khoản hiện tại không có quyền tách hộ.");
            }
            String source = expected.householdCode();
            HeadChangeSnapshot current = lockHeadChangeSnapshot(connection, source);
            SplitHouseholdTarget destination = validateSplitTarget(target);
            Map<String, String> confirmed = validateSplitMembers(expected, current, newHead, transfers);
            insertSplitTarget(connection, destination);
            try (PreparedStatement statement = connection.prepareStatement("""
                    UPDATE nhan_khau SET ma_ho = ?, quan_he_chu_ho = ?
                    WHERE ma_ho = ? AND ma_nhan_khau = ? AND trang_thai = 'THUONG_TRU'
                    """)) {
                for (var transfer : confirmed.entrySet()) {
                    statement.setString(1, destination.code());
                    statement.setString(2, transfer.getValue());
                    statement.setString(3, source);
                    statement.setString(4, transfer.getKey());
                    requireOneRow(statement);
                }
            }
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE ho_khau SET ma_chu_ho = ? WHERE ma_ho = ?")) {
                statement.setString(1, newHead);
                statement.setString(2, destination.code());
                requireOneRow(statement);
            }
            StringBuilder details = new StringBuilder("Hộ nguồn: ").append(source)
                    .append("\nHộ đích: ").append(destination.code()).append("\nChủ mới: ").append(newHead);
            confirmed.forEach((code, relation) -> details.append("\n").append(code).append(": ").append(relation));
            try (PreparedStatement statement = connection.prepareStatement("""
                    INSERT INTO bien_doi_nhan_khau
                        (ma_nhan_khau, ma_ho, loai_bien_doi, noi_dung_chi_tiet, nguoi_thuc_hien)
                    VALUES (?, ?, 'TACH_HO', ?, ?)
                    """)) {
                statement.setString(1, newHead);
                statement.setString(2, destination.code());
                statement.setString(3, details.toString());
                statement.setInt(4, actorId);
                requireOneRow(statement);
            }
            connection.commit();
        } catch (SQLException | HeadChangeRejected | SplitHouseholdRejected | RuntimeException failure) {
            rollback(connection, failure);
            throw failure;
        }
    }

    private static void insertSplitTarget(Connection connection, SplitHouseholdTarget target)
            throws SQLException, SplitHouseholdRejected {
        try (PreparedStatement statement = connection.prepareStatement("""
                INSERT INTO ho_khau (ma_ho, ma_chu_ho, so_nha, duong_pho, phuong_xa, quan_huyen)
                VALUES (?, NULL, ?, ?, ?, ?)
                """)) {
            statement.setString(1, target.code());
            statement.setString(2, target.houseNumber());
            statement.setString(3, target.street());
            statement.setString(4, target.ward());
            statement.setString(5, target.district());
            try {
                requireOneRow(statement);
            } catch (SQLException failure) {
                if ("23505".equals(failure.getSQLState())) {
                    var duplicate = new SplitHouseholdRejected("Mã hộ đích đã tồn tại. Hãy nhập mã khác.");
                    duplicate.initCause(failure);
                    throw duplicate;
                }
                throw failure;
            }
        }
    }

    private static SplitHouseholdTarget validateSplitTarget(SplitHouseholdTarget target)
            throws SplitHouseholdRejected {
        return new SplitHouseholdTarget(
                splitValue(target.code(), "Mã hộ đích", 20),
                splitValue(target.houseNumber(), "Số nhà", 50),
                splitValue(target.street(), "Đường phố", 100),
                splitValue(target.ward(), "Phường/xã", 100),
                splitValue(target.district(), "Quận/huyện", 100));
    }

    private static Map<String, String> validateSplitMembers(HeadChangeSnapshot expected,
            HeadChangeSnapshot current, String newHead, List<SplitHouseholdMember> transfers)
            throws SplitHouseholdRejected {
        if (!current.equals(expected)) {
            throw new SplitHouseholdRejected("Dữ liệu hộ nguồn đã thay đổi. Hãy đóng và mở lại biểu mẫu.");
        }
        if (current.members().stream().noneMatch(member -> member.code().equals(current.currentHead())
                && "THUONG_TRU".equals(member.status()))) {
            throw new SplitHouseholdRejected("Hộ nguồn phải có chủ hộ thường trú thuộc chính hộ.");
        }
        if (transfers.isEmpty()) {
            throw new SplitHouseholdRejected("Hãy chọn ít nhất một nhân khẩu để tách.");
        }
        var candidates = current.members().stream().filter(member -> member.isCandidate(current.currentHead()))
                .map(HeadChangeMember::code).collect(Collectors.toSet());
        Map<String, String> confirmed = new LinkedHashMap<>();
        for (SplitHouseholdMember transfer : transfers) {
            String code = transfer.code();
            if (!candidates.contains(code) || confirmed.containsKey(code)) {
                throw new SplitHouseholdRejected("Danh sách chuyển có mã trùng hoặc người không đủ điều kiện: "
                        + code + ".");
            }
            String relation = HEAD_RELATIONSHIP;
            if (!code.equals(newHead)) {
                relation = splitValue(transfer.relationship(), "Quan hệ của " + code, 50);
                if (HEAD_RELATIONSHIP.equalsIgnoreCase(relation)) {
                    throw new SplitHouseholdRejected("Chỉ người được chọn làm chủ mới có quan hệ “Chủ hộ”.");
                }
            }
            confirmed.put(code, relation);
        }
        if (!confirmed.containsKey(newHead)) {
            throw new SplitHouseholdRejected("Chủ hộ mới phải thuộc nhóm nhân khẩu được chuyển.");
        }
        return confirmed;
    }

    private static String splitValue(String raw, String field, int limit) throws SplitHouseholdRejected {
        String value = Objects.toString(raw, "").strip();
        if (value.isEmpty() || value.codePointCount(0, value.length()) > limit) {
            throw new SplitHouseholdRejected(field + " phải có từ 1 đến " + limit + " ký tự.");
        }
        return value;
    }

    void changeHouseholdHead(Connection connection, HeadChangeSnapshot snapshot, String newHead,
                             Map<String, String> relationships, int actorId)
            throws SQLException, HeadChangeRejected {
        connection.setAutoCommit(false);
        try {
            verifyHeadChangeActor(connection, actorId);
            String maHo = snapshot.householdCode();
            HeadChangeSnapshot current = lockHeadChangeSnapshot(connection, maHo);
            Map<String, String> confirmed = validateHeadChange(snapshot, current, newHead, relationships);

            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE ho_khau SET ma_chu_ho = ? WHERE ma_ho = ?")) {
                statement.setString(1, newHead);
                statement.setString(2, maHo);
                requireOneRow(statement);
            }

            StringBuilder details = new StringBuilder("Chủ cũ: ").append(current.currentHead())
                    .append("\nChủ mới: ").append(newHead);
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE nhan_khau SET quan_he_chu_ho = ? WHERE ma_ho = ? AND ma_nhan_khau = ?")) {
                for (HeadChangeMember member : current.members()) {
                    String relationship = confirmed.get(member.code());
                    if (relationship.equals(member.relationship())) {
                        continue;
                    }
                    statement.setString(1, relationship);
                    statement.setString(2, maHo);
                    statement.setString(3, member.code());
                    requireOneRow(statement);
                    details.append("\n").append(member.code()).append(": ")
                            .append(member.relationship()).append(" → ").append(relationship);
                }
            }

            String historySql = """
                    INSERT INTO bien_doi_nhan_khau
                        (ma_nhan_khau, ma_ho, loai_bien_doi, noi_dung_chi_tiet, nguoi_thuc_hien)
                    VALUES (?, ?, 'DOI_CHU_HO', ?, ?)
                    """;
            try (PreparedStatement statement = connection.prepareStatement(historySql)) {
                statement.setString(1, newHead);
                statement.setString(2, maHo);
                statement.setString(3, details.toString());
                statement.setInt(4, actorId);
                requireOneRow(statement);
            }
            connection.commit();
        } catch (SQLException | HeadChangeRejected | RuntimeException failure) {
            rollback(connection, failure);
            throw failure;
        }
    }

    private static void verifyHeadChangeActor(Connection connection, int actorId)
            throws SQLException, HeadChangeRejected {
        if (!isActiveLeader(connection, actorId)) {
            throw new HeadChangeRejected("Tài khoản hiện tại không có quyền đổi chủ hộ.");
        }
    }

    private static boolean isActiveLeader(Connection connection, int actorId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT ma_tai_khoan FROM tai_khoan
                WHERE ma_tai_khoan = ? AND vai_tro = 'TO_TRUONG' AND trang_thai
                FOR SHARE
                """)) {
            statement.setInt(1, actorId);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        }
    }

    private static HeadChangeSnapshot lockHeadChangeSnapshot(Connection connection, String maHo)
            throws SQLException, HeadChangeRejected {
        String currentHead;
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT ma_chu_ho FROM ho_khau WHERE ma_ho = ? FOR UPDATE")) {
            statement.setString(1, maHo);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new HeadChangeRejected("Hộ khẩu không còn tồn tại.");
                }
                currentHead = rows.getString("ma_chu_ho");
            }
        }
        List<HeadChangeMember> members = new ArrayList<>();
        // Lock every member so a concurrent residence-status change cannot alter the required set.
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT ma_nhan_khau, ho_ten, trang_thai, quan_he_chu_ho
                FROM nhan_khau WHERE ma_ho = ? ORDER BY ma_nhan_khau FOR UPDATE
                """)) {
            statement.setString(1, maHo);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    HeadChangeMember member = mapHeadChangeMember(rows);
                    if (member.code().equals(currentHead) || "THUONG_TRU".equals(member.status())
                            || "TAM_TRU".equals(member.status())) {
                        members.add(member);
                    }
                }
            }
        }
        return new HeadChangeSnapshot(maHo, currentHead, members);
    }

    private static Map<String, String> validateHeadChange(HeadChangeSnapshot expected, HeadChangeSnapshot current,
                                                           String newHead, Map<String, String> relationships)
            throws HeadChangeRejected {
        String currentHead = current.currentHead();
        if (currentHead == null) {
            throw new HeadChangeRejected("Hộ chưa có chủ hộ. Chức năng này chưa hỗ trợ gán chủ lần đầu.");
        }
        if (!current.equals(expected)) {
            throw new HeadChangeRejected("Dữ liệu hộ đã thay đổi. Hãy đóng biểu mẫu và mở lại.");
        }
        if (current.members().stream().noneMatch(member -> member.code().equals(currentHead))) {
            throw new HeadChangeRejected("Chủ hộ hiện tại không thuộc hộ này.");
        }
        if (currentHead.equals(newHead)) {
            throw new HeadChangeRejected("Hãy chọn người khác chủ hộ hiện tại.");
        }
        if (current.members().stream().noneMatch(member -> member.code().equals(newHead)
                && member.isCandidate(currentHead))) {
            throw new HeadChangeRejected("Chủ mới phải là nhân khẩu thường trú thuộc đúng hộ.");
        }
        if (relationships.size() != current.members().size() - 1) {
            throw new HeadChangeRejected("Hãy xác nhận đủ quan hệ với chủ hộ mới.");
        }

        Map<String, String> confirmed = new LinkedHashMap<>();
        for (HeadChangeMember member : current.members()) {
            if (member.code().equals(newHead)) {
                confirmed.put(member.code(), HEAD_RELATIONSHIP);
                continue;
            }
            String relationship = Objects.toString(relationships.get(member.code()), "").strip();
            if (relationship.isEmpty() || relationship.codePointCount(0, relationship.length()) > 50
                    || HEAD_RELATIONSHIP.equalsIgnoreCase(relationship)) {
                throw new HeadChangeRejected("Quan hệ của " + member.code()
                        + " phải có từ 1 đến 50 ký tự và khác “Chủ hộ”.");
            }
            confirmed.put(member.code(), relationship);
        }
        return confirmed;
    }

    private static HeadChangeMember mapHeadChangeMember(ResultSet row) throws SQLException {
        return new HeadChangeMember(row.getString("ma_nhan_khau"), row.getString("ho_ten"),
                row.getString("trang_thai"), row.getString("quan_he_chu_ho"));
    }

    private static void requireOneRow(PreparedStatement statement) throws SQLException {
        if (statement.executeUpdate() != 1) {
            throw new SQLException("Unexpected household write row count");
        }
    }

    private static void rollback(Connection connection, Exception failure) {
        try {
            connection.rollback();
        } catch (SQLException rollbackFailure) {
            failure.addSuppressed(rollbackFailure);
        }
    }

    private List<HoKhau> readHoKhau(PreparedStatement statement) throws SQLException {
        List<HoKhau> households = new ArrayList<>();
        try (ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                HoKhau household = new HoKhau();
                household.setMaHo(rows.getString("ma_ho"));
                household.setMaChuHo(rows.getString("ma_chu_ho"));
                household.setTenChuHo(rows.getString("ten_chu_ho"));
                household.setSoNha(rows.getString("so_nha"));
                household.setDuongPho(rows.getString("duong_pho"));
                household.setPhuongXa(rows.getString("phuong_xa"));
                household.setQuanHuyen(rows.getString("quan_huyen"));
                household.setNgayLap(rows.getObject("ngay_lap", LocalDate.class));
                household.setSoNhanKhau(rows.getInt("so_nhan_khau"));
                households.add(household);
            }
        }
        return households;
    }

    private NhanKhau mapNhanKhau(ResultSet row) throws SQLException {
        NhanKhau member = new NhanKhau();
        member.setMaNhanKhau(row.getString("ma_nhan_khau"));
        member.setMaHo(row.getString("ma_ho"));
        member.setHoTen(row.getString("ho_ten"));
        member.setBiDanh(row.getString("bi_danh"));
        member.setNgaySinh(row.getObject("ngay_sinh", LocalDate.class));
        member.setGioiTinh(row.getString("gioi_tinh"));
        member.setNoiSinh(row.getString("noi_sinh"));
        member.setNguyenQuan(row.getString("nguyen_quan"));
        member.setDanToc(row.getString("dan_toc"));
        member.setNgheNghiep(row.getString("nghe_nghiep"));
        member.setNoiLamViec(row.getString("noi_lam_viec"));
        member.setSoCccd(row.getString("so_cccd"));
        member.setNgayCapCccd(row.getObject("ngay_cap_cccd", LocalDate.class));
        member.setNoiCapCccd(row.getString("noi_cap_cccd"));
        member.setNoiThuongTruTruoc(row.getString("noi_thuong_tru_truoc"));
        member.setQuanHeChuHo(row.getString("quan_he_chu_ho"));
        member.setTrangThai(row.getString("trang_thai"));
        return member;
    }
}
