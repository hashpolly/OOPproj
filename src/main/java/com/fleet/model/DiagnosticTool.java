package com.fleet.model;

public class DiagnosticTool {
    private final String scannerName;

    public DiagnosticTool(String scannerName) {
        this.scannerName = scannerName;
    }

    public String getScannerName() {
        return scannerName;
    }

    public String scanVehicle(String vehicleName) {
        String report = "Diagnostic Scanner [" + scannerName + "]: Scanning " + vehicleName + " -> All systems OK.";
        System.out.println(report);
        return report;
    }
}
