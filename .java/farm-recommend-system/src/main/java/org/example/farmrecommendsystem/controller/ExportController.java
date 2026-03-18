package org.example.farmrecommendsystem.controller;

import org.example.farmrecommendsystem.common.Result;
import org.example.farmrecommendsystem.common.UserContext;
import org.example.farmrecommendsystem.entity.Crop;
import org.example.farmrecommendsystem.entity.FarmLand;
import org.example.farmrecommendsystem.service.CropService;
import org.example.farmrecommendsystem.service.FarmLandService;
import org.example.farmrecommendsystem.util.ExportUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

@RestController
@RequestMapping("/export")
public class ExportController {

    @Autowired
    private FarmLandService farmLandService;

    @Autowired
    private CropService cropService;

    /**
     * 导出耕地数据为Excel
     */
    @GetMapping("/farmland/excel")
    public void exportFarmLandExcel(HttpServletResponse response) {
        try {
            List<FarmLand> list = farmLandService.listAll();
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=farmland_data.xlsx");
            ExportUtil.exportFarmLandExcel(list, response.getOutputStream());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 导出作物数据为Excel
     */
    @GetMapping("/crop/excel")
    public void exportCropExcel(HttpServletResponse response) {
        try {
            List<Crop> list = cropService.listAll();
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=crop_data.xlsx");
            ExportUtil.exportCropExcel(list, response.getOutputStream());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 导出耕地数据为CSV
     */
    @GetMapping("/farmland/csv")
    public void exportFarmLandCsv(HttpServletResponse response) {
        try {
            List<FarmLand> list = farmLandService.listAll();
            response.setContentType("text/csv;charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=farmland_data.csv");
            ExportUtil.exportFarmLandCsv(list, response.getOutputStream());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
