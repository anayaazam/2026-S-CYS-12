package com.cosmos.tools;

import com.cosmos.dao.jdbc.Db;
import java.io.BufferedReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.HashMap;
import java.util.Map;

/** One-off loader for the OpenNGC catalog (semicolon-separated). Usage: CatalogImporter [path-to-NGC.csv] */
public final class CatalogImporter {
    private CatalogImporter() {}

    /** "00:42:44.3" -> decimal hours. */
    public static double parseRaHours(String s) {
        String[] p = s.split(":");
        return Double.parseDouble(p[0]) + Double.parseDouble(p[1]) / 60 + Double.parseDouble(p[2]) / 3600;
    }

    /** "+41:16:09" -> decimal degrees. */
    public static double parseDecDegrees(String s) {
        boolean neg = s.startsWith("-");
        String[] p = s.replace("+", "").replace("-", "").split(":");
        double v = Double.parseDouble(p[0]) + Double.parseDouble(p[1]) / 60 + Double.parseDouble(p[2]) / 3600;
        return neg ? -v : v;
    }

    /** OpenNGC type code -> Cosmos type; null means skip (duplicates, non-existent, "other"). */
    public static String mapType(String code) {
        return switch (code) {
            case "G", "GPair", "GTrpl", "GGroup" -> "GALAXY";
            case "OCl", "GCl", "Cl+N" -> "CLUSTER";
            case "PN", "HII", "DrkN", "EmN", "Neb", "RfN", "SNR" -> "NEBULA";
            case "*", "**", "*Ass" -> "STAR";
            default -> null;
        };
    }

    public static void main(String[] args) throws Exception {
        Path file = Path.of(args.length > 0 ? args[0] : "db/data/NGC.csv");
        String sql = "INSERT INTO sky_objects (name,type,ra_hours,dec_deg,magnitude,catalog_id,constellation) VALUES (?,?,?,?,?,?,?) "
                + "ON DUPLICATE KEY UPDATE type=VALUES(type), ra_hours=VALUES(ra_hours), dec_deg=VALUES(dec_deg), "
                + "magnitude=VALUES(magnitude), constellation=VALUES(constellation)";
        int loaded = 0, skipped = 0;
        try (BufferedReader in = Files.newBufferedReader(file); Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            c.setAutoCommit(false); // one transaction: all or nothing
            Map<String, Integer> col = new HashMap<>();
            String[] header = in.readLine().split(";", -1);
            for (int i = 0; i < header.length; i++) col.put(header[i], i);
            try {
                String line;
                while ((line = in.readLine()) != null) {
                    String[] f = line.split(";", -1);
                    String type = mapType(f[col.get("Type")]);
                    String ra = f[col.get("RA")], dec = f[col.get("Dec")];
                    String mag = !f[col.get("V-Mag")].isEmpty() ? f[col.get("V-Mag")] : f[col.get("B-Mag")];
                    if (type == null || ra.isEmpty() || dec.isEmpty() || mag.isEmpty()) { skipped++; continue; }
                    String id = f[col.get("Name")], messier = f[col.get("M")], common = f[col.get("Common names")];
                    String name = (messier.isEmpty() ? "" : "M" + Integer.parseInt(messier) + " ") + id
                            + (common.isEmpty() ? "" : " - " + common.split(",")[0]);
                    ps.setString(1, name); ps.setString(2, type);
                    ps.setDouble(3, parseRaHours(ra)); ps.setDouble(4, parseDecDegrees(dec));
                    ps.setDouble(5, Double.parseDouble(mag)); ps.setString(6, id);
                    ps.setString(7, f[col.get("Const")].isEmpty() ? null : f[col.get("Const")]);
                    ps.addBatch();
                    if (++loaded % 500 == 0) ps.executeBatch();
                }
                ps.executeBatch();
                c.commit();
            } catch (Exception e) { c.rollback(); throw e; }
        }
        System.out.println("Imported " + loaded + " objects, skipped " + skipped + " rows.");
    }
}
