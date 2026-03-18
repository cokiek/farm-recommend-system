package org.example.farmrecommendsystem.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.example.farmrecommendsystem.entity.Crop;
import org.example.farmrecommendsystem.entity.FarmLand;

import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.List;

public class ExportUtil {

    /**
     * 导出耕地数据为Excel
     */
    public static void exportFarmLandExcel(List<FarmLand> list, OutputStream os) throws Exception {
        SXSSFWorkbook workbook = new SXSSFWorkbook(100);
        Sheet sheet = workbook.createSheet("耕地数据");

        // 表头
        String[] headers = {"耕地编号", "土壤肥力(g/kg)", "土壤pH", "降水量(mm)", "日照(h)",
                "氮含量(mg/kg)", "磷含量(mg/kg)", "钾含量(mg/kg)", "土壤质地", "年均温(℃)", "无霜期(天)", "聚类标签"};
        Row headerRow = sheet.createRow(0);
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // 数据行
        for (int i = 0; i < list.size(); i++) {
            FarmLand fl = list.get(i);
            Row row = sheet.createRow(i + 1);
            row.createCell(0).setCellValue(fl.getLandCode() != null ? fl.getLandCode() : "");
            row.createCell(1).setCellValue(fl.getSoilFertility() != null ? fl.getSoilFertility() : 0);
            row.createCell(2).setCellValue(fl.getSoilPh() != null ? fl.getSoilPh() : 0);
            row.createCell(3).setCellValue(fl.getRainfall() != null ? fl.getRainfall() : 0);
            row.createCell(4).setCellValue(fl.getSunshine() != null ? fl.getSunshine() : 0);
            row.createCell(5).setCellValue(fl.getNitrogen() != null ? fl.getNitrogen() : 0);
            row.createCell(6).setCellValue(fl.getPhosphorus() != null ? fl.getPhosphorus() : 0);
            row.createCell(7).setCellValue(fl.getPotassium() != null ? fl.getPotassium() : 0);
            row.createCell(8).setCellValue(fl.getSoilTexture() != null ? fl.getSoilTexture() : "");
            row.createCell(9).setCellValue(fl.getAvgTemperature() != null ? fl.getAvgTemperature() : 0);
            row.createCell(10).setCellValue(fl.getFrostFreePeriod() != null ? fl.getFrostFreePeriod() : 0);
            row.createCell(11).setCellValue(fl.getClusterLabel() != null ? fl.getClusterLabel() : -1);
        }

        workbook.write(os);
        workbook.close();
    }

    /**
     * 导出作物数据为Excel
     */
    public static void exportCropExcel(List<Crop> list, OutputStream os) throws Exception {
        SXSSFWorkbook workbook = new SXSSFWorkbook(100);
        Sheet sheet = workbook.createSheet("作物数据");

        String[] headers = {"作物名称", "适配聚类标签", "经济效益(元/亩)", "种植建议"};
        Row headerRow = sheet.createRow(0);
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        for (int i = 0; i < list.size(); i++) {
            Crop c = list.get(i);
            Row row = sheet.createRow(i + 1);
            row.createCell(0).setCellValue(c.getCropName() != null ? c.getCropName() : "");
            row.createCell(1).setCellValue(c.getAdaptClusterLabel() != null ? c.getAdaptClusterLabel() : 0);
            row.createCell(2).setCellValue(c.getEconomicBenefit() != null ? c.getEconomicBenefit() : 0);
            row.createCell(3).setCellValue(c.getPlantingSuggestion() != null ? c.getPlantingSuggestion() : "");
        }

        workbook.write(os);
        workbook.close();
    }

    /**
     * 导出耕地数据为CSV
     */
    public static void exportFarmLandCsv(List<FarmLand> list, OutputStream os) throws Exception {
        // 写入BOM头，解决中文乱码
        os.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});
        OutputStreamWriter writer = new OutputStreamWriter(os, StandardCharsets.UTF_8);

        // 表头
        writer.write("耕地编号,土壤肥力(g/kg),土壤pH,降水量(mm),日照(h),氮含量(mg/kg),磷含量(mg/kg),钾含量(mg/kg),土壤质地,年均温(℃),无霜期(天),聚类标签\n");

        for (FarmLand fl : list) {
            writer.write(String.format("%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s\n",
                    nvl(fl.getLandCode()), nvl(fl.getSoilFertility()), nvl(fl.getSoilPh()),
                    nvl(fl.getRainfall()), nvl(fl.getSunshine()), nvl(fl.getNitrogen()),
                    nvl(fl.getPhosphorus()), nvl(fl.getPotassium()), nvl(fl.getSoilTexture()),
                    nvl(fl.getAvgTemperature()), nvl(fl.getFrostFreePeriod()), nvl(fl.getClusterLabel())));
        }
        writer.flush();
    }

    private static String nvl(Object obj) {
        return obj != null ? obj.toString() : "";
    }
}
