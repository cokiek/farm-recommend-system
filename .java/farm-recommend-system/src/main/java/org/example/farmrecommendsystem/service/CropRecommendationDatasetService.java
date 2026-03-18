package org.example.farmrecommendsystem.service;

import org.example.farmrecommendsystem.entity.FarmLand;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 作物推荐数据集服务
 * 加载 data 目录下三个作物推荐数据集，基于 KNN 为耕地推荐作物
 * - Crop_Recommendation.csv / Crop_recommendation2.csv: N,P,K,温度,湿度,pH,降雨 → 作物
 * - Crop Recommendation using Soil Properties and Weather Prediction.csv: 土壤与气象 → 作物
 */
@Service
public class CropRecommendationDatasetService {

    /** 数据目录，默认相对项目根目录的 data 文件夹 */
    @Value("${crop.recommendation.data.path:../../data}")
    private String dataPath;

    /** 数据集1&2：每条记录 (N,P,K,temp,humidity,ph,rainfall) -> cropName */
    private List<CropRecordNPK> recordsNPK = new ArrayList<>();
    /** 数据集3：每条记录 (N,P,K,Ph) -> cropName，用于土壤属性匹配 */
    private List<CropRecordSoil> recordsSoil = new ArrayList<>();
    private boolean loaded = false;

    @PostConstruct
    public void init() {
        loadAllDatasets();
    }

    /**
     * 根据耕地特征，从三个数据集中通过 KNN 得到推荐的作物名称列表（去重、按出现频率排序）
     */
    public List<String> suggestCropsFromDatasets(FarmLand land) {
        if (!loaded || (recordsNPK.isEmpty() && recordsSoil.isEmpty())) {
            return Collections.emptyList();
        }
        Set<String> cropNames = new LinkedHashSet<>();

        // 使用数据集1&2：N,P,K,温度,pH,降雨，湿度用默认值
        double n = land.getNitrogen() != null ? land.getNitrogen() : 0;
        double p = land.getPhosphorus() != null ? land.getPhosphorus() : 0;
        double k = land.getPotassium() != null ? land.getPotassium() : 0;
        double temp = land.getAvgTemperature() != null ? land.getAvgTemperature() : 20;
        double ph = land.getSoilPh() != null ? land.getSoilPh() : 6.5;
        double rainfall = land.getRainfall() != null ? land.getRainfall() : 200;
        double humidity = 80.0; // 耕地表无湿度字段，用常见值

        if (!recordsNPK.isEmpty()) {
            List<String> fromNPK = knnCropsNPK(n, p, k, temp, humidity, ph, rainfall, 30, 5);
            cropNames.addAll(fromNPK);
        }
        if (!recordsSoil.isEmpty()) {
            List<String> fromSoil = knnCropsSoil(n, p, k, ph, 25, 5);
            cropNames.addAll(fromSoil);
        }

        return new ArrayList<>(cropNames);
    }

    public boolean isLoaded() {
        return loaded;
    }

    private void loadAllDatasets() {
        Path base = resolveDataPath();
        if (base == null) {
            return;
        }
        try {
            loadCropRecommendation(base);
            loadCropRecommendation2(base);
            loadSoilPropertiesWeather(base);
            loaded = true;
        } catch (Exception e) {
            System.err.println("[CropRecommendationDataset] 加载数据集失败: " + e.getMessage());
        }
    }

    private Path resolveDataPath() {
        List<String> candidates = Arrays.asList(
            dataPath,
            "data",
            "../data",
            "../../data"
        );
        String userDir = System.getProperty("user.dir");
        for (String candidate : candidates) {
            Path p = Paths.get(userDir, candidate).normalize();
            if (Files.isDirectory(p)) {
                dataPath = p.toString();
                return p;
            }
            Path p2 = Paths.get(candidate).normalize();
            if (Files.isDirectory(p2)) {
                dataPath = p2.toString();
                return p2;
            }
        }
        System.err.println("[CropRecommendationDataset] 未找到 data 目录，尝试路径: " + userDir + ", " + dataPath);
        return null;
    }

    /** 加载 Crop_Recommendation.csv: Nitrogen,Phosphorus,Potassium,Temperature,Humidity,pH_Value,Rainfall,Crop */
    private void loadCropRecommendation(Path base) throws Exception {
        Path f = base.resolve("Crop_Recommendation.csv");
        if (!Files.exists(f)) return;
        try (BufferedReader br = Files.newBufferedReader(f, StandardCharsets.UTF_8)) {
            String header = br.readLine();
            if (header == null) return;
            String[] cols = parseCsvLine(header);
            int idxN = indexOf(cols, "Nitrogen", "N");
            int idxP = indexOf(cols, "Phosphorus", "P");
            int idxK = indexOf(cols, "Potassium", "K");
            int idxT = indexOf(cols, "Temperature", "temperature");
            int idxH = indexOf(cols, "Humidity", "humidity");
            int idxPh = indexOf(cols, "pH_Value", "ph");
            int idxR = indexOf(cols, "Rainfall", "rainfall");
            int idxCrop = indexOf(cols, "Crop", "label");
            if (idxN < 0 || idxP < 0 || idxK < 0 || idxCrop < 0) return;
            String line;
            while ((line = br.readLine()) != null) {
                String[] row = parseCsvLine(line);
                int maxIdx = maxIndex(idxN, idxP, idxK, idxT, idxH, idxPh, idxR, idxCrop);
                if (row.length <= maxIdx) continue;
                double n = parseDouble(row[idxN], 0);
                double p = parseDouble(row[idxP], 0);
                double k = parseDouble(row[idxK], 0);
                double t = idxT >= 0 ? parseDouble(row[idxT], 20) : 20;
                double h = idxH >= 0 ? parseDouble(row[idxH], 80) : 80;
                double ph = idxPh >= 0 ? parseDouble(row[idxPh], 6.5) : 6.5;
                double r = idxR >= 0 ? parseDouble(row[idxR], 200) : 200;
                String crop = row[idxCrop].trim();
                if (!crop.isEmpty()) recordsNPK.add(new CropRecordNPK(n, p, k, t, h, ph, r, crop));
            }
        }
    }

    /** 加载 Crop_recommendation2.csv 或 Crop_recommendation2 .csv: N,P,K,temperature,humidity,ph,rainfall,label */
    private void loadCropRecommendation2(Path base) throws Exception {
        Path f = base.resolve("Crop_recommendation2.csv");
        if (!Files.exists(f)) f = base.resolve("Crop_recommendation2 .csv");
        if (!Files.exists(f)) return;
        try (BufferedReader br = Files.newBufferedReader(f, StandardCharsets.UTF_8)) {
            String header = br.readLine();
            if (header == null) return;
            String[] cols = parseCsvLine(header);
            int idxN = indexOf(cols, "Nitrogen", "N");
            int idxP = indexOf(cols, "Phosphorus", "P");
            int idxK = indexOf(cols, "Potassium", "K");
            int idxT = indexOf(cols, "Temperature", "temperature");
            int idxH = indexOf(cols, "Humidity", "humidity");
            int idxPh = indexOf(cols, "pH_Value", "ph");
            int idxR = indexOf(cols, "Rainfall", "rainfall");
            int idxCrop = indexOf(cols, "Crop", "label");
            if (idxN < 0 || idxP < 0 || idxK < 0 || idxCrop < 0) return;
            String line;
            while ((line = br.readLine()) != null) {
                String[] row = parseCsvLine(line);
                if (row.length <= idxCrop) continue;
                double n = parseDouble(row[idxN], 0);
                double p = parseDouble(row[idxP], 0);
                double k = parseDouble(row[idxK], 0);
                double t = idxT >= 0 ? parseDouble(row[idxT], 20) : 20;
                double h = idxH >= 0 ? parseDouble(row[idxH], 80) : 80;
                double ph = idxPh >= 0 ? parseDouble(row[idxPh], 6.5) : 6.5;
                double r = idxR >= 0 ? parseDouble(row[idxR], 200) : 200;
                String crop = row[idxCrop].trim();
                if (!crop.isEmpty()) recordsNPK.add(new CropRecordNPK(n, p, k, t, h, ph, r, crop));
            }
        }
    }

    /** 加载 Soil Properties and Weather: Ph,K,P,N,...,label，只用 Ph,K,P,N 做 4 维 KNN */
    private void loadSoilPropertiesWeather(Path base) throws Exception {
        String name = "Crop Recommendation using Soil Properties and Weather Prediction.csv";
        Path f = base.resolve(name);
        if (!Files.exists(f)) return;
        try (BufferedReader br = Files.newBufferedReader(f, StandardCharsets.UTF_8)) {
            String header = br.readLine();
            if (header == null) return;
            String[] cols = parseCsvLine(header);
            int idxPh = indexOf(cols, "Ph");
            int idxK = indexOf(cols, "K");
            int idxP = indexOf(cols, "P");
            int idxN = indexOf(cols, "N");
            int idxLabel = indexOf(cols, "label");
            if (idxPh < 0 || idxK < 0 || idxP < 0 || idxN < 0 || idxLabel < 0) return;
            String line;
            while ((line = br.readLine()) != null) {
                String[] row = parseCsvLine(line);
                if (row.length <= maxIndex(idxLabel, idxPh, idxK, idxP, idxN)) continue;
                double ph = parseDouble(row[idxPh], 6.5);
                double k = parseDouble(row[idxK], 0);
                double p = parseDouble(row[idxP], 0);
                double n = parseDouble(row[idxN], 0);
                String label = row[idxLabel].trim();
                if (!label.isEmpty()) recordsSoil.add(new CropRecordSoil(n, p, k, ph, label));
            }
        }
    }

    private static int indexOf(String[] cols, String... names) {
        for (int i = 0; i < cols.length; i++) {
            String c = cols[i].trim();
            for (String n : names) {
                if (n.equalsIgnoreCase(c)) return i;
            }
        }
        return -1;
    }

    private static int maxIndex(int... indices) {
        int m = 0;
        for (int i : indices) if (i > m) m = i;
        return m;
    }

    private static String[] parseCsvLine(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuote = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                inQuote = !inQuote;
            } else if (inQuote) {
                cur.append(ch);
            } else if (ch == ',' || ch == '\t') {
                out.add(cur.toString().trim());
                cur = new StringBuilder();
            } else {
                cur.append(ch);
            }
        }
        out.add(cur.toString().trim());
        return out.toArray(new String[0]);
    }

    private static double parseDouble(String s, double def) {
        if (s == null || s.trim().isEmpty()) return def;
        try {
            return Double.parseDouble(s.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    /** 7 维 KNN：N,P,K,temp,humidity,ph,rainfall，返回前 top 个作物（按邻居中出现次数） */
    private List<String> knnCropsNPK(double n, double p, double k, double temp, double humidity,
                                      double ph, double rainfall, int kNeighbors, int topCrops) {
        if (recordsNPK.isEmpty()) return Collections.emptyList();
        double[] min = new double[7], max = new double[7];
        Arrays.fill(min, Double.MAX_VALUE);
        Arrays.fill(max, Double.MIN_VALUE);
        for (CropRecordNPK r : recordsNPK) {
            double[] v = r.toArray();
            for (int i = 0; i < 7; i++) {
                min[i] = Math.min(min[i], v[i]);
                max[i] = Math.max(max[i], v[i]);
            }
        }
        for (int i = 0; i < 7; i++) {
            if (max[i] <= min[i]) max[i] = min[i] + 1;
        }
        double[] query = new double[]{n, p, k, temp, humidity, ph, rainfall};
        List<DistCrop> distCrops = new ArrayList<>();
        for (CropRecordNPK r : recordsNPK) {
            double d = normEuclidean(query, r.toArray(), min, max);
            distCrops.add(new DistCrop(d, r.cropName));
        }
        distCrops.sort(Comparator.comparingDouble(a -> a.dist));
        Map<String, Integer> count = new HashMap<>();
        int take = Math.min(kNeighbors, distCrops.size());
        for (int i = 0; i < take; i++) {
            String crop = distCrops.get(i).cropName;
            count.put(crop, count.getOrDefault(crop, 0) + 1);
        }
        return count.entrySet().stream()
            .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
            .limit(topCrops)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
    }

    /** 4 维 KNN：N,P,K,Ph，用于土壤属性数据集 */
    private List<String> knnCropsSoil(double n, double p, double k, double ph, int kNeighbors, int topCrops) {
        if (recordsSoil.isEmpty()) return Collections.emptyList();
        double[] min = new double[4], max = new double[4];
        Arrays.fill(min, Double.MAX_VALUE);
        Arrays.fill(max, Double.MIN_VALUE);
        for (CropRecordSoil r : recordsSoil) {
            double[] v = r.toArray();
            for (int i = 0; i < 4; i++) {
                min[i] = Math.min(min[i], v[i]);
                max[i] = Math.max(max[i], v[i]);
            }
        }
        for (int i = 0; i < 4; i++) {
            if (max[i] <= min[i]) max[i] = min[i] + 1;
        }
        double[] query = new double[]{n, p, k, ph};
        List<DistCrop> distCrops = new ArrayList<>();
        for (CropRecordSoil r : recordsSoil) {
            double d = normEuclidean(query, r.toArray(), min, max);
            distCrops.add(new DistCrop(d, r.cropName));
        }
        distCrops.sort(Comparator.comparingDouble(a -> a.dist));
        Map<String, Integer> count = new HashMap<>();
        int take = Math.min(kNeighbors, distCrops.size());
        for (int i = 0; i < take; i++) {
            String crop = distCrops.get(i).cropName;
            count.put(crop, count.getOrDefault(crop, 0) + 1);
        }
        return count.entrySet().stream()
            .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
            .limit(topCrops)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
    }

    private static double normEuclidean(double[] a, double[] b, double[] min, double[] max) {
        double sum = 0;
        for (int i = 0; i < a.length && i < b.length && i < min.length; i++) {
            double range = max[i] - min[i];
            if (range == 0) range = 1;
            double na = (a[i] - min[i]) / range;
            double nb = (b[i] - min[i]) / range;
            sum += (na - nb) * (na - nb);
        }
        return Math.sqrt(sum);
    }

    private static class CropRecordNPK {
        final double n, p, k, temp, humidity, ph, rainfall;
        final String cropName;

        CropRecordNPK(double n, double p, double k, double temp, double humidity, double ph, double rainfall, String cropName) {
            this.n = n;
            this.p = p;
            this.k = k;
            this.temp = temp;
            this.humidity = humidity;
            this.ph = ph;
            this.rainfall = rainfall;
            this.cropName = cropName;
        }

        double[] toArray() {
            return new double[]{n, p, k, temp, humidity, ph, rainfall};
        }
    }

    private static class CropRecordSoil {
        final double n, p, k, ph;
        final String cropName;

        CropRecordSoil(double n, double p, double k, double ph, String cropName) {
            this.n = n;
            this.p = p;
            this.k = k;
            this.ph = ph;
            this.cropName = cropName;
        }

        double[] toArray() {
            return new double[]{n, p, k, ph};
        }
    }

    private static class DistCrop {
        final double dist;
        final String cropName;

        DistCrop(double dist, String cropName) {
            this.dist = dist;
            this.cropName = cropName;
        }
    }
}
