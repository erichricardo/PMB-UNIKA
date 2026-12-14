package com.unika.pmb.util;

import com.unika.pmb.model.Pengumuman;
import com.unika.pmb.model.ProgramStudi;
import com.unika.pmb.model.StatusPendaftaran;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** Pembuat komponen tampilan yang dipakai berulang di banyak halaman. */
public final class Ui {

    private Ui() {
    }

    public static Label label(String teks, String... gaya) {
        Label l = new Label(teks);
        l.getStyleClass().addAll(gaya);
        l.setWrapText(true);
        return l;
    }

    public static Region spacer() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    /** Label berbentuk pil berwarna. jenis: success, warning, danger, info, neutral, gold. */
    public static Label badge(String teks, String jenis) {
        Label l = new Label(teks);
        l.getStyleClass().addAll("badge", "badge-" + jenis);
        return l;
    }

    public static String jenisBadge(StatusPendaftaran status) {
        switch (status) {
            case LULUS: return "success";
            case TERVERIFIKASI: return "info";
            case MENUNGGU_VERIFIKASI: return "warning";
            case PERLU_REVISI:
            case TIDAK_LULUS: return "danger";
            default: return "neutral";
        }
    }

    public static void setBadge(Label label, StatusPendaftaran status) {
        label.setText(status == null ? "Belum Mendaftar" : status.getLabel());
        label.getStyleClass().removeIf(s -> s.startsWith("badge"));
        label.getStyleClass().addAll("badge", "badge-" + (status == null ? "neutral" : jenisBadge(status)));
    }

    public static String jenisBadgeDokumen(String status) {
        if ("VALID".equals(status)) return "success";
        if ("TIDAK_VALID".equals(status)) return "danger";
        if ("MENUNGGU".equals(status)) return "warning";
        return "neutral";
    }

    public static String labelStatusDokumen(String status) {
        if ("VALID".equals(status)) return "Valid";
        if ("TIDAK_VALID".equals(status)) return "Tidak Valid";
        if ("MENUNGGU".equals(status)) return "Menunggu";
        return "Belum Diunggah";
    }

    /** Baris "Label : Nilai". */
    public static HBox kv(String kunci, String nilai) {
        Label k = label(kunci, "kv-key");
        k.setMinWidth(170);
        k.setPrefWidth(170);
        Label v = label(FormatUtil.teks(nilai), "kv-value");
        HBox.setHgrow(v, Priority.ALWAYS);
        HBox row = new HBox(12, k, v);
        row.getStyleClass().add("kv-row");
        return row;
    }

    /** Satu tahap pada daftar progres. state: done, current, danger, todo. */
    public static HBox tahap(String judul, String keterangan, String state) {
        Label dot = new Label("\u25CF");
        dot.getStyleClass().addAll("dot", "dot-" + state);
        VBox teks = new VBox(2, label(judul, "tahap-judul"), label(keterangan, "muted"));
        HBox.setHgrow(teks, Priority.ALWAYS);
        String labelBadge;
        String jenis;
        switch (state) {
            case "done": labelBadge = "Selesai"; jenis = "success"; break;
            case "current": labelBadge = "Diproses"; jenis = "warning"; break;
            case "danger": labelBadge = "Perlu Revisi"; jenis = "danger"; break;
            default: labelBadge = "Menunggu"; jenis = "neutral"; break;
        }
        HBox row = new HBox(14, dot, teks, badge(labelBadge, jenis));
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("tahap-row");
        return row;
    }

    public static VBox itemPengumuman(Pengumuman p, boolean tampilkanIsi) {
        HBox atas = new HBox(10, label(p.getJudul(), "tahap-judul"), spacer(),
                label(FormatUtil.tanggal(p.getTanggalTerbit()), "muted"));
        atas.setAlignment(Pos.CENTER_LEFT);
        VBox box = new VBox(4, atas);
        if (tampilkanIsi) {
            box.getChildren().add(badge(FormatUtil.teks(p.getKategori()), "gold"));
            box.getChildren().add(label(p.getIsi(), "isi-pengumuman"));
        }
        box.getStyleClass().add("list-item");
        return box;
    }

    public static VBox kartuProdi(ProgramStudi p) {
        VBox box = new VBox(6,
                label(p.getNama(), "card-title"),
                label(p.getFakultas(), "muted"),
                label(p.getJenjang() + "  \u2022  Kuota " + p.getKuota() + " mahasiswa", "muted"));
        box.getStyleClass().addAll("card", "prodi-card");
        box.setPrefWidth(300);
        return box;
    }
}
